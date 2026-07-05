import type {
  CloudyProgressiveType,
  CloudyProgressiveConfig,
  NormalizedProgressive,
} from './ExpoCloudy.types';

/**
 * Flattens the `progressive` prop (string or config object) into the primitive
 * fields the native view / web renderer consume.
 */
export function normalizeProgressive(
  progressive?: CloudyProgressiveType | CloudyProgressiveConfig
): NormalizedProgressive {
  if (!progressive) {
    return { progressive: 'none', start: 0, end: 1 };
  }

  if (typeof progressive === 'string') {
    return { progressive, start: 0, end: 1 };
  }

  if (progressive.type === 'edges') {
    const fade = progressive.fadeDistance ?? 0.3;
    return {
      progressive: 'edges',
      start: progressive.start ?? 1 - fade,
      end: progressive.end ?? 1,
    };
  }

  return {
    progressive: progressive.type,
    start: progressive.start ?? 0,
    end: progressive.end ?? 1,
  };
}
