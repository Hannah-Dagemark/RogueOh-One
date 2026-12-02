package com.roo.rogueyard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The view part of MVC.
 */
public class GameView {
    private final SpriteBatch batch;
    private final GameRenderableFactory renderableFactory;

    private final Map<Entity, GameRenderable> renderableEntities = new HashMap<>();
    private final List<GameRenderableElement> renderableElements = new ArrayList<>();
    private final List<GameRenderableElement> renderableElementsHover = new ArrayList<>();

    public final OrthographicCamera camera;
    private TransformComponent playerTransform;

    private final Viewport gameViewport;

    private final Viewport uiViewport;

    public final Consumer<TransformPlayerEvent> transformPlayerListener = this::onTransformPlayerEvent;
    public final Consumer<CreateVisualEntityEvent> createVisualEntityListener = this::onCreateVisualEntityEvent;
    public final Consumer<DestroyVisualEntityEvent> destroyVisualEntityListener = this::onDestroyVisualEntityEvent;

    public GameView() {
        camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(camera.viewportWidth / 2f, camera.viewportHeight / 2f, 0);
        camera.update();

        batch = new SpriteBatch();
        renderableFactory = new GameRenderableFactory();

        gameViewport = new FitViewport(camera.viewportWidth, camera.viewportHeight, camera);
        gameViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        uiViewport = new ScreenViewport();
        uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    public void resize(int width, int height) {
        for ( GameRenderableElement element : renderableElements) {
            element.updateRelativePosition(width - uiViewport.getScreenWidth(), height - uiViewport.getScreenHeight());
        }
        gameViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        uiViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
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

    /**
     * Handles CreateVisualEntityEvent events.
     */
    private void onCreateVisualEntityEvent(CreateVisualEntityEvent event) {
        renderableEntities.put(
                event.entity(),
                renderableFactory.fromVisualComponent(
                        event.visualComponent(),
                        event.entity()));
    }

    /**
     * Handles CreateVisualEntityEvent events.
     */
    private void onDestroyVisualEntityEvent(DestroyVisualEntityEvent event) {
        renderableEntities.remove(event.entity());
    }

    /**
     * Helper function to add UI elements upon loading game
     */
    public void addUiElement( GameRenderableElement renderableElement) {
        renderableElements.add(renderableElement);
    }

    public void addUiElementHover( GameRenderableElement renderableElement) {
        renderableElementsHover.add(renderableElement);
    }

    public GameRenderableElement findElementAtLocation(Vector2 location) {
        if ( !renderableElementsHover.isEmpty() ) {
            List<GameRenderableElement> toRemove = new ArrayList<>();
            for ( GameRenderableElement element : renderableElementsHover ) {
                System.out.println("Checking position of hover element " + element);
                Vector2 position = element.getPosition();
                Vector2 size = element.getSize();
                if (checkHitboxAgainstViewport(position, size, location, uiViewport)) {
                    return null;
                } else {
                    toRemove.add(element);
                }
            }
            for ( GameRenderableElement element : toRemove) {
                renderableElementsHover.remove(element);
            }
        }
        for ( GameRenderableElement element : renderableElements ) {
            System.out.println("Checking position of element " + element);
            Vector2 position = element.getPosition();
            Vector2 size = element.getSize();
            if (checkHitboxAgainstViewport(position, size, location, uiViewport)) {
                return element;
            }
        }
        return null;
    }

    private boolean checkHitboxAgainstViewport(Vector2 viewportRelativePosition, Vector2 viewportRelativesSize, Vector2 independentPostion, Viewport viewport) {
        Vector3 actualPosition = viewport.unproject(new Vector3(viewportRelativePosition, 0));
        boolean withinXRange = independentPostion.x > actualPosition.x && independentPostion.x < actualPosition.x + viewportRelativesSize.x;
        boolean withinYRange = independentPostion.y > actualPosition.y && independentPostion.y < actualPosition.y + viewportRelativesSize.y;
        System.out.printf("Determined withinX %b and withinY %b positions %f,%f and %f,%f %n", withinXRange, withinYRange, independentPostion.x, actualPosition.x, independentPostion.y, actualPosition.y);
        return withinXRange && withinYRange;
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
