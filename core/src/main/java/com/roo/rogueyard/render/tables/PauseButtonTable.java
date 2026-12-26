/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.UIModelInputMethods;

public class PauseButtonTable extends Table implements TableGameModelMethodCalls {
  private static final TextureRegion[][] pauseButtonTextureSheet =
      TextureRegion.split(Assets.getTexture("element/pause-button.png"), 32, 32);

  private static Runnable pauseGameMethod;

  public PauseButtonTable() {
    Button.ButtonStyle pauseButtonStyle = new Button.ButtonStyle();
    pauseButtonStyle.up = new TextureRegionDrawable(pauseButtonTextureSheet[0][0]);
    pauseButtonStyle.over = new TextureRegionDrawable(pauseButtonTextureSheet[0][1]);
    pauseButtonStyle.down = new TextureRegionDrawable(pauseButtonTextureSheet[0][2]);

    Button pauseButton = new Button(pauseButtonStyle);
    pauseButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            pauseGame();
          }
        });
    this.add(pauseButton).grow().top().right();
  }

  @Override
  public void addMethodCalls(UIModelInputMethods gameModelUIInputMethods) {
    pauseGameMethod = gameModelUIInputMethods::pause;
  }

  public void pauseGame() {
    pauseGameMethod.run();
  }
}
