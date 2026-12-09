/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

public interface LevelSystemInterface {
  public void addXp(int xp);

  public void resetLevel();

  public int getLevel();

  public int getXp();
}
