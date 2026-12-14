/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

import com.badlogic.gdx.graphics.Color;

public final class BandedWallStyle implements WallStyle {

  private static final int DEFAULT_BASE_COLOR = 0x594D4DFF;
  private static final int DEFAULT_SHADE_COUNT = 8;
  private static final float DEFAULT_STEP = 0.04f;
  private static final int DEFAULT_WALL_HEIGHT_PX = 15;

  private final int[] shades;
  private final int wallHeightPx;

  public BandedWallStyle(int baseRGBA, int shadeCount, float step, int wallHeightPx) {
    this.wallHeightPx = wallHeightPx;
    this.shades = new int[shadeCount];
    for (int i = 0; i < shadeCount; ++i) {
      Color c = new Color(baseRGBA);
      float d = i * step;
      c.r = Math.max(0f, c.r - d);
      c.g = Math.max(0f, c.g - d);
      c.b = Math.max(0f, c.b - d);
      shades[i] = Color.rgba8888(c);
    }
  }

  public BandedWallStyle(int baseColor) {
    this(baseColor, DEFAULT_SHADE_COUNT, DEFAULT_STEP, DEFAULT_WALL_HEIGHT_PX);
  }

  public BandedWallStyle() {
    this(DEFAULT_BASE_COLOR, DEFAULT_SHADE_COUNT, DEFAULT_STEP, DEFAULT_WALL_HEIGHT_PX);
  }

  @Override
  public int getPixel(int x, int row) {
    return shades[Math.floorMod(row, shades.length)];
  }

  @Override
  public int getWallHeightPx() {
    return wallHeightPx;
  }
}
