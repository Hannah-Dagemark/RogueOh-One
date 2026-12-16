/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

class BrickGroundStyle implements GroundStyle {
  private final BrickWallStyle wallStyle;

  /**
   * Creates a brick ground style.
   *
   * @param ramp RGBA8888 colors ordered dark to light, at least 2 entries.
   * @param courseHeightPx height of one row of blocks, in pixels.
   * @param blockWidthPx width of one block, in pixels.
   * @param layerHeightPx total height layer texture, in pixels.
   */
  public BrickGroundStyle(int[] ramp, int courseHeightPx, int blockWidthPx, int layerHeightPx) {
    this.wallStyle = new BrickWallStyle(ramp, courseHeightPx, blockWidthPx, layerHeightPx);
  }

  @Override
  public int getPixel(int x, int y) {
    return wallStyle.getPixel(x, y);
  }
}
