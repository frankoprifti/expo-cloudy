package expo.modules.cloudy

import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class ExpoCloudyModule : Module() {
  override fun definition() = ModuleDefinition {
    // Accessible from `requireNativeViewManager('ExpoCloudy')` in JavaScript.
    Name("ExpoCloudy")

    View(ExpoCloudyView::class) {
      Prop("radius") { view: ExpoCloudyView, v: Double? ->
        view.setRadius((v ?: 20.0).toFloat())
      }

      Prop("enabled") { view: ExpoCloudyView, v: Boolean? ->
        view.setCloudyEnabled(v ?: true)
      }

      Prop("progressive") { view: ExpoCloudyView, v: String? ->
        view.setProgressive(v ?: "none")
      }

      Prop("progressiveStart") { view: ExpoCloudyView, v: Double? ->
        view.setProgressiveStart((v ?: 0.0).toFloat())
      }

      Prop("progressiveEnd") { view: ExpoCloudyView, v: Double? ->
        view.setProgressiveEnd((v ?: 1.0).toFloat())
      }

      // iOS-only refresh hook; accepted here as a no-op so the shared prop is valid.
      Prop("refreshKey") { _: ExpoCloudyView, _: Int? -> }
    }
  }
}
