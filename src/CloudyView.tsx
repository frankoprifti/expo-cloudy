import * as React from 'react';
import { requireNativeViewManager } from 'expo-modules-core';

import { CloudyViewProps } from './ExpoCloudy.types';
import { normalizeProgressive } from './normalizeProgressive';

const NativeView: React.ComponentType<any> =
  requireNativeViewManager('ExpoCloudy');

/**
 * Blurs its children. Set `progressive` to fade the blur across the surface —
 * ideal for scroll-edge fades or vignettes.
 *
 * - Android 33+: true per-pixel progressive blur via an AGSL runtime shader.
 * - Android 31–32: uniform blur (progressive falls back to uniform).
 * - iOS: snapshot blur with a gradient mask for the progressive fade.
 */
export default function CloudyView(props: CloudyViewProps) {
  const {
    radius = 20,
    enabled = true,
    progressive,
    refreshKey = 0,
    style,
    children,
    ...rest
  } = props;

  const norm = normalizeProgressive(progressive);

  return (
    <NativeView
      style={style}
      radius={radius}
      enabled={enabled}
      progressive={norm.progressive}
      progressiveStart={norm.start}
      progressiveEnd={norm.end}
      refreshKey={refreshKey}
      {...rest}
    >
      {children}
    </NativeView>
  );
}
