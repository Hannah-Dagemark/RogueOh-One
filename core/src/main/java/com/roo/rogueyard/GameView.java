package com.roo.rogueyard;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.render.GameRenderableMap;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.GameModel;

import com.roo.rogueyard.shared.game.event.CreateVisualMapEvent;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;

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
    private GameRenderableMap currentMap = new GameRenderableMap();

    public final Consumer<CreateVisualEvent> createVisualListener = this::onCreateVisualEvent;
    public final Consumer<CreateVisualMapEvent> createVisualMapListener = this::onCreateVisualMapEvent;
    public final Consumer<DestroyVisualEvent> destroyVisualListener = this::onDestroyVisualEvent;

    public GameView(GameModel model) {
        currentMap = new GameRenderableMap();
        batch = new SpriteBatch();
        renderableFactory = new GameRenderableFactory();
    }

    /**
     * Renders everything in the GameView.
     */
    public void render(float deltaTime) {
        batch.begin();
        currentMap.draw(batch); // TODO: ???
        for (var renderableEntity : renderableEntities.values()) {
            renderableEntity.draw(batch);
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
     * Free up the resources taken up by this class.
     */
    public void dispose() {
        batch.dispose();
    }
}
