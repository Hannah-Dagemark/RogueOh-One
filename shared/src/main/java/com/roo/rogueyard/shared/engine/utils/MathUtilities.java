/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils;

import com.badlogic.gdx.math.Vector2;

/** General math utilities. */
public class MathUtilities {
  /**
   * Gives a delta time adjusted t value that can be used for a lerp to move a constant factor from
   * a to b every second.
   *
   * @param decay How fast to move from a to b. Useful range around 1 to 25. deltaTime seconds.
   * @param deltaTime The time since last call to this method.
   */
  public static float tDTAdjusted(float decay, float deltaTime) {
    return (float) Math.exp(-decay * deltaTime);
  }

  /**
   * Linear interpolation between a and b adjusted for deltaTime.
   *
   * @param a The first value.
   * @param b The second value.
   * @param decay How fast to move from a to b. Useful range around 1 to 25. deltaTime seconds.
   * @param deltaTime The time since last call to this method.
   * @return The interpolated value.
   */
  public static float lerpDTAdjusted(float a, float b, float decay, float deltaTime) {
    return lerp(b, a, tDTAdjusted(decay, deltaTime));
  }

  /**
   * Linear interpolation between a and b.
   *
   * @param a The first value.
   * @param b The second value.
   * @param t How far from a to b where 0 is a and 1 is b.
   * @return The interpolated value.
   */
  public static float lerp(float a, float b, float t) {
    return a + (b - a) * t;
  }

  /**
   * Linear interpolation between a and b adjusted for deltaTime.
   *
   * @param a The first value.
   * @param b The second value.
   * @param decay How fast to move from a to b. Useful range around 1 to 25. deltaTime seconds.
   * @param deltaTime The time since last call to this method.
   * @return The interpolated value.
   */
  public static Vector2 lerpDTAdjusted(Vector2 a, Vector2 b, float decay, float deltaTime) {
    return lerp(b, a, tDTAdjusted(decay, deltaTime));
  }

  /**
   * Linear interpolation between a and b.
   *
   * @param a The first value.
   * @param b The second value.
   * @param t How far from a to b where 0 is a and 1 is b.
   * @return The interpolated value.
   */
  public static Vector2 lerp(Vector2 a, Vector2 b, float t) {
    return new Vector2(lerp(a.x, b.x, t), lerp(a.y, b.y, t));
  }

  /**
   * Converts from x and y indices into a list or array to the the index that would match after
   * flattening the list or array.
   *
   * @param x The column.
   * @param y The row.
   * @param width The amount of columns.
   * @return The index it represents.
   */
  public static int xyToIndex(int x, int y, int width) {
    return x + y * width;
  }

  /**
   * Converts an index in a flat list or array to x and y indices in the unflattened list or array.
   *
   * @param i The index.
   * @param width The amount of columns in the original list or array.
   * @return The resulting x followed by y.
   */
  public static int[] indexToXY(int i, int width) {
    int[] result = {i % width, i / width};
    return result;
  }

  /**
   * Updates every vector in the given array by adding the offset and then multiplying by the scale.
   *
   * @param points The array of points.
   * @param offset The offset to add.
   * @param scale The scale to multiply by.
   */
  public static void applyOffsetAndScale(Vector2[] points, Vector2 offset, Vector2 scale) {
    applyOffset(points, offset);
    applyScale(points, scale);
  }

  /**
   * Updates every vector in the given array by adding the offset.
   *
   * @param points The array of points.
   * @param offset The offset to add.
   */
  public static void applyOffset(Vector2[] points, Vector2 offset) {
    for (var p : points) {
      p.add(offset);
    }
  }

  /**
   * Updates every vector in the given array by multiplying by the scale.
   *
   * @param points The array of points.
   * @param scale The scale to multiply by.
   */
  public static void applyScale(Vector2[] points, Vector2 scale) {
    for (var p : points) {
      p.scl(scale);
    }
  }

  /**
   * The squared distance between two vectors.
   *
   * @param a The first vector.
   * @param b The second vector.
   * @return The squared distance between them.
   */
  public static float distanceSquared(Vector2 a, Vector2 b) {
    float dx = a.x - b.x;
    float dy = a.y - b.y;
    return dx * dx + dy * dy;
  }

  /**
   * The distance between two vectors.
   *
   * @param a The first vector.
   * @param b The second vector.
   * @return The distance between them.
   */
  public static float distance(Vector2 a, Vector2 b) {
    return (float) Math.sqrt(distanceSquared(a, b));
  }

  /**
   * Deterministic pseudo-random value in [0, 1) from two ints.
   *
   * @param a The first int.
   * @param b The second int.
   * @return The result value.
   */
  public static float hash(int a, int b) {
    int h = a * 73856093 ^ b * 19349663;
    h = (h ^ (h >>> 13)) * 1274126177;
    return ((h ^ (h >>> 16)) & 0xFF) / 255f;
  }
}
