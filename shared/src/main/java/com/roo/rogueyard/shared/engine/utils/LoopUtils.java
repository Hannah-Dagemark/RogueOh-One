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
    List<Vector2> result = new ArrayList<>(loop.length); // Guaranteed smaller than the original
    int i = 0;
    while (i < loop.length - 1) {
      Vector2 a = loop[i];
      Vector2 b = loop[i + 1];
      if (MathUtilities.distanceSquared(a, b) <= maximumDistanceSquared) {
        result.add(new Vector2(a).add(b).scl(0.5f));
        i += 2; // Skip b after it was merged with a
      } else {
        result.add(new Vector2(a));
        i++;
      }
    }

    // Wrap around
    Vector2 a = loop[loop.length - 1];
    Vector2 b = loop[0];
    if (MathUtilities.distanceSquared(a, b) <= maximumDistanceSquared) {
      result.add(new Vector2(a).add(b).scl(0.5f));
    } else {
      result.add(new Vector2(a));
    }

    Vector2[] resultArr = new Vector2[result.size()];
    return result.toArray(resultArr);
  }
}
