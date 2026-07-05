import * as React from 'react';
import { StyleSheet } from 'react-native';

import { CloudyViewProps, NormalizedProgressive } from './ExpoCloudy.types';
import { normalizeProgressive } from './normalizeProgressive';

function maskGradient(norm: NormalizedProgressive): string {
  const start = `${norm.start * 100}%`;
  const end = `${norm.end * 100}%`;
  switch (norm.progressive) {
    case 'topToBottom':
      return `linear-gradient(to bottom, black ${start}, transparent ${end})`;
    case 'bottomToTop':
      return `linear-gradient(to top, black ${start}, transparent ${end})`;
    case 'leftToRight':
      return `linear-gradient(to right, black ${start}, transparent ${end})`;
    case 'rightToLeft':
      return `linear-gradient(to left, black ${start}, transparent ${end})`;
    case 'edges':
      return `radial-gradient(circle, transparent ${start}, black ${end})`;
    default:
      return 'none';
  }
}

/**
 * Web implementation. Uses CSS `filter: blur()`; progressive blur is achieved by
 * stacking a blurred, mask-faded copy of the children over a sharp base layer.
 */
export default function CloudyView(props: CloudyViewProps) {
  const {
    radius = 20,
    enabled = true,
    progressive,
    // refreshKey is iOS-only; drop it so it isn't forwarded to the DOM node.
    refreshKey: _refreshKey,
    style,
    children,
    ...rest
  } = props;

  const flat = (StyleSheet.flatten(style) as React.CSSProperties) ?? {};
  const norm = normalizeProgressive(progressive);

  if (!enabled || radius <= 0) {
    return (
      <div style={flat} {...(rest as any)}>
        {children}
      </div>
    );
  }

  // Uniform blur — a single filtered layer is enough.
  if (norm.progressive === 'none') {
    return (
      <div style={{ ...flat, filter: `blur(${radius}px)` }} {...(rest as any)}>
        {children}
      </div>
    );
  }

  const gradient = maskGradient(norm);

  return (
    <div style={{ position: 'relative', ...flat }} {...(rest as any)}>
      {children}
      <div
        aria-hidden
        style={{
          position: 'absolute',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          filter: `blur(${radius}px)`,
          WebkitMaskImage: gradient,
          maskImage: gradient,
          pointerEvents: 'none',
        }}
      >
        {children}
      </div>
    </div>
  );
}
