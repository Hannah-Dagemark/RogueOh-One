package com.roo.rogueyard.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.roo.rogueyard.screens.MainMenuScreen;

public class MenuInputProcessor extends InputAdapter {
  private final MainMenuScreen mainMenuScreen;

  public MenuInputProcessor(MainMenuScreen mainMenuScreenIn) {
    mainMenuScreen = mainMenuScreenIn;
  }

  @Override
  public boolean keyTyped(char character) {
    return mainMenuScreen.keyTyped(character);
  }
}
