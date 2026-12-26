/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard;

import com.badlogic.gdx.Game;
import com.roo.rogueyard.screens.MainMenuScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {

  @Override
  public void create() {
    Assets.init();
    this.setScreen(new MainMenuScreen(this));
  }
}
