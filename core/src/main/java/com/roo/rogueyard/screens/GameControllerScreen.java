/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.roo.rogueyard.GameView;
import com.roo.rogueyard.input.HUDInputProcessor;
import com.roo.rogueyard.input.PlayerInputProcessor;
import com.roo.rogueyard.render.element.elements.HealthBarElement;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualMapEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.event.GameOverEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import java.util.function.Consumer;

/** The main screen where the game is played. Acts as the controller part of MVC. */
public class GameControllerScreen extends BaseScreen {
  /** The isovalue used for marching squares and clipping the map. */
  private static final float isovalue = 0.25f;

  /** The additive scale for the layer sprite. */
  private static final float layerSpriteScale = 2f;

  /** The resolution multiplier for the layer layout used for generating the layer sprite. */
  private static final float layerSpriteResolutionFactor = 1f;

  /** The resolution multiplier for the layer layout used for generating the layer hitboxes. */
  private static final float layerHitboxResolutionFactor = 1 / 4f;

  /** The scale multiplier for all positions in the layer hitboxes. */
  private static final float layerHitboxScale =
      layerSpriteScale * layerSpriteResolutionFactor / layerHitboxResolutionFactor;

  private GameModel gameModel;
  private GameView gameView;
  private final int seed;
  private boolean setDevMode = false;

  public GameControllerScreen(Game game) {
    this(game, 1234);
  }

  public GameControllerScreen(Game game, int gameSeed) {
    this(game, gameSeed, false);
  }

  public GameControllerScreen(Game game, int gameSeed, boolean devMode) {
    super(game);
    seed = gameSeed;
    setDevMode = devMode;
  }

  @Override
  public void resize(int width, int height) {
    super.resize(width, height);
    gameView.resize(width, height);
  }

  @Override
  public void show() {
    var camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    camera.position.set(camera.viewportWidth / 2f, camera.viewportHeight / 2f, 0);
    camera.zoom = 0.25f;
    camera.update();

    gameModel =
        new GameModel(
            seed,
            layerHitboxResolutionFactor,
            layerSpriteResolutionFactor,
            layerHitboxScale,
            isovalue);
    gameView = new GameView(camera, layerSpriteScale, setDevMode);

    initInputProcessors(camera);

    initGeneralViewListeners();

    initUiElements();
  }

  /**
   * Private method which manages creation of various user input processors. Remember that processor
   * order matters, if a processor returns true for an input that input will stop and will not pass
   * any processors added after that one!
   */
  private void initInputProcessors(OrthographicCamera camera) {
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(new HUDInputProcessor(gameView));
    multiplexer.addProcessor(new PlayerInputProcessor(gameModel, camera));
    Gdx.input.setInputProcessor(multiplexer);
  }

  /**
   * Private method which manages subscriptions to general view listeners, which are ones that
   * directly influence creation, modification or deletion of visual entities and are required as a
   * baseline.
   */
  private void initGeneralViewListeners() {
    gameModel
        .getExternalEventBus()
        .subscribe(CreateVisualMapEvent.class, gameView.createVisualMapListener);
    gameModel
        .getExternalEventBus()
        .subscribe(CreateVisualEntityEvent.class, gameView.createVisualEntityListener);
    gameModel
        .getExternalEventBus()
        .subscribe(DestroyVisualEntityEvent.class, gameView.destroyVisualEntityListener);
    gameModel
        .getExternalEventBus()
        .subscribe(TransformPlayerEvent.class, gameView.transformPlayerListener);
    gameModel.getExternalEventBus().subscribe(GameOverEvent.class, this::onGameOver);
  }

  /**
   * Initialise ui elements which are a part of the base HUD, or in some other way need to be
   * present at game start.
   */
  private void initUiElements() {
    gameView.addUiElement(
        new HealthBarElement(this, new Vector2(64, gameView.camera.viewportHeight - 64)));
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
    // TODO: Add back
    // gameView.dispose();
  }

  /**
   * Method which handles the subscription to events from the model classed used by the view class
   * to update visuals which rely on model state
   *
   * @param eventType The type of event which the listener should be listening for
   * @param listener The listener function which should be called upon an event being triggered of
   *     type 'eventType'
   * @param <T> The class of the eventType which the listener is listening for
   */
  public <T extends GameEvent> void subscribeToModelEvent(
      Class<T> eventType, Consumer<T> listener) {
    gameModel.getExternalEventBus().subscribe(eventType, listener);
  }

  private void onGameOver(GameOverEvent event) {
    GameModel.resetAllManagers();
    show();
  }
}
