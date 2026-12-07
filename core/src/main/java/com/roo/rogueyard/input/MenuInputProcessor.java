package com.roo.rogueyard.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector3;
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

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    // ignore if its not left mouse button or first touch pointer
    if (button != Input.Buttons.LEFT || pointer > 0) return false;
    return mainMenuScreen.mouseClick(screenX, screenY);
  }
}
