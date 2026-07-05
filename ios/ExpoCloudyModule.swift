import ExpoModulesCore

public class ExpoCloudyModule: Module {
  public func definition() -> ModuleDefinition {
    // Accessible from `requireNativeViewManager('ExpoCloudy')` in JavaScript.
    Name("ExpoCloudy")

    View(ExpoCloudyView.self) {
      Prop("radius") { (view: ExpoCloudyView, radius: Double) in
        view.radius = CGFloat(radius)
        view.setNeedsRefresh()
      }

      Prop("enabled") { (view: ExpoCloudyView, enabled: Bool) in
        view.cloudyEnabled = enabled
        view.setNeedsRefresh()
      }

      Prop("progressive") { (view: ExpoCloudyView, progressive: String) in
        view.progressive = progressive
        view.setNeedsRefresh()
      }

      Prop("progressiveStart") { (view: ExpoCloudyView, start: Double) in
        view.progressiveStart = CGFloat(start)
        view.setNeedsRefresh()
      }

      Prop("progressiveEnd") { (view: ExpoCloudyView, end: Double) in
        view.progressiveEnd = CGFloat(end)
        view.setNeedsRefresh()
      }

      Prop("refreshKey") { (view: ExpoCloudyView, _: Int) in
        // The value itself is unused; a change simply forces a re-snapshot.
        view.setNeedsRefresh()
      }
    }
  }
}
