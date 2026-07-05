import type { ReactNode } from 'react';
import type { ViewProps } from 'react-native';

/**
 * Direction in which the blur strength ramps across the surface.
 * Mirrors `CloudyProgressive` from skydoves/Cloudy.
 */
export type CloudyProgressiveType =
  | 'none'
  | 'topToBottom'
  | 'bottomToTop'
  | 'leftToRight'
  | 'rightToLeft'
  | 'edges';

/**
 * Full progressive-blur configuration.
 *
 * `start` / `end` are normalized fractions (0..1) along the direction axis that
 * describe where the blur begins ramping up and where it reaches full strength.
 * For `edges`, `fadeDistance` (0..1) controls how far in from the edges the blur
 * fades toward the clear center (larger = more of the surface stays clear).
 */
export type CloudyProgressiveConfig = {
  type: CloudyProgressiveType;
  start?: number;
  end?: number;
  fadeDistance?: number;
};

export type CloudyViewProps = ViewProps & {
  /**
   * Blur radius in pixels. Must be non-negative. Defaults to `20`.
   */
  radius?: number;
  /**
   * Toggle the effect on/off without unmounting children. Defaults to `true`.
   */
  enabled?: boolean;
  /**
   * Progressive (gradient) blur configuration. Accepts either a plain direction
   * string or a `CloudyProgressiveConfig` object (see the `CloudyProgressive`
   * helper). Defaults to a uniform blur (`'none'`).
   */
  progressive?: CloudyProgressiveType | CloudyProgressiveConfig;
  /**
   * Bump this number to force a re-render of the blur. Only meaningful on iOS,
   * where the blur is snapshot-based — change it (e.g. when a wrapped list stops
   * scrolling) to re-capture the content. No-op on Android/web (blur is live).
   */
  refreshKey?: number;
  children?: ReactNode;
};

/**
 * Flattened representation handed to the native view.
 * @internal
 */
export type NormalizedProgressive = {
  progressive: CloudyProgressiveType;
  start: number;
  end: number;
};
