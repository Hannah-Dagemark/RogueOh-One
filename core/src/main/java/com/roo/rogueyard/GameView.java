package com.roo.rogueyard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableElement;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.render.GameRenderableMap;
import com.roo.rogueyard.render.RenderableElementTypes;
import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.utils.MarchingSquares;
import com.roo.rogueyard.shared.game.GameModel;

import com.roo.rogueyard.shared.game.event.CreateVisualMapEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import com.roo.rogueyard.shared.game.world.WorldManager;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The view part of MVC.
 */
public class GameView {
    private final SpriteBatch batch;
    private final GameRenderableFactory renderableFactory;

    private final Map<Entity, GameRenderable> renderableEntities = new HashMap<>();
    private final Map<RenderableElementTypes, GameRenderableElement> renderableElements = new HashMap<>();

    private final OrthographicCamera camera;
    private TransformComponent playerTransform;
    private GameRenderableMap currentMap;

    private Viewport gameViewport;

    private Viewport uiViewport;

    public final Consumer<TransformPlayerEvent> transformPlayerListener = this::onTransformPlayerEvent;
    public final Consumer<CreateVisualEvent> createVisualListener = this::onCreateVisualEvent;
    public final Consumer<CreateVisualMapEvent> createVisualMapListener = this::onCreateVisualMapEvent;
    public final Consumer<DestroyVisualEvent> destroyVisualListener = this::onDestroyVisualEvent;
    public final Consumer<UpdateHealthEvent> updateHealthListener = this::onUpdateHealthEvent;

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

        addUiElements();
    }

    private static ShapeRenderer debugRenderer = new ShapeRenderer();
    private static void drawDebugLine(Vector2 start, Vector2 end, int lineWidth, Color color, Matrix4 projectionMatrix)
    {
        Gdx.gl.glLineWidth(lineWidth);
        debugRenderer.setProjectionMatrix(projectionMatrix);
        debugRenderer.begin(ShapeRenderer.ShapeType.Line);
        debugRenderer.setColor(color);
        debugRenderer.line(start, end);
        debugRenderer.end();
        Gdx.gl.glLineWidth(1);
    }

    /**
     * Renders everything in the GameView.
     */
    public void render(float deltaTime) {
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
        batch.end();

        float[][] map = WorldManager.getInstance().getCurrentLayer().getLayerLayoutFloat(0.25f);
        Vector2[] lines = MarchingSquares.march(map, 0.25f, 1);
        Vector2 offset = new Vector2(map.length, map[0].length).scl(-0.5f);
        Vector2 scale = new Vector2(5*4*4, -5*4*4);
        for (int i = 0; i < lines.length / 2; i++) {
          drawDebugLine(
                  new Vector2(lines[i*2]).add(offset).scl(scale),
                  new Vector2(lines[i*2+1]).add(offset).scl(scale),
                  1, Color.WHITE, camera.combined);
        }

        /* Handle rendering UI elements */
        uiViewport.apply();

        batch.setProjectionMatrix(uiViewport.getCamera().combined);

        batch.begin();
        for (var renderable : renderableElements.values()) {
            renderable.draw(batch);
        }
        batch.end();
    }

    /**
     * Handles CreateVisualEvent events.
     */
    private void onCreateVisualMapEvent(CreateVisualMapEvent event) {
        currentMap = new GameRenderableMap(event.mapLayout());
    }

    /**
     * Handles CreateVisualEvent events.
     */
    private void onCreateVisualEvent(CreateVisualEvent event) {
        renderableEntities.put(
                event.entity(),
                renderableFactory.fromVisualComponent(
                        event.visualComponent(),
                        event.entity()));
    }

    /**
     * Handles CreateVisualEvent events.
     */
    private void onDestroyVisualEvent(DestroyVisualEvent event) {
        renderableEntities.remove(event.entity());
    }

    /**
     * handles UpdateHealthEvent events, which notify that an entity has had their
     * health impacted in some way
     *
     * @param event target UpdateHealthEvent
     */
    private void onUpdateHealthEvent(UpdateHealthEvent event) {
        if (event.entity().getClass() == PlayerEntity.class) {
            float health = event.healthComponent().health;
            float maxHealth = event.healthComponent().maxHealth;
            float healthFactor = health / maxHealth;
            Vector2 spriteRegion;
            if (healthFactor > 0.9) {
                spriteRegion = new Vector2(0, 0);
            } else if (healthFactor > 0.8) {
                spriteRegion = new Vector2(0, 1);
            } else if (healthFactor > 0.7) {
                spriteRegion = new Vector2(0, 2);
            } else if (healthFactor > 0.6) {
                spriteRegion = new Vector2(1, 0);
            } else if (healthFactor > 0.5) {
                spriteRegion = new Vector2(1, 1);
            } else if (healthFactor > 0.4) {
                spriteRegion = new Vector2(1, 2);
            } else if (healthFactor > 0.3) {
                spriteRegion = new Vector2(2, 0);
            } else if (healthFactor > 0.2) {
                spriteRegion = new Vector2(2, 1);
            } else if (healthFactor > 0.1) {
                spriteRegion = new Vector2(2, 2);
            } else {
                spriteRegion = new Vector2(3, 0);
            }
            renderableElements.get(RenderableElementTypes.HEALTHBAR).selectSpriteOnSheet(spriteRegion);
        }
    }

    /**
     * Helper function to add UI elements upon loading game
     */
    private void addUiElements() {
        renderableElements.put(
                RenderableElementTypes.HEALTHBAR,
                renderableFactory.fromElement(RenderableElementTypes.HEALTHBAR,
                        new Vector2(64, camera.viewportHeight - 142)));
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

    /**
     * Free up the resources taken up by this class.
     */
    public void dispose() {
        batch.dispose();
    }

    /**
     * Update the camera's position to have the player centered
     */
    public void updateCameraPosition() {
        if (playerTransform != null) {
            camera.position.set(playerTransform.position, 0);
        }
    }
}
