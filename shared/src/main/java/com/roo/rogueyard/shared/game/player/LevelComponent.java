/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.roo.rogueyard.shared.engine.ecs.Component;

public class LevelComponent implements Component {
  public int level;
  public int xp;
  public int xpRequiredToLevelUp;
  public int accumulatedXp;

  public LevelComponent(int xpRequiredToLevelUp) {
    if (xpRequiredToLevelUp <= 0) {
      throw new IllegalArgumentException("xpRequiredToLevelUp of LevelComponent must be > 0");
    }
    this.xpRequiredToLevelUp = xpRequiredToLevelUp;
    this.level = 0;
    this.xp = 0;
  }
}
