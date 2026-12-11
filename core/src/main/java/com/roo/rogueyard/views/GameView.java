/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

/* (C)2026 */

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.debug.DebugWallRenderer;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.render.GameRenderableLayer;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualLayerEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.LayerBodyFactory;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** The view part of MVC. */
public class GameView {
  /** The multiplicative factor from hitbox resolution to sprite resolution. */
  private static final float hitboxToSpriteScaleFactor = 7f;

  /** The resolution multiplier for the layer layout used for generating the layer sprite. */
  public static final float layerSpriteResolutionFactor =
      hitboxToSpriteScaleFactor * LayerBodyFactory.layerHitboxBaseScale;

  /** The scale factor for the sprite of all objects from model. */
  public static final float modelSpriteScaleFactor = 1f / hitboxToSpriteScaleFactor;

  /** The default aspect ratio of the game viewport. */
  public static final Vector2 defaultAspectRatio = new Vector2(16f, 9f);

  /** The default viewport width in pixels. */
  public static final float defaultViewportWidth = 1920f;

  /** The base amount of zoom on the camera. */
  private static final float baseCameraZoom = 0.25f;

  /** Render debug views. */
  private final boolean debug;

  private final SpriteBatch batch;
  private final GameRenderableFactory renderableFactory;

  private final Map<Entity, GameRenderable> renderableEntities = new HashMap<>();

  private final Viewport gameViewport;

  public final OrthographicCamera camera;

  private TransformComponent playerTransform;
  private GameRenderableLayer currentMap;

  public final Consumer<TransformPlayerEvent> transformPlayerListener =
      this::onTransformPlayerEvent;
  public final Consumer<CreateVisualEntityEvent> createVisualEntityListener =
      this::onCreateVisualEntityEvent;
  public final Consumer<DestroyVisualEntityEvent> destroyVisualEntityListener =
      this::onDestroyVisualEntityEvent;
  public final Consumer<CreateVisualLayerEvent> createVisualMapListener =
      this::onCreateVisualLayerEvent;

  public GameView(boolean devMode) {
    this.debug = devMode;

    batch = new SpriteBatch();
    renderableFactory = new GameRenderableFactory();

    Vector2 viewportSize = defaultAspectRatio.scl(defaultViewportWidth / defaultAspectRatio.x);
    this.camera = new OrthographicCamera(viewportSize.x, viewportSize.y);
    camera.zoom = baseCameraZoom * GameView.modelSpriteScaleFactor;
    camera.update();

    gameViewport = new FillViewport(viewportSize.x, viewportSize.y, camera);
    gameViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
  }

  /**
   * Handles the effects on the view of the screen being resized
   *
   * @param width new screen width
   * @param height new screen height
   */
  public void resize(int width, int height) {
    gameViewport.update(width, height);
  }

  /** Renders everything in the GameView. */
  public void render(float deltaTime) {
    if (currentMap == null) {
      return;
    }

    /* Handle rendering game world entities */
    gameViewport.apply();
    updateCameraPosition();
    camera.update();

    batch.setProjectionMatrix(camera.combined);

    batch.begin();

    currentMap.draw(batch);

    for (var renderable : renderableEntities.values()) {
      renderable.draw(batch);
    }

    currentMap.drawWalls(batch);

    batch.end();

    if (debug) {
      renderDebug();
    }
  }

  /** Renders all debug visuals. */
  private void renderDebug() {
    DebugWallRenderer.render(camera.combined);
  }

  /** Handles CreateVisualEntityEvent events. */
  private void onCreateVisualEntityEvent(CreateVisualEntityEvent event) {
    renderableEntities.put(
        event.entity(),
        renderableFactory.fromVisualComponent(event.visualComponent(), event.entity()));
  }

  /** Handles CreateVisualLayerEvent events. */
  private void onCreateVisualLayerEvent(CreateVisualLayerEvent event) {
    currentMap =
        new GameRenderableLayer(
            event.layer().getLayerLayout(GameView.layerSpriteResolutionFactor),
            GameView.modelSpriteScaleFactor);
  }

  /** Handles CreateVisualEntityEvent events. */
  private void onDestroyVisualEntityEvent(DestroyVisualEntityEvent event) {
    renderableEntities.remove(event.entity());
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

  /** Get the game camera. */
  public OrthographicCamera getCamera() {
    return camera;
  }
}
