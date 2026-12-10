/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.render.element.elements.HealthBarTable;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.UpdateInventoryEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.badlogic.gdx.graphics.g3d.particles.ParticleChannels.TextureRegion;

public class UIView implements View {

  private final SpriteBatch batch;
  private final Stage gameUIStage;
  private final Table uiTable;
  private Table inventoryTable;
  private HealthBarTable healthBarTable;

  private final Viewport uiViewport;

  private final List<GameRenderableElement> renderableElements = new ArrayList<>();
  private final List<GameRenderableElement> renderableElementsHover = new ArrayList<>();

  public final Consumer<UpdateInventoryEvent> updateInventoryEventListener =
      this::onUpdateInventoryEvent;

  public UIView(Stage gameUIStage) {
    this.gameUIStage = gameUIStage;

    uiTable = new Table();
    uiTable.setFillParent(true);
    gameUIStage.addActor(uiTable);

    batch = new SpriteBatch();

    uiViewport = new ScreenViewport();
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

    setupUIElements();
  }

  public void addSubscribers(GameControllerScreen gameController) {
    this.healthBarTable.addSubscribers(gameController);
  }

  @Override
  public void resize(int width, int height) {
    for (GameRenderableElement element : renderableElements) {
      element.updateRelativeSize(
          width - uiViewport.getScreenWidth(), height - uiViewport.getScreenHeight());
    }
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
  }

  @Override
  public void render(float deltaTime) {
    /* Handle rendering UI elements */
    uiViewport.apply();

    batch.setProjectionMatrix(uiViewport.getCamera().combined);

    batch.begin();

    // TODO: Add this to debug:
    /*
    BitmapFont testFont = Assets.getFont("inter.ttf", Assets.FontSize.BIG);
    testFont.setColor(0.3f, 0.2f, 1, 1);
    testFont.getData().setScale(1,1);
    testFont.draw(batch, "Player position: %d, %d".formatted((int)playerTransform.position.x, (int)playerTransform.position.y), 400,400);
     */
    for (var renderable : renderableElements) {
      renderable.draw(batch);
    }
    for (var renderable : renderableElementsHover) {
      renderable.drawHover(batch);
    }
    batch.end();

    gameUIStage.act(deltaTime);

    gameUIStage.draw();
  }

  private void setupUIElements() {
    this.inventoryTable = new Table();
    this.healthBarTable = new HealthBarTable();

    uiTable.add(healthBarTable).expand().top().left();
    uiTable.add(inventoryTable).expand().bottom().right();
  }

  private void onUpdateInventoryEvent(UpdateInventoryEvent event) {

    Image primaryItemSlot = new Image();
  }

  /** Helper function to add UI element */
  public void addUiElement(GameRenderableElement renderableElement) {
    renderableElements.add(renderableElement);
  }

  /** Helper function to add a UI element to the list of UI elements whose hover renders are ran */
  public void addUiElementHover(GameRenderableElement renderableElement) {
    renderableElementsHover.add(renderableElement);
  }

  /**
   * Looks for an element in the screen UI elements which overlaps with the location
   *
   * @param location location for which to find an element which the location is inside of
   * @return null if no element is present at the location, otherwise the element present at the
   *     location
   */
  public GameRenderableElement findElementAtLocation(Vector2 location) {
    if (!renderableElementsHover.isEmpty()) {
      List<GameRenderableElement> toRemove = new ArrayList<>();
      for (GameRenderableElement element : renderableElementsHover) {
        Vector3 projectedLocation = uiViewport.getCamera().unproject(new Vector3(location, 0));
        if (element.getHitbox().contains(projectedLocation.x, projectedLocation.y)) {
          return null;
        } else {
          toRemove.add(element);
        }
      }
      for (GameRenderableElement element : toRemove) {
        renderableElementsHover.remove(element);
      }
    }
    for (GameRenderableElement element : renderableElements) {
      Vector3 projectedLocation = uiViewport.getCamera().unproject(new Vector3(location, 0));
      if (element.getHitbox().contains(projectedLocation.x, projectedLocation.y)) {
        return element;
      }
    }
    return null;
  }
}
