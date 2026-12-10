/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard;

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
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualLayerEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.PlayerCreatedEvent;
import com.roo.rogueyard.shared.game.physics.LayerBodyFactory;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

  /** Render debug views. */
  private final boolean debug;

  private final SpriteBatch batch;
  private final GameRenderableFactory renderableFactory;

  private final Map<Entity, GameRenderable> renderableEntities = new HashMap<>();
  private final List<GameRenderableElement> renderableElements = new ArrayList<>();
  private final List<GameRenderableElement> renderableElementsHover = new ArrayList<>();

  private final Viewport gameViewport;
  private final Viewport uiViewport;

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
    gameViewport.update(width, height);
    uiViewport.update(width, height, true);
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

  /**
   * Handles PlayerCreatedEvent events.
   *
   * @param event The event dispatched from the event bus.
   */
  private void onPlayerCreatedEvent(PlayerCreatedEvent event) {
    playerTransform = event.player().getComponent(TransformComponent.class);
    playerPhysicsBody = event.player().getComponent(PhysicsBodyComponent.class);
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
