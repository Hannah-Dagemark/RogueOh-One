/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

/** A style of wall that can be used to color the layer walls. */
public interface WallStyle {
  /**
   * Returns the color of one wall-face pixel.
   *
   * @param x The horizontal pixel coordinate in the map texture.
   * @param row The amount of pixel rows below the top of the wall face (0 = topmost).
   * @return The RGBA8888 packed color.
   */
  public int getPixel(int x, int row);

  /**
   * The wall height in pixels.
   *
   * @return The wall height.
   */
  public int getWallHeightPx();
}
