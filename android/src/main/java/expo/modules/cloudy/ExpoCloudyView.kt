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
    // Single-pass gaussian approximation with a per-pixel radius that ramps
    // along the requested direction. `direction`: 0=T→B, 1=B→T, 2=L→R, 3=R→L,
    // 4=edges (clear center → blurred edges).
    private const val PROGRESSIVE_AGSL = """
      uniform shader inputShader;
      uniform float2 iResolution;
      uniform float maxRadius;
      uniform float startFrac;
      uniform float endFrac;
      uniform int direction;

      const int KERNEL = 4;

      float progressAt(float2 coord) {
        float2 uv = coord / iResolution;
        if (direction == 0) { return uv.y; }
        if (direction == 1) { return 1.0 - uv.y; }
        if (direction == 2) { return uv.x; }
        if (direction == 3) { return 1.0 - uv.x; }
        float2 d = abs(uv - 0.5) * 2.0;
        return max(d.x, d.y);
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
        half4 sum = half4(0.0);
        float total = 0.0;

        for (int x = -KERNEL; x <= KERNEL; x++) {
          for (int y = -KERNEL; y <= KERNEL; y++) {
            float2 off = float2(float(x), float(y)) * (radius / float(KERNEL));
            float w = exp(-(off.x * off.x + off.y * off.y) / (2.0 * sigma * sigma));
            sum += inputShader.eval(coord + off) * w;
            total += w;
          }
        }

        return sum / total;
      }
    """
  }
}
