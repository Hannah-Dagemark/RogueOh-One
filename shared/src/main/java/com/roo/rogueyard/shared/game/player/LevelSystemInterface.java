package com.roo.rogueyard.shared.game.player;

public interface LevelSystemInterface {
  public void addXp(int xp);
  public void resetLevel();
  public int getLevel();
  public int getXp();
}
