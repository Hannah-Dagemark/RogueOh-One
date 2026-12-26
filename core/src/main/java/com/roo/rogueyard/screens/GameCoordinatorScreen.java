/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.roo.rogueyard.CameraController;
import com.roo.rogueyard.audio.SoundManager;
import com.roo.rogueyard.input.PlayerInputProcessor;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.PlayerInputMethods;
import com.roo.rogueyard.shared.game.UIModelInputMethods;
import com.roo.rogueyard.shared.game.event.events.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.CreateVisualLayerEvent;
import com.roo.rogueyard.shared.game.event.events.DescendEvent;
import com.roo.rogueyard.shared.game.event.events.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.GameOverEvent;
import com.roo.rogueyard.shared.game.event.events.GameReturnToMenuEvent;
import com.roo.rogueyard.shared.game.event.events.PlayerCreatedEvent;
import com.roo.rogueyard.views.GameView;
import com.roo.rogueyard.views.SceneTransitionView;
import com.roo.rogueyard.views.UIView;
import java.util.OptionalInt;
import java.util.Random;

/**
 * The main screen where the game is played.
 *
 * <p>Acts as the controller part of MVC.
 */
public class GameCoordinatorScreen extends BaseScreen {

  /* The duration of [seconds] a frame is allowed to take */
  private static final float MAX_DELTA_TIME = 0.06f;
  /* The backgronud clear color */
  private static final Color CLEAR_COLOR = new Color(0x4f342fFF);

  private GameModel gameModel;
  private GameView gameView;
  private UIView uiView;
  private SceneTransitionView sceneTransitionView;
  private OptionalInt seed;
  private boolean devMode = false;
  private boolean resetGameNextFrame;
  private boolean returnToMenuNextFrame;

  /** The default aspect ratio of the game viewport. */
  public static final Vector2 DEFAULT_ASPECT_RATIO = new Vector2(16f, 9f);

  /** The default viewport width in pixels. */
  public static final float DEFAULT_VIEWPORT_WIDTH = 1920f;

  /** The default viewport width in pixels. */
  public static final float DEFAULT_VIEWPORT_HEIGHT =
      DEFAULT_VIEWPORT_WIDTH / DEFAULT_ASPECT_RATIO.x * DEFAULT_ASPECT_RATIO.y;

  private static final Vector2 DEFAULT_VIEWPORT_SIZE =
      new Vector2(DEFAULT_VIEWPORT_WIDTH, DEFAULT_VIEWPORT_HEIGHT);

  private Stage gameUIStage;

  /**
   * Creates a {@link GameCoordinatorScreen} with no given seed and dev mode disabled
   *
   * @param game The LibGDX game.
   */
  public GameCoordinatorScreen(Game game) {
    this(game, OptionalInt.empty(), false);
  }

  /**
   * Creates a {@link GameCoordinatorScreen} with dev mode disabled
   *
   * @param game The LibGDX game.
   * @param seed The game seed.
   */
  public GameCoordinatorScreen(Game game, int seed) {
    this(game, seed, false);
  }

  /**
   * Creates a {@link GameCoordinatorScreen}
   *
   * @param game The LibGDX game.
   * @param seed The game seed.
   * @param devMode If true renders debug.
   */
  public GameCoordinatorScreen(Game game, int seed, boolean devMode) {
    this(game, OptionalInt.of(seed), devMode);
  }

  /**
   * Creates a {@link GameCoordinatorScreen}
   *
   * @param game The LibGDX game.
   * @param seed The game seed, if empty chooses random seed every game restart.
   * @param devMode If true renders debug.
   */
  public GameCoordinatorScreen(Game game, OptionalInt seed, boolean devMode) {
    super(game);

    this.seed = seed;
    this.devMode = devMode;

    gameUIStage = new Stage();
    uiView = new UIView(gameUIStage, devMode, DEFAULT_VIEWPORT_SIZE);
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
    gameModel = new GameModel(seed.orElse(new Random().nextInt()));
    gameView = new GameView(devMode, DEFAULT_VIEWPORT_SIZE);
    sceneTransitionView = new SceneTransitionView();
    sceneTransitionView.startDescend(1); // Show layer 1 when the game starts.
    sceneTransitionView.setProgress(0.5f); // Start half way through.

    new SoundManager(gameModel.getExternalEventBus());

    initInputProcessors(gameView.getCamera(), gameView.getCameraController());

    initGameViewSubscriptions();

    initUIViewSubscriptions();

    initUIViewMethodCalls();
  }

  /**
   * Private method which manages creation of various user input processors. Remember that processor
   * order matters, if a processor returns true for an input that input will stop and will not pass
   * any processors added after that one!
   */
  private void initInputProcessors(OrthographicCamera camera, CameraController cameraController) {
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(gameUIStage);

    /* Casting here is redundant, it is however kept for clarity as it communicates the way in which the player input processor receives the gameModel references as separate interfaces of different methods :3 */
    multiplexer.addProcessor(
        new PlayerInputProcessor(
            (UIModelInputMethods) gameModel, (PlayerInputMethods) gameModel, camera));

    multiplexer.addProcessor(cameraController);
    Gdx.input.setInputProcessor(multiplexer);
  }

  /**
   * Private method which uses Mediator Wiring to connect view listeners with model events from the
   * model event bus. This method allows the view to be informed of changes in the model, without
   * ever needing to know of the controller, which is good for concern. Also makes it easy to know
   * what view is dependent on what model event(s)!
   */
  private void initGameViewSubscriptions() {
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
    gameModel.getSystemEventBus().subscribe(GameReturnToMenuEvent.class, this::onReturnToMenu);
  }

  /**
   * Add subscribers to all UI events in the UI View. In the event other ' UI Views ' are added in
   * the future, they'd go here.
   */
  private void initUIViewSubscriptions() {
    uiView.attachSubscriptions(gameModel.getExternalEventBus(), gameModel.getSystemEventBus());
  }

  private void initUIViewMethodCalls() {
    uiView.attachMethodCalls((UIModelInputMethods) gameModel);
  }

  @Override
  public void render(float deltaTime) {
    deltaTime = Math.min(MAX_DELTA_TIME, Gdx.graphics.getDeltaTime());

    if (returnToMenuNextFrame) {
      game.setScreen(new MainMenuScreen(game));
      return;
    }

    if (resetGameNextFrame) {
      resetGameNextFrame = false;
      reset();
    }

    // Unpause after half of the animation to place the lag spike when the screen is
    // fully covered by the animation.
    if (gameModel.paused() && sceneTransitionView.halfway()) {
      gameModel.unpause();

      if (uiView.paused()) {
        uiView.unPause();
      }
    }

    gameModel.update(deltaTime);
    ScreenUtils.clear(CLEAR_COLOR);
    gameView.render(deltaTime);
    uiView.render(deltaTime);
    sceneTransitionView.render(deltaTime);
  }

  @Override
  public void hide() {
    gameView.dispose();
    gameModel.dispose();
  }

  @Override
  public void dispose() {
    // TODO: something probably
  }

  private void onDescend(DescendEvent event) {
    sceneTransitionView.startDescend(event.layer() + 1);
    gameModel.pause();
    if (uiView.paused()) {
      uiView.unPause();
    }
  }

  private void onReturnToMenu(GameReturnToMenuEvent event) {
    returnToMenuNextFrame = true;
  }

  private void onGameOver(GameOverEvent event) {
    // Dont reset instantly to avoid race conditions
    resetGameNextFrame = true;
  }

  /** Reset the game, for example after death. */
  private void reset() {
    GameModel.resetAllManagers();
    show();
  }
}
