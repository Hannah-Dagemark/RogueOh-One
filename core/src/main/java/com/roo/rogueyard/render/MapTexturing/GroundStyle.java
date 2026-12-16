/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

/** A style of ground that can be used to color the layer ground. */
public interface GroundStyle {
  /**
   * Returns the color of one ground pixel.
   *
   * @param x The horizontal pixel coordinate in the map texture.
   * @param y The vertical pixel coorinate in the map texure.
   * @return The RGBA8888 packed color.
   */
  public int getPixel(int x, int y);
}
