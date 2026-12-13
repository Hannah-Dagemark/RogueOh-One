/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.render.element.elements.AmmoCountTable;
import com.roo.rogueyard.render.element.elements.HealthBarTable;
import com.roo.rogueyard.render.element.elements.InventoryTable;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.item.Ammo;

import java.util.ArrayList;
import java.util.List;

/**
 * The View responsible for rendering the User Interface during the main gameplay loop. This
 * includes rendering menu buttons, inventory, health bar, amongst any other things needed in the
 * general UI and player HUD.
 */
public class UIView implements View {

  private final SpriteBatch batch;
  private final Stage gameUIStage;
  private final Table uiTable;
  private InventoryTable inventoryTable;
  private HealthBarTable healthBarTable;
  private AmmoCountTable ammoCountTable;
  private final Viewport uiViewport;

  private final List<GameRenderableElement> renderableElementsHover = new ArrayList<>();

  public UIView(Stage gameUIStage, boolean debugMode) {
    this.gameUIStage = gameUIStage;

    uiTable = new Table();
    uiTable.setFillParent(true);
    gameUIStage.addActor(uiTable);
    gameUIStage.setDebugAll(debugMode);

    batch = new SpriteBatch();

    uiViewport = new ScreenViewport();
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

    setupUIElements();
  }

  /**
   * Add subscribers required by the different UI subtables using the subscription function in the
   * given Game Controller Screen.
   *
   * @param gameController which game controller screen the subscribers should be registered using
   */
  public void addSubscribers(GameControllerScreen gameController) {
    this.healthBarTable.addSubscribers(gameController);
    this.inventoryTable.addSubscribers(gameController);
    this.ammoCountTable.addSubscribers(gameController);
  }

  @Override
  public void resize(int width, int height) {
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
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

  /**
   * Function ran at the end of the constructor to initialise the various sub-tables composing the
   * different UI elements. Add any new desired UI elements here. To be able to add subscribers,
   * they should be private instance variables!
   */
  private void setupUIElements() {
    this.inventoryTable = new InventoryTable();
    this.healthBarTable = new HealthBarTable();
    this.ammoCountTable = new AmmoCountTable();

    uiTable.add(ammoCountTable).expand().top().right().minSize(128,128);
    uiTable.add(healthBarTable).expand().top().left().minSize(128, 128);
    uiTable.add(inventoryTable).expand().bottom().right().minSize(128, 128);
  }
}
