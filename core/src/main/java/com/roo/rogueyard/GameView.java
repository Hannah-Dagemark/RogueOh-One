package com.roo.rogueyard;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.render.GameRenderableFactory;
import com.roo.rogueyard.render.RenderableElementTypes;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;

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
    private final Map<RenderableElementTypes, GameRenderable> renderableElements = new HashMap<>();

    public final Consumer<CreateVisualEvent> createVisualListener = this::onCreateVisualEvent;
    public final Consumer<DestroyVisualEvent> destroyVisualListener = this::onDestroyVisualEvent;
    public final Consumer<UpdateHealthEvent> updateHealthListener = this::onUpdateHealthEvent;

    public GameView(GameModel model) {
        batch = new SpriteBatch();
        renderableFactory = new GameRenderableFactory();

        addUiElements();
    }

    /**
     * Renders everything in the GameView.
     */
    public void render(float deltaTime) {


        batch.begin();
        for (var renderable : renderableEntities.values()) {
            renderable.draw(batch);
        }
        batch.end();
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

    private void onUpdateHealthEvent(UpdateHealthEvent event) {
        if (event.entity().getClass() == PlayerEntity.class) {

        }
    }

    private void addUiElements() {
        renderableElements.put(
            RenderableElementTypes.HEALTHBAR,
            renderableFactory.fromElementSprite()
        )
    }

    /**
     * Free up the resources taken up by this class.
     */
    public void dispose() {
        batch.dispose();
    }
}
