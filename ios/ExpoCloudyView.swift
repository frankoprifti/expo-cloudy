import ExpoModulesCore
import UIKit

/**
 * Blurs its children on iOS using a live `UIVisualEffectView`.
 *
 * The effect view is layered above the children and blurs whatever renders
 * behind it in real time (so it tracks scrolling/animation with no snapshots).
 * For progressive blur a `CAGradientLayer` masks the effect view so the sharp
 * children show through where the blur should fade out.
 *
 * Note: UIKit exposes blur as material *styles* rather than an arbitrary pixel
 * radius, so `radius` is mapped to a blur intensity bucket.
 */
class ExpoCloudyView: ExpoView {
  private var blurView: UIVisualEffectView?
  private let gradientMask = CAGradientLayer()

  var radius: CGFloat = 20
  var cloudyEnabled: Bool = true
  var progressive: String = "none"
  var progressiveStart: CGFloat = 0
  var progressiveEnd: CGFloat = 1

  required init(appContext: AppContext? = nil) {
    super.init(appContext: appContext)
    clipsToBounds = true
  }

  /// Kept for API compatibility; the blur is live so no manual refresh is needed.
  func setNeedsRefresh() {
    setNeedsLayout()
  }

  override func layoutSubviews() {
    super.layoutSubviews()
    updateBlur()
  }

  private func blurStyle(for radius: CGFloat) -> UIBlurEffect.Style {
    switch radius {
    case ..<8: return .systemUltraThinMaterial
    case ..<18: return .systemThinMaterial
    case ..<30: return .systemMaterial
    default: return .systemThickMaterial
    }
  }

  private func updateBlur() {
    guard cloudyEnabled, radius > 0, bounds.width > 1, bounds.height > 1 else {
      blurView?.removeFromSuperview()
      blurView = nil
      return
    }

    let style = blurStyle(for: radius)
    let effect = UIBlurEffect(style: style)

    let bv: UIVisualEffectView
    if let existing = blurView {
      existing.effect = effect
      bv = existing
    } else {
      bv = UIVisualEffectView(effect: effect)
      bv.isUserInteractionEnabled = false
      addSubview(bv)
      blurView = bv
    }

    bringSubviewToFront(bv)
    bv.frame = bounds
    applyMask(to: bv)
  }

  private func applyMask(to view: UIView) {
    guard progressive != "none" else {
      view.layer.mask = nil
      return
    }

    let opaque = UIColor(white: 1, alpha: 1).cgColor
    let clear = UIColor(white: 1, alpha: 0).cgColor
    let start = NSNumber(value: Double(min(max(progressiveStart, 0), 1)))
    let end = NSNumber(value: Double(min(max(progressiveEnd, 0), 1)))

    gradientMask.frame = bounds
    gradientMask.locations = [start, end]

    if progressive == "edges" {
      // Clear center, blurred edges (vignette).
      gradientMask.type = .radial
      gradientMask.colors = [clear, opaque]
      gradientMask.startPoint = CGPoint(x: 0.5, y: 0.5)
      gradientMask.endPoint = CGPoint(x: 1.0, y: 1.0)
    } else {
      gradientMask.type = .axial
      gradientMask.colors = [opaque, clear]
      switch progressive {
      case "topToBottom":
        gradientMask.startPoint = CGPoint(x: 0.5, y: 0.0)
        gradientMask.endPoint = CGPoint(x: 0.5, y: 1.0)
      case "bottomToTop":
        gradientMask.startPoint = CGPoint(x: 0.5, y: 1.0)
        gradientMask.endPoint = CGPoint(x: 0.5, y: 0.0)
      case "leftToRight":
        gradientMask.startPoint = CGPoint(x: 0.0, y: 0.5)
        gradientMask.endPoint = CGPoint(x: 1.0, y: 0.5)
      case "rightToLeft":
        gradientMask.startPoint = CGPoint(x: 1.0, y: 0.5)
        gradientMask.endPoint = CGPoint(x: 0.0, y: 0.5)
      default:
        break
      }
    }

    // Disable implicit animation so the mask tracks layout changes crisply.
    CATransaction.begin()
    CATransaction.setDisableActions(true)
    view.layer.mask = gradientMask
    CATransaction.commit()
  }
}
