/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.render.tables.AmmoCountTable;
import com.roo.rogueyard.render.tables.HealthBarTable;
import com.roo.rogueyard.render.tables.InventoryTable;
import com.roo.rogueyard.render.tables.LevelBarTable;
import com.roo.rogueyard.render.tables.PauseButtonTable;
import com.roo.rogueyard.render.tables.PauseMenuTable;
import com.roo.rogueyard.shared.game.UIModelInputMethods;
import com.roo.rogueyard.shared.game.event.GameEventBus;
import com.roo.rogueyard.shared.game.event.events.GamePausedEvent;
import java.util.function.Consumer;

/**
 * The View responsible for rendering the User Interface during the main gameplay loop. This
 * includes rendering menu buttons, inventory, health bar, amongst any other things needed in the
 * general UI and player HUD.
 */
public class UIView implements View {

  private final SpriteBatch batch;
  private final Stage gameUIStage;
  private final Stack uiStack;
  private final Table uiTable;
  private PauseMenuTable pauseMenuTable;
  private InventoryTable inventoryTable;
  private HealthBarTable healthBarTable;
  private LevelBarTable levelBarTable;
  private AmmoCountTable ammoCountTable;
  private PauseButtonTable pauseButtonTable;
  private final Viewport uiViewport;
  private boolean paused;

  private final Consumer<GamePausedEvent> gamePausedEventListener = this::onGamePausedEvent;

  public UIView(Stage gameUIStage, boolean debugMode, Vector2 defaultViewportSize) {
    batch = new SpriteBatch();

    uiViewport = new ScreenViewport();

    this.uiStack = new Stack();
    uiStack.setFillParent(true);

    uiTable = new Table();
    uiStack.add(uiTable);

    this.gameUIStage = gameUIStage;
    gameUIStage.setViewport(uiViewport);
    gameUIStage.addActor(uiStack);
    gameUIStage.setDebugAll(debugMode);

    setupUIElements();
  }

  /**
   * Add subscribers required by the different UI subtables using the subscription function in the
   * given Game Controller Screen.
   *
   * @param gameEventBus the game event bus the subscribers should be registered using
   */
  public void attachSubscriptions(GameEventBus gameEventBus, GameEventBus systemEventBus) {
    systemEventBus.subscribe(GamePausedEvent.class, gamePausedEventListener);

    this.healthBarTable.addSubscribers(gameEventBus);
    this.levelBarTable.addSubscribers(gameEventBus);
    this.inventoryTable.addSubscribers(gameEventBus);
    this.ammoCountTable.addSubscribers(gameEventBus);
  }

  public void attachMethodCalls(UIModelInputMethods gameModelUIInputMethods) {
    this.pauseButtonTable.addMethodCalls(gameModelUIInputMethods);
    this.pauseMenuTable.addMethodCalls(gameModelUIInputMethods);
  }

  @Override
  public void resize(int width, int height) {
    uiViewport.update(width, height, true);
  }

  @Override
  public void render(float deltaTime) {
    uiViewport.apply();

    batch.setProjectionMatrix(uiViewport.getCamera().combined);

    batch.begin();

    // TODO: Implement with Debug Mode Properly
    // if (isInDebug) {
    //  debugFont.draw(batch, "Player position: %d, %d".formatted((int) playerTransform.position.x,
    // (int)playerTransform.position.y), 400,400);
    // }

    batch.end();

    gameUIStage.act(deltaTime);

    gameUIStage.draw();
  }

  private void onGamePausedEvent(GamePausedEvent event) {
    if (event.isPaused()) {
      pause();
    } else {
      unPause();
    }
  }

  public void pause() {
    paused = true;
    uiStack.addActorBefore(uiTable, pauseMenuTable);
  }

  public void unPause() {
    paused = false;
    uiStack.removeActor(pauseMenuTable);
  }

  /**
   * If the the pause menu is currently open.
   *
   * @return true if it is, otherwise false.
   */
  public boolean paused() {
    return paused;
  }

  /**
   * Function ran at the end of the constructor to initialise the various sub-tables composing the
   * different UI elements. Add any new desired UI elements here. To be able to add subscribers,
   * they should be private instance variables!
   */
  private void setupUIElements() {
    this.inventoryTable = new InventoryTable();
    this.healthBarTable = new HealthBarTable();
    this.levelBarTable = new LevelBarTable();
    this.ammoCountTable = new AmmoCountTable();
    this.pauseButtonTable = new PauseButtonTable();
    this.pauseMenuTable = new PauseMenuTable();

    uiTable
        .add(healthBarTable)
        .size(Value.percentWidth(0.07f, uiTable), Value.percentWidth(0.14f, uiTable))
        .top()
        .left();
    uiTable
        .add(pauseButtonTable)
        .size(Value.percentWidth(0.06f, uiTable), Value.percentWidth(0.06f, uiTable))
        .top()
        .right();
    uiTable.row();
    uiTable
        .add(levelBarTable)
        .size(Value.percentWidth(0.07f, uiTable), Value.percentWidth(0.14f, uiTable))
        .top()
        .left();
    uiTable.row();
    uiTable
        .add(ammoCountTable)
        .size(Value.percentWidth(0.12f, uiTable), Value.percentWidth(0.12f, uiTable))
        .expand()
        .top()
        .right();
    uiTable
        .add(inventoryTable)
        .size(Value.percentWidth(0.12f, uiTable), Value.percentWidth(0.12f, uiTable))
        .expand()
        .bottom()
        .right();
  }
}
