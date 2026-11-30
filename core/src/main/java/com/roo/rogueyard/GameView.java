package com.roo.rogueyard;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The view part of MVC.
 */
public class GameView {
    private final SpriteBatch batch;
    private final GameRenderableFactory renderableFactory;

    private final Map<Entity, GameRenderable> renderables = new HashMap<>();

    private final OrthographicCamera camera;
    private TransformComponent playerTransform;

    public final Consumer<TransformPlayerEvent> transformPlayerListener = this::onTransformPlayerEvent;
    public final Consumer<CreateVisualEvent> createVisualListener = this::onCreateVisualEvent;
    public final Consumer<DestroyVisualEvent> destroyVisualListener = this::onDestroyVisualEvent;

    public GameView(GameModel model) {
        camera = new OrthographicCamera(1920,1080);
        camera.position.set(camera.viewportWidth / 2f, camera.viewportHeight / 2f, 0);
        camera.update();

        batch = new SpriteBatch();
        renderableFactory = new GameRenderableFactory();
    }

    /**
     * Renders everything in the GameView.
     */
    public void render(float deltaTime) {
        updateCameraPosition();
        camera.update();

        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        for (var renderable : renderables.values()) {
            renderable.draw(batch);
        }
        batch.end();
    }

    /**
     * Handles CreateVisualEvent events.
     */
    private void onCreateVisualEvent(CreateVisualEvent event) {
        renderables.put(
                event.entity(),
                renderableFactory.fromVisualComponent(
                        event.visualComponent(),
                        event.entity()));
    }

    /**
     * Handles CreateVisualEvent events.
     */
    private void onDestroyVisualEvent(DestroyVisualEvent event) {
        renderables.remove(event.entity());
    }

    /**
     * Handles TransformPlayerEvent events
     * @param event the TransformPlayerEvent dispatched from the event bus
     */
    private void onTransformPlayerEvent(TransformPlayerEvent event) {
        playerTransform = event.transformComponent();
        updateCameraPosition(); }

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
