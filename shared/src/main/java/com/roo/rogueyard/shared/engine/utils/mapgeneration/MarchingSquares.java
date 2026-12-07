/* (C)2023-2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils.mapgeneration;

/*
 * Source: https://github.com/TristanAntonsen/marching-squares/tree/main
 *
 * Copyright 2023 Tristan Antonsen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at:
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Note, the above license and copyright applies to this file only.
 *
 * Heavily modified by Love Lysell Berglund.
 */

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Utility for generating marching square graphs from 2d grids of values between 0 and 1. */
public class MarchingSquares {
  /** The multiplier of positions before rounding to check equality. */
  private static float quantizeScale = 1000;

  private MarchingSquares() {}

  /**
   * Generate a list of lines at the boundaries in the given grid.
   *
   * @param grid The grid to march. Values should be between 0 and 1.
   * @param isovalue Decides where the boundary lies. Between 0 and 1.
   * @param interpolation The factor of linear interpolation to use. A value of 0 is no
   *     interpolation and 1 is maximum interpolation.
   * @return An array of polygon positions along the boundary. All x/y positions are between 0 and
   *     the height/width of the grid.
   */
  public static Vector2[] march(float[][] grid, float isovalue, float interpolation) {
    List<Vector2> lines = new ArrayList<>();

    int width = grid.length;
    int height = grid[0].length;

    for (int i = 0; i < width - 1; i++) {
      for (int j = 0; j < height - 1; j++) {
        float c0 = grid[i][j];
        float c1 = grid[i][j + 1];
        float c2 = grid[i + 1][j + 1];
        float c3 = grid[i + 1][j];

        float t0 = MathUtilities.lerp(0.5f, edgePosition(c0, c1, isovalue), interpolation);
        float t1 = MathUtilities.lerp(0.5f, edgePosition(c1, c2, isovalue), interpolation);
        float t2 = MathUtilities.lerp(0.5f, edgePosition(c3, c2, isovalue), interpolation);
        float t3 = MathUtilities.lerp(0.5f, edgePosition(c0, c3, isovalue), interpolation);

        Vector2 p0 = new Vector2(i, j + t0);
        Vector2 p1 = new Vector2(i + t1, j + 1);
        Vector2 p2 = new Vector2(i + 1, j + t2);
        Vector2 p3 = new Vector2(i + t3, j);

        Vector2[] edgePoints = {p0, p1, p2, p3};

        int[] edgeIndices = linesLookup[linesIndex(c0, c1, c2, c3, isovalue)];

        for (int idx : edgeIndices) {
          lines.add(edgePoints[idx]);
        }
      }
    }

    Vector2[] linesArr = new Vector2[lines.size()];
    return lines.toArray(linesArr);
  }

  /**
   * The position along an edge given the values at the two corners the edge is between and the
   * isovalue.
   */
  private static float edgePosition(float ca, float cb, float isovalue) {
    if (ca == cb) return 0.5f;
    return Math.clamp((isovalue - ca) / (cb - ca), 0, 1);
  }

  /** The index into the lines lookup given all 4 corner values and the isovalue. */
  private static int linesIndex(float c0, float c1, float c2, float c3, float isovalue) {
    boolean a0 = c0 > isovalue;
    boolean a1 = c1 > isovalue;
    boolean a2 = c2 > isovalue;
    boolean a3 = c3 > isovalue;
    return (a0 ? 8 : 0) + (a1 ? 4 : 0) + (a2 ? 2 : 0) + (a3 ? 1 : 0);
  }

  /**
   * Generates a comparison key for a given vector.
   *
   * @param v The vector.
   * @return The generated key.
   */
  private static long key(Vector2 v) {
    long x = Math.round(v.x * quantizeScale);
    long y = Math.round(v.y * quantizeScale);
    return (x << 32) ^ (y & 0xffffffffL);
  }

  /**
   * Collects a list of lines generated from marching squares into a list of arrays where each array
   * holds a closed loop of edges.
   *
   * @param lines The list of lines generated from marching.
   * @return The collected list.
   */
  public static List<Vector2[]> collectToLoops(Vector2[] lines) {
    int n = lines.length / 2;

    // point key -> indices of segments that touch that point
    Map<Long, List<Integer>> byPoint = new HashMap<>();
    for (int i = 0; i < n; i++) {
      byPoint.computeIfAbsent(key(lines[i * 2]), k -> new ArrayList<>(2)).add(i);
      byPoint.computeIfAbsent(key(lines[i * 2 + 1]), k -> new ArrayList<>(2)).add(i);
    }

    boolean[] used = new boolean[n];
    List<Vector2[]> graphs = new ArrayList<>();

    for (int s = 0; s < n; s++) {
      if (used[s]) continue;
      used[s] = true;

      List<Vector2> loop = new ArrayList<>();
      Vector2 start = lines[s * 2];
      Vector2 cur = lines[s * 2 + 1];
      long startKey = key(start);
      loop.add(start);

      while (key(cur) != startKey) {
        loop.add(cur);

        int next = -1;
        for (int idx : byPoint.get(key(cur))) {
          if (!used[idx]) {
            next = idx;
            break;
          }
        }
        if (next == -1) break; // Open chain (hit the grid border)

        used[next] = true;
        Vector2 a = lines[next * 2];
        Vector2 b = lines[next * 2 + 1];
        cur = (key(a) == key(cur)) ? b : a; // Take the other endpoint
      }

      // Loops of length 0 or 1 are invalid.
      if (loop.size() < 2) {
        continue;
      }

      Vector2[] loopArr = new Vector2[loop.size()];
      graphs.add(loop.toArray(loopArr));
    }

    return graphs;
  }

  /**
   * All cases to connect all four corners with lines depending on which corners are filled in. The
   * indices map to corners.
   */
  private static final int[][] linesLookup = {
    {},
    {2, 3},
    {1, 2},
    {1, 3},
    {0, 1},
    {0, 3, 1, 2},
    {0, 2},
    {0, 3},
    {0, 3},
    {0, 2},
    {0, 1, 2, 3},
    {0, 1},
    {1, 3},
    {1, 2},
    {2, 3},
    {}
  };
}
