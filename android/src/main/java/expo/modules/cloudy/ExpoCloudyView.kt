package expo.modules.cloudy

import android.content.Context
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.views.ExpoView

/**
 * Applies a GPU blur to its children.
 *
 * - API 33+ (Tiramisu): progressive/gradient blur via an AGSL [RuntimeShader]
 *   that samples the view with a per-pixel radius ramped along the chosen axis.
 * - API 31–32 (S): uniform [RenderEffect] blur; progressive falls back to uniform.
 * - API < 31: no GPU blur available, children render unaltered.
 */
class ExpoCloudyView(context: Context, appContext: AppContext) : ExpoView(context, appContext) {
  private var radius: Float = 20f
  private var cloudyEnabled: Boolean = true
  private var progressive: String = "none"
  private var progressiveStart: Float = 0f
  private var progressiveEnd: Float = 1f

  fun setRadius(v: Float) {
    radius = v
    updateEffect()
  }

  fun setCloudyEnabled(v: Boolean) {
    cloudyEnabled = v
    updateEffect()
  }

  fun setProgressive(v: String) {
    progressive = v
    updateEffect()
  }

  fun setProgressiveStart(v: Float) {
    progressiveStart = v
    updateEffect()
  }

  fun setProgressiveEnd(v: Float) {
    progressiveEnd = v
    updateEffect()
  }

  override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
    super.onSizeChanged(w, h, oldw, oldh)
    // Progressive shader uniforms depend on the view size.
    updateEffect()
  }

  private fun directionCode(): Int = when (progressive) {
    "topToBottom" -> 0
    "bottomToTop" -> 1
    "leftToRight" -> 2
    "rightToLeft" -> 3
    "edges" -> 4
    else -> -1
  }

  private fun updateEffect() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
      // No RenderEffect support before API 31 — leave children untouched.
      return
    }

    if (!cloudyEnabled || radius <= 0f) {
      setRenderEffect(null)
      return
    }

    val dir = directionCode()
    val canUseShader =
      dir >= 0 &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        width > 0 &&
        height > 0

    if (canUseShader) {
      setRenderEffect(buildProgressiveEffect(dir))
    } else {
      // Uniform blur (also the fallback for progressive on API 31–32).
      setRenderEffect(
        RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
      )
    }
  }

  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private fun buildProgressiveEffect(dir: Int): RenderEffect {
    val shader = RuntimeShader(PROGRESSIVE_AGSL)
    shader.setFloatUniform("iResolution", width.toFloat(), height.toFloat())
    shader.setFloatUniform("maxRadius", radius)
    shader.setFloatUniform("startFrac", progressiveStart)
    shader.setFloatUniform("endFrac", progressiveEnd)
    shader.setIntUniform("direction", dir)
    return RenderEffect.createRuntimeShaderEffect(shader, "inputShader")
  }

  companion object {
    // Per-pixel radius ramps along the requested direction (same as before), but
    // the blur itself is now a dithered concentric-disk sample instead of a
    // square grid: samples sit on rings at increasing radii with a per-pixel
    // random rotation (interleaved gradient noise). That trades the old grid's
    // axis-aligned banding for fine noise, which reads as a much smoother blur
    // at the same or lower sample budget. `direction`: 0=T→B, 1=B→T, 2=L→R,
    // 3=R→L, 4=edges (clear center → blurred edges).
    private const val PROGRESSIVE_AGSL = """
      uniform shader inputShader;
      uniform float2 iResolution;
      uniform float maxRadius;
      uniform float startFrac;
      uniform float endFrac;
      uniform int direction;

      const float TAU = 6.28318530718;

      float progressAt(float2 coord) {
        float2 uv = coord / iResolution;
        if (direction == 0) { return uv.y; }
        if (direction == 1) { return 1.0 - uv.y; }
        if (direction == 2) { return uv.x; }
        if (direction == 3) { return 1.0 - uv.x; }
        float2 d = abs(uv - 0.5) * 2.0;
        return max(d.x, d.y);
      }

      // Interleaved gradient noise: a cheap per-pixel pseudo-random angle used
      // to rotate the sample rings so banding turns into fine, unstructured noise.
      float dither(float2 coord) {
        return fract(52.9829189 * fract(dot(coord, float2(0.06711056, 0.00583715))));
      }

      half4 main(float2 coord) {
        float p = progressAt(coord);
        float denom = max(endFrac - startFrac, 0.0001);
        float t = clamp((p - startFrac) / denom, 0.0, 1.0);
        // Directional blur is strongest at the "from" edge (low p) and fades out;
        // edges (direction 4) is the inverse: clear center, blurred edges.
        float factor = (direction == 4) ? t : (1.0 - t);
        float radius = maxRadius * factor;

        if (radius < 0.5) {
          return inputShader.eval(coord);
        }

        float sigma = max(radius * 0.5, 0.0001);
        float invTwoSigma2 = 1.0 / (2.0 * sigma * sigma);
        float rotation = dither(coord) * TAU;

        half4 sum = inputShader.eval(coord);
        float total = 1.0;

        // Ring 1
        {
          float ringRadius = radius * 0.25;
          float w = exp(-(ringRadius * ringRadius) * invTwoSigma2);
          const int SAMPLES = 6;
          float angleStep = TAU / float(SAMPLES);
          for (int s = 0; s < SAMPLES; s++) {
            float angle = rotation + angleStep * float(s);
            float2 off = float2(cos(angle), sin(angle)) * ringRadius;
            sum += inputShader.eval(coord + off) * w;
            total += w;
          }
        }

        // Ring 2
        {
          float ringRadius = radius * 0.5;
          float w = exp(-(ringRadius * ringRadius) * invTwoSigma2);
          const int SAMPLES = 10;
          float angleStep = TAU / float(SAMPLES);
          for (int s = 0; s < SAMPLES; s++) {
            float angle = rotation + angleStep * float(s);
            float2 off = float2(cos(angle), sin(angle)) * ringRadius;
            sum += inputShader.eval(coord + off) * w;
            total += w;
          }
        }

        // Ring 3
        {
          float ringRadius = radius * 0.75;
          float w = exp(-(ringRadius * ringRadius) * invTwoSigma2);
          const int SAMPLES = 14;
          float angleStep = TAU / float(SAMPLES);
          for (int s = 0; s < SAMPLES; s++) {
            float angle = rotation + angleStep * float(s);
            float2 off = float2(cos(angle), sin(angle)) * ringRadius;
            sum += inputShader.eval(coord + off) * w;
            total += w;
          }
        }

        // Ring 4 (outer edge)
        {
          float ringRadius = radius;
          float w = exp(-(ringRadius * ringRadius) * invTwoSigma2);
          const int SAMPLES = 18;
          float angleStep = TAU / float(SAMPLES);
          for (int s = 0; s < SAMPLES; s++) {
            float angle = rotation + angleStep * float(s);
            float2 off = float2(cos(angle), sin(angle)) * ringRadius;
            sum += inputShader.eval(coord + off) * w;
            total += w;
          }
        }

        return sum / total;
      }
    """
  }
}
