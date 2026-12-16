/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.roo.rogueyard.CameraController;
import com.roo.rogueyard.audio.SoundManager;
import com.roo.rogueyard.input.PlayerInputProcessor;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.event.events.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.CreateVisualLayerEvent;
import com.roo.rogueyard.shared.game.event.events.DescendEvent;
import com.roo.rogueyard.shared.game.event.events.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.GameOverEvent;
import com.roo.rogueyard.shared.game.event.events.PlayerCreatedEvent;
import com.roo.rogueyard.views.GameView;
import com.roo.rogueyard.views.SceneTransitionView;
import com.roo.rogueyard.views.UIView;
import java.util.Random;
import java.util.function.Consumer;

/**
 * The main screen where the game is played. Acts as the controller part of MVC.
 */
public class GameControllerScreen extends BaseScreen {

  /* The duration of [seconds] a frame is allowed to take */
  private static float MAX_DELTA_TIME = 0.06f;
  /* The backgronud clear color */
  private static Color CLEAR_COLOR = new Color(0x4f342fFF);

  private GameModel gameModel;
  private GameView gameView;
  private UIView uiView;
  private SceneTransitionView sceneTransitionView;
  private final int seed;
  private boolean setDevMode = false;

  private Stage gameUIStage;

  /** Creates a GameControllerScreen with the given game and a random seed. */
  public GameControllerScreen(Game game) {
    this(game, new Random().nextInt());
  }

  /** Creates a GameControllerScreen with the given game and the given seed. */
  public GameControllerScreen(Game game, int gameSeed) {
    this(game, gameSeed, false);
  }

  /**
   * Creates a GameControllerScreen with the given game the given seed, and
   * specified dev mode.
   */
  public GameControllerScreen(Game game, int gameSeed, boolean devMode) {
    super(game);
    seed = gameSeed;
    setDevMode = devMode;
  }

  @Override
  public void resize(int width, int height) {
    super.resize(width, height);
    gameView.resize(width, height);
    uiView.resize(width, height);
    sceneTransitionView.resize(width, height);
  }

  @Override
  public void show() {
    gameUIStage = new Stage();

    gameModel = new GameModel(seed);
    gameView = new GameView(setDevMode);
    uiView = new UIView(gameUIStage, setDevMode);
    sceneTransitionView = new SceneTransitionView();
    sceneTransitionView.startDescend(1); // Show layer 1 when the game starts.
    sceneTransitionView.setProgress(0.5f); // Start half way through.

    SoundManager soundManager = new SoundManager(gameModel);

    initInputProcessors(gameView.getCamera(), gameView.getCameraController());

    initGeneralViewListeners();

    addUISubscribers();
  }

  /**
   * Private method which manages creation of various user input processors.
   * Remember that processor
   * order matters, if a processor returns true for an input that input will stop
   * and will not pass
   * any processors added after that one!
   */
  private void initInputProcessors(OrthographicCamera camera, CameraController cameraController) {
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(new PlayerInputProcessor(gameModel, camera));
    multiplexer.addProcessor(gameUIStage);
    multiplexer.addProcessor(cameraController);
    Gdx.input.setInputProcessor(multiplexer);
  }

  /**
   * Private method which manages subscriptions to general view listeners, which
   * are ones that
   * directly influence creation, modification or deletion of visual entities and
   * are required as a
   * baseline.
   */
  private void initGeneralViewListeners() {
    gameModel
        .getExternalEventBus()
        .subscribe(CreateVisualLayerEvent.class, gameView.createVisualMapListener);
    gameModel
        .getExternalEventBus()
        .subscribe(CreateVisualEntityEvent.class, gameView.createVisualEntityListener);
    gameModel
        .getExternalEventBus()
        .subscribe(DestroyVisualEntityEvent.class, gameView.destroyVisualEntityListener);
    gameModel
        .getExternalEventBus()
        .subscribe(PlayerCreatedEvent.class, gameView.transformPlayerListener);
    gameModel.getExternalEventBus().subscribe(GameOverEvent.class, this::onGameOver);
    gameModel.getExternalEventBus().subscribe(DescendEvent.class, this::onDescend);
  }

  /**
   * Add subscribers to all UI events in the UI View. In the event other ' UI
   * Views ' are added in
   * the future, they'd go here.
   */
  private void addUISubscribers() {
    uiView.addSubscribers(this);
  }

  @Override
  public void render(float deltaTime) {
    deltaTime = Math.min(MAX_DELTA_TIME, Gdx.graphics.getDeltaTime());

    // Unpause after half of the animation to place the lag spike when the screen is
    // fully covered
    // by the animation.
    if (gameModel.paused() && sceneTransitionView.halfway()) {
      gameModel.unpause();
    }

    gameModel.update(deltaTime);
    ScreenUtils.clear(CLEAR_COLOR);
    gameView.render(deltaTime);
    uiView.render(deltaTime);
    sceneTransitionView.render(deltaTime);
  }

  @Override
  public void hide() {
    // TODO: Add back
    // gameView.dispose();
  }

  /**
   * Method which handles the subscription to events from the model classed used
   * by the view class
   * to update visuals which rely on model state
   *
   * @param eventType The type of event which the listener should be listening for
   * @param listener  The listener function which should be called upon an event
   *                  being triggered of
   *                  type 'eventType'
   * @param <T>       The class of the eventType which the listener is listening
   *                  for
   */
  public <T extends GameEvent> void subscribeToModelEvent(
      Class<T> eventType, Consumer<T> listener) {
    gameModel.getExternalEventBus().subscribe(eventType, listener);
  }

  private void onDescend(DescendEvent event) {
    sceneTransitionView.startDescend(event.layer() + 1);
    gameModel.pause();
  }

  private void onGameOver(GameOverEvent event) {
    GameModel.resetAllManagers();
    show();
  }
}
