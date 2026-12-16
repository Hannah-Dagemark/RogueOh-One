/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

import com.roo.rogueyard.shared.engine.utils.MathUtilities;

class NoiseGroundStyle implements GroundStyle {
  private final int[] ramp;

  /**
   * Creates a noise ground style.
   *
   * @param ramp RGBA8888 colors ordered dark to light, at least 2 entries.
   */
  public NoiseGroundStyle(int[] ramp) {
    this.ramp = ramp;
  }

  @Override
  public int getPixel(int x, int y) {
    float v = MathUtilities.hash(x, y);
    return ramp[Math.round(v * (ramp.length - 1))];
  }
}
