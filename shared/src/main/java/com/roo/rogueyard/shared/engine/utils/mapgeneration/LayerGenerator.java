/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils.mapgeneration;

/** Used to generate the map layer layouts. */
public class LayerGenerator {
  public static final int baseResolution = 1000;

  /**
   * This method uses a SimplexNoise function to generate a 2-dimensional array of 0 or 1 integers
   * using a given seed and various settings.
   *
   * @param seed The seed which is used for and determines the Simplex Noise map. The function
   *     return is seed deterministic
   * @param resolutionFactor Determines the size of the map, where the width and height are {@code
   *     this.baseResolution * resolutionFactor}. integers.
   * @param scaleFactor Scales the map in or out in sharpness. Lower values tends to mean less
   *     cohesion. Behaves similar to zooming in or out.
   * @param clippingValue The clipping point between 0 and 1. Under this value is ground and over it
   *     is wall.
   * @param distanceTaper Increase for more aggressive generation of walls around the edges,
   *     creating a larger buffer between map edge and playable area.
   * @return a 2-dimensional array consisting of 500*scale by 500*scale 1 or 0 integers.
   */
  public static int[][] generateSimplexNoiseMap(
      double seed,
      float resolutionFactor,
      double scaleFactor,
      double clippingValue,
      double distanceTaper) {
    float[][] map =
        generateSimplexNoiseMapFloat(seed, resolutionFactor, scaleFactor, distanceTaper);
    int width = map.length;
    int height = map[0].length;
    int[][] result = new int[width][height];
    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        result[i][j] = map[i][j] > clippingValue ? 1 : 0;
      }
    }
    return result;
  }

  /**
   * This method uses a SimplexNoise function to generate a 2-dimensional array of values between 0
   * and 1 using a given seed and various settings.
   *
   * @param seed The seed which is used for and determines the Simplex Noise map. The function
   *     return is seed deterministic
   * @param resolutionFactor Determines the size of the map, where the width and height are {@code
   *     this.baseResolution * resolutionFactor}. integers.
   * @param scaleFactor Scales the map in or out in sharpness. Lower values tends to mean less
   *     cohesion. Behaves similar to zooming in or out.
   * @param distanceTaper Increase for more aggressive generation of walls around the edges,
   *     creating a larger buffer between map edge and playable area.
   * @return a 2-dimensional array consisting of 500*scale by 500*scale floats between 0 and 1
   */
  public static float[][] generateSimplexNoiseMapFloat(
      double seed, float resolutionFactor, double scaleFactor, double distanceTaper) {
    int width = Math.round(baseResolution * resolutionFactor);
    int height = Math.round(baseResolution * resolutionFactor);
    float[][] result = new float[width][height];
    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        double iF = ((double) i / width) - 0.5;
        double jF = ((double) j / height) - 0.5;
        double distanceSquared = Math.max(iF * iF + jF * jF - 0.05, 0);
        double x = (i / (width * scaleFactor));
        double y = (j / (height * scaleFactor));
        result[i][j] = (float) (SimplexNoise.noise(x, y, seed) + distanceSquared * distanceTaper);
      }
    }
    return result;
  }
}
