import type { CloudyProgressiveConfig } from './ExpoCloudy.types';

/**
 * Factory helpers mirroring skydoves/Cloudy's `CloudyProgressive` sealed type.
 *
 * ```tsx
 * <CloudyView radius={25} progressive={CloudyProgressive.TopToBottom()}>
 *   {children}
 * </CloudyView>
 * ```
 */
export const CloudyProgressive = {
  /** Uniform blur (default). */
  None: (): CloudyProgressiveConfig => ({ type: 'none' }),
  /** Blur is strongest at the top and fades to clear toward the bottom. */
  TopToBottom: (start = 0, end = 1): CloudyProgressiveConfig => ({
    type: 'topToBottom',
    start,
    end,
  }),
  /** Blur is strongest at the bottom and fades to clear toward the top. */
  BottomToTop: (start = 0, end = 1): CloudyProgressiveConfig => ({
    type: 'bottomToTop',
    start,
    end,
  }),
  /** Blur is strongest at the left and fades to clear toward the right. */
  LeftToRight: (start = 0, end = 1): CloudyProgressiveConfig => ({
    type: 'leftToRight',
    start,
    end,
  }),
  /** Blur is strongest at the right and fades to clear toward the left. */
  RightToLeft: (start = 0, end = 1): CloudyProgressiveConfig => ({
    type: 'rightToLeft',
    start,
    end,
  }),
  /** Blur at the edges, clear in the center (vignette). */
  Edges: (fadeDistance = 0.3): CloudyProgressiveConfig => ({
    type: 'edges',
    start: 1 - fadeDistance,
    end: 1,
    fadeDistance,
  }),
};
