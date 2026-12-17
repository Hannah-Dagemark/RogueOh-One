/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

public interface WallStyle {
  /**
   * Returns the color of one wall-face pixel.
   *
   * @param x horizontal pixel coordinate in the map texture.
   * @param row pixel rows below the top of the wall face (0 = topmost).
   * @return RGBA8888 packed color.
   */
  public int getPixel(int x, int row);

  /** The wall height in pixels. */
  public int getWallHeightPx();
}
