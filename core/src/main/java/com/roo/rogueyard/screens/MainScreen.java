/* (C)2026 */
package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.roo.rogueyard.GameView;
import com.roo.rogueyard.PlayerInputProcessor;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualMapEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;

/** The main screen where the game is played. Acts as the controller part of MVC. */
public class MainScreen extends BaseScreen {
  /** The isovalue used for marching squares and clipping the map. */
  private static final float isovalue = 0.25f;

  /** The additive scale for the layer sprite. */
  private static final float layerSpriteAdditiveScale = 4f;

  /** The resolution multiplier for the layer layout used for generating the layer sprite. */
  private static final float layerSpriteResolutionFactor = 5f;

  /** The resolution multiplier for the layer layout used for generating the layer hitboxes. */
  private static final float layerHitboxResolutionFactor = 1 / 4f;

  /** The scale multiplier for all positions in the layer hitboxes. */
  private static final float layerHitboxScale =
      layerSpriteAdditiveScale * layerSpriteResolutionFactor / layerHitboxResolutionFactor;

  GameModel gameModel; // TODO: Make private
  GameView gameView;

  public MainScreen(Game game) {
    super(game);
  }

  @Override
  public void show() {
    gameModel = new GameModel(layerHitboxResolutionFactor, layerHitboxScale, isovalue);
    gameView = new GameView(gameModel, layerSpriteAdditiveScale);

    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(new PlayerInputProcessor(gameModel));
    Gdx.input.setInputProcessor(multiplexer);

    gameModel
        .getExternalEventBus()
        .subscribe(CreateVisualMapEvent.class, gameView.createVisualMapListener);
    gameModel
        .getExternalEventBus()
        .subscribe(CreateVisualEvent.class, gameView.createVisualListener);
    gameModel
        .getExternalEventBus()
        .subscribe(DestroyVisualEvent.class, gameView.destroyVisualListener);
    gameModel
        .getExternalEventBus()
        .subscribe(UpdateHealthEvent.class, gameView.updateHealthListener);
    gameModel
        .getExternalEventBus()
        .subscribe(TransformPlayerEvent.class, gameView.transformPlayerListener);
  }

  @Override
  public void render(float deltaTime) {
    deltaTime = Math.min(0.06f, Gdx.graphics.getDeltaTime());
    gameModel.update(deltaTime);
    ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
    gameView.render(deltaTime);
  }

  @Override
  public void hide() {
    gameView.dispose();
  }
}
