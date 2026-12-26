/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.UIModelInputMethods;

public class PauseMenuTable extends Table implements TableGameModelMethodCalls {
  private static final TextureRegion[][] longButtonTextureSheet =
      TextureRegion.split(Assets.getTexture("element/wide-button.png"), 32, 16);

  private static Runnable unpauseGameMethod;
  private static Runnable returnToMenuMethod;

  public PauseMenuTable() {
    TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
    textButtonStyle.font = Assets.getDefaultFont(Assets.FontSize.MASSIVE);
    textButtonStyle.fontColor = Color.BLACK;
    textButtonStyle.overFontColor = Color.DARK_GRAY;
    textButtonStyle.up = new TextureRegionDrawable(longButtonTextureSheet[0][0]);
    textButtonStyle.over = new TextureRegionDrawable(longButtonTextureSheet[0][1]);
    textButtonStyle.down = new TextureRegionDrawable(longButtonTextureSheet[0][2]);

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

    this.add(unpauseButton)
        .size(Value.percentWidth(0.24f, this), Value.percentWidth(0.12f, this))
        .expand()
        .center();
    this.row();
    this.add(returnToMenuButton)
        .size(Value.percentWidth(0.24f, this), Value.percentWidth(0.12f, this))
        .expand()
        .center();
    this.row();
    this.add(exitGameButton)
        .size(Value.percentWidth(0.24f, this), Value.percentWidth(0.12f, this))
        .expand()
        .center();
  }

  public void unpauseGame() {
    unpauseGameMethod.run();
  }

  public void returnToMenu() {
    returnToMenuMethod.run();
  }

  @Override
  public void addMethodCalls(UIModelInputMethods gameModelUIInputMethods) {
    unpauseGameMethod = gameModelUIInputMethods::unpause;
    returnToMenuMethod = gameModelUIInputMethods::returnToMenu;
  }
}
