package com.roo.rogueyard;
/* (C)2026 */

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.render.GameRenderableMap;
import com.roo.rogueyard.render.RenderableElementTypes;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualMapEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import java.util.ArrayList;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** The view part of MVC. */
public class GameView {
  private final SpriteBatch batch;
  private final GameRenderableFactory renderableFactory;

  private final Map<Entity, GameRenderable> renderableEntities = new HashMap<>();
  private final List<GameRenderableElement> renderableElements = new ArrayList<>();
  private final List<GameRenderableElement> renderableElementsHover = new ArrayList<>();

  private final OrthographicCamera camera;
  private TransformComponent playerTransform;
  private GameRenderableMap currentMap;
  public final OrthographicCamera camera;
  private TransformComponent playerTransform;

  private final Viewport gameViewport;

  private final Viewport uiViewport;

  public final Consumer<TransformPlayerEvent> transformPlayerListener =
      this::onTransformPlayerEvent;
  public final Consumer<CreateVisualEntityEvent> createVisualEntityListener =
      this::onCreateVisualEntityEvent;
  public final Consumer<DestroyVisualEntityEvent> destroyVisualEntityListener =
      this::onDestroyVisualEntityEvent;
  public final Consumer<TransformPlayerEvent> transformPlayerListener =
      this::onTransformPlayerEvent;
  public final Consumer<CreateVisualEvent> createVisualListener = this::onCreateVisualEvent;
  public final Consumer<CreateVisualMapEvent> createVisualMapListener =
      this::onCreateVisualMapEvent;
  public final Consumer<DestroyVisualEvent> destroyVisualListener = this::onDestroyVisualEvent;
  public final Consumer<UpdateHealthEvent> updateHealthListener = this::onUpdateHealthEvent;

  public GameView() {
    camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    camera.position.set(camera.viewportWidth / 2f, camera.viewportHeight / 2f, 0);
    camera.update();
  public GameView(GameModel model) {
    currentMap = new GameRenderableMap(); // placeholder map
    camera = new OrthographicCamera(1920, 1080);
    camera.position.set(camera.viewportWidth / 2f, camera.viewportHeight / 2f, 0);
    camera.update();

    batch = new SpriteBatch();
    renderableFactory = new GameRenderableFactory();

    gameViewport = new FitViewport(camera.viewportWidth, camera.viewportHeight, camera);
    gameViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

    uiViewport = new ScreenViewport();
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
  }

  /**
   * Handles the effects on the view of the screen being resized
   *
   * @param width new screen width
   * @param height new screen height
   */
  public void resize(int width, int height) {
    for (GameRenderableElement element : renderableElements) {
      element.updateRelativeSize(
          width - uiViewport.getScreenWidth(), height - uiViewport.getScreenHeight());
    }
    gameViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
  }
    uiViewport = new ScreenViewport();
    uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

    addUiElements();
  }

  /** Renders everything in the GameView. */
  public void render(float deltaTime) {
    /* Handle rendering game world entities */
    gameViewport.apply();
    updateCameraPosition();
    camera.update();

    batch.setProjectionMatrix(camera.combined);

    batch.begin();
    for (var renderable : renderableEntities.values()) {
      renderable.draw(batch);
    }
    batch.end();
    batch.begin();

    currentMap.draw(batch);

    for (var renderable : renderableEntities.values()) {
      renderable.draw(batch);
    }
    batch.end();

    /* Handle rendering UI elements */
    uiViewport.apply();

    batch.setProjectionMatrix(uiViewport.getCamera().combined);

    batch.begin();
    for (var renderable : renderableElements) {
      renderable.draw(batch);
    }
    for (var renderable : renderableElementsHover) {
      renderable.drawHover(batch);
    }
    batch.end();
  }
    batch.begin();
    for (var renderable : renderableElements.values()) {
      renderable.draw(batch);
    }
    batch.end();
  }

  /** Handles CreateVisualEntityEvent events. */
  private void onCreateVisualEntityEvent(CreateVisualEntityEvent event) {
    renderableEntities.put(
        event.entity(),
        renderableFactory.fromVisualComponent(event.visualComponent(), event.entity()));
  }
  /** Handles CreateVisualEvent events. */
  private void onCreateVisualMapEvent(CreateVisualMapEvent event) {
    currentMap = new GameRenderableMap(event.mapLayout());
  }

  /** Handles CreateVisualEvent events. */
  private void onCreateVisualEvent(CreateVisualEvent event) {
    renderableEntities.put(
        event.entity(),
        renderableFactory.fromVisualComponent(event.visualComponent(), event.entity()));
  }

  /** Handles CreateVisualEntityEvent events. */
  private void onDestroyVisualEntityEvent(DestroyVisualEntityEvent event) {
    renderableEntities.remove(event.entity());
  }

  /** Helper function to add UI elements upon loading game */
  public void addUiElement(GameRenderableElement renderableElement) {
    renderableElements.add(renderableElement);
  }

  /** Helper function to add UI hover element */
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

  /**
   * Handles TransformPlayerEvent events
   *
   * @param event the TransformPlayerEvent dispatched from the event bus
   */
  private void onTransformPlayerEvent(TransformPlayerEvent event) {
    playerTransform = event.transformComponent();
    updateCameraPosition();
  }

  /** Free up the resources taken up by this class. */
  public void dispose() {
    batch.dispose();
  }

  /** Update the camera's position to have the player centered */
  public void updateCameraPosition() {
    if (playerTransform != null) {
      camera.position.set(playerTransform.position, 0);
    }
  }
}
