/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.screens.GameControllerScreen;

public class PauseMenuTable extends Table {
  private static final TextureRegion[][] pauseButtonTextureSheet =
      TextureRegion.split(Assets.getTexture("element/pause-button.png"), 32, 32);

  private static Runnable unpauseGameMethod;
  private static Runnable returnToMenuMethod;

  public PauseMenuTable() {
    TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
    textButtonStyle.font = Assets.getFont("inter.ttf", Assets.FontSize.MEDIUM);
    textButtonStyle.fontColor = Color.BLACK;
    textButtonStyle.overFontColor = Color.DARK_GRAY;

    TextButton unpauseButton = new TextButton("Continue", textButtonStyle);
    unpauseButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            unpauseGame();
          }
        });

    TextButton returnToMenuButton = new TextButton("Menu", textButtonStyle);
    returnToMenuButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            returnToMenu();
          }
        });

    TextButton exitGameButton = new TextButton("Exit", textButtonStyle);
    exitGameButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            Gdx.app.exit();
          }
        });

    this.add(unpauseButton).maxSize(128, 128).expand().center();
    this.row();
    this.add(returnToMenuButton).maxSize(128, 128).expand().center();
    this.row();
    this.add(exitGameButton).maxSize(128, 128).expand().center();
  }

  public void addSubscribers(GameControllerScreen gameControllerScreen) {
    unpauseGameMethod = gameControllerScreen::unpauseGame;
    returnToMenuMethod = gameControllerScreen::returnToMenu;
  }

  public void unpauseGame() {
    unpauseGameMethod.run();
  }

  public void returnToMenu() {
    returnToMenuMethod.run();
  }
}
