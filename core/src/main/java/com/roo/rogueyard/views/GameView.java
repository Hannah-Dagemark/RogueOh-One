/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.CameraController;
import com.roo.rogueyard.debug.DebugWallRenderer;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.render.GameRenderableIntroLayer;
import com.roo.rogueyard.render.GameRenderableLayer;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.events.CreateTutorialLayerEvent;
import com.roo.rogueyard.shared.game.event.events.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.CreateVisualLayerEvent;
import com.roo.rogueyard.shared.game.event.events.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.PlayerCreatedEvent;
import com.roo.rogueyard.shared.game.physics.LayerBodyFactory;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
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

  /** The maximum player velocity the camera will zoom out for. */
  private static final float cameraZoomMaxPlayerVelocity = 10f;

  /**
   * The approximate amount of pixels along the width of the window. Used to match fullscreen
   * graphics to the sprites.
   */
  public static final int horizontalPixelResolution =
      Math.round(defaultViewportWidth * modelSpriteScaleFactor);

  /**
   * The approximate amount of pixels along the height of the window. Calculated using the base
   * camera zoom and sprite scale factor.
   */
  public static final int verticalPixelResolution =
      Math.round(horizontalPixelResolution * (defaultAspectRatio.y / defaultAspectRatio.x));

  /** Render debug views. */
  private final boolean debug;

  private final SpriteBatch batch;
  private final GameRenderableFactory renderableFactory;

  private final Map<Entity, GameRenderable> renderableEntities = new HashMap<>();

  private final Viewport gameViewport;

  public final OrthographicCamera camera;
  public final CameraController cameraController;

  private TransformComponent playerTransform;
  private PhysicsBodyComponent playerPhysicsBody;
  private GameRenderableLayer currentMap;

  public final Consumer<PlayerCreatedEvent> transformPlayerListener = this::onPlayerCreatedEvent;
  public final Consumer<CreateVisualEntityEvent> createVisualEntityListener =
      this::onCreateVisualEntityEvent;
  public final Consumer<DestroyVisualEntityEvent> destroyVisualEntityListener =
      this::onDestroyVisualEntityEvent;
  public final Consumer<CreateVisualLayerEvent> createVisualMapListener =
      this::onCreateVisualLayerEvent;
  public final Consumer<CreateTutorialLayerEvent> createTutorialLayerListener = this::onStartTutorialLayer;

  public GameView(boolean devMode) {
    this.debug = devMode;

    batch = new SpriteBatch();
    renderableFactory = new GameRenderableFactory();

    Vector2 viewportSize = defaultAspectRatio.scl(defaultViewportWidth / defaultAspectRatio.x);
    camera = new OrthographicCamera(viewportSize.x, viewportSize.y);
    camera.zoom = baseCameraZoom * GameView.modelSpriteScaleFactor;
    camera.update();

    cameraController = new CameraController(camera);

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
    updateCameraController(deltaTime);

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

  private void onStartTutorialLayer(CreateTutorialLayerEvent event) {
    currentMap = new GameRenderableIntroLayer(
      event.layer().getLayerLayout(GameView.layerSpriteResolutionFactor), GameView.modelSpriteScaleFactor);
  }

  /** Handles CreateVisualEntityEvent events. */
  private void onDestroyVisualEntityEvent(DestroyVisualEntityEvent event) {
    renderableEntities.remove(event.entity());
  }

  /**
   * Handles PlayerCreatedEvent events.
   *
   * @param event The event dispatched from the event bus.
   */
  private void onPlayerCreatedEvent(PlayerCreatedEvent event) {
    playerTransform = event.transform();
    playerPhysicsBody = event.physicsBody();
    cameraController.setTargetInstant(playerTransform.position);
  }

  /** Free up the resources taken up by this class. */
  public void dispose() {
    batch.dispose();
  }

  /** Update the camera controller. */
  private void updateCameraController(float deltaTime) {
    if (playerTransform != null) {
      cameraController.setTarget(playerTransform.position);
    }
    if (playerPhysicsBody != null) {
      float velocity = playerPhysicsBody.body.getLinearVelocity().len();
      cameraController.setZoomTargetFactor(
          Math.clamp(velocity / cameraZoomMaxPlayerVelocity, 0, 1));
    }
    cameraController.update(deltaTime);
  }

  /** Get the game camera. */
  public OrthographicCamera getCamera() {
    return camera;
  }

  /** Get the camera controller. */
  public CameraController getCameraController() {
    return cameraController;
  }
}
