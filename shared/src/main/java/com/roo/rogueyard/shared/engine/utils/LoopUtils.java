/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

/** Utilities for handeling closed loops of vertices. */
public class LoopUtils {
  /**
   * Creates a new loop by merging all consecutive (includes last -> first) vertices that are closer
   * than the given distance from each other in the given loop.
   *
   * @param loop The list of vertices in the loop.
   * @param maximumDistanceSquared The maximum squared distance to merge between.
   * @return The merged loop.
   */
  public static Vector2[] mergeByDistance(Vector2[] loop, float maximumDistanceSquared) {
    int n = loop.length;
    if (n <= 2) {
      return loop;
    }

    // Start at the last vertex if it should merge with the first one.
    int start = shouldMerge(loop[n - 1], loop[0], maximumDistanceSquared) ? n - 1 : 0;

    List<Vector2> result = new ArrayList<>(n);
    for (int k = 0; k < n; k++) {
      Vector2 a = loop[(start + k) % n];
      Vector2 b = loop[(start + k + 1) % n];

      if (k + 1 < n && shouldMerge(a, b, maximumDistanceSquared)) {
        result.add(new Vector2(a).add(b).scl(0.5f));
        k++; // Skip b since it is merged with a.
      } else {
        result.add(new Vector2(a));
      }
    }

    return result.toArray(new Vector2[result.size()]);
  }

  private static boolean shouldMerge(Vector2 a, Vector2 b, float maximumDistanceSquared) {
    return MathUtilities.distanceSquared(a, b) <= maximumDistanceSquared;
  }
}
