/* (C)2026 */
package com.roo.rogueyard.shared.engine.utils;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

/** Utility for generating marching square graphs from 2d grids of values between 0 and 1. */
public class MarchingSquares {
  private MarchingSquares() {}

  /**
   * Generate a boundary graph from the given grid.
   *
   * @param grid The grid to march. Values should be between 0 and 1.
   * @param isovalue Decides where the boundary lies. Between 0 and 1.
   * @param interpolation The factor of linear interpolation to use. A value of 0 is no
   *     interpolation and 1 is maximum interpolation.
   * @return A list of polygon positions along the boundary. All x/y positions are between 0 and the
   *     height/width of the grid.
   */
  public static Vector2[] march(float[][] grid, float isovalue, float interpolation) {
    var lines = new ArrayList<Vector2>();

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

    return lines.toArray(new Vector2[lines.size()]);
  }

  private static float edgePosition(float ca, float cb, float isovalue) {
    if (ca == cb) return 0.5f;
    return Math.clamp((isovalue - ca) / (cb - ca), 0, 1);
  }

  private static int linesIndex(float c0, float c1, float c2, float c3, float isovalue) {
    boolean a0 = c0 > isovalue;
    boolean a1 = c1 > isovalue;
    boolean a2 = c2 > isovalue;
    boolean a3 = c3 > isovalue;
    return (a0 ? 8 : 0) + (a1 ? 4 : 0) + (a2 ? 2 : 0) + (a3 ? 1 : 0);
  }

  // private static Vector2[][] collectToGraph(List<Vector2> lines, int width, int height) {
  //   for (int x = 0; x < width; x++) {
  //     for (int y = 0; y < height; y++) {
  //       int i = MathUtils.xyToIndex(x, y, width);

  //       int neighbor
  //     }
  //   }
  // }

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
