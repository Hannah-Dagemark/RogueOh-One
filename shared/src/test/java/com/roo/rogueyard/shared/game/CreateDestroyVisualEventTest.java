package com.roo.rogueyard.shared.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.DestroyVisualEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

class CreateDestroyVisualEventTest extends IntegrationTest {
    @Test
    void testAddVisualComponent() {
        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new TransformComponent(new Vector2()));

        // Adding the component leads to a CreateVisualEvent being queued.
        entity.addComponent(new VisualComponent(VisualType.PLAYER));

        var happened = new ArrayList<>();
        gameModel.getExternalEventBus().subscribe(
                CreateVisualEvent.class,
                (e) -> {
                    if (e.entity() == entity)
                        happened.add(true);
                });

        // Before the update the event should not have been recieved.
        assertTrue(happened.isEmpty());

        gameModel.update(0);

        // After an update the event should have been recieved by the listener.
        assertEquals(1, happened.size());
    }

    @Test
    void testRemoveVisualComponent() {
        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new TransformComponent(new Vector2()));
        entity.addComponent(new VisualComponent(VisualType.PLAYER));

        // Removing the component leads to a DestroyVisualEvent being queued.
        entity.removeComponent(VisualComponent.class);

        var happened = new ArrayList<>();
        gameModel.getExternalEventBus().subscribe(
                DestroyVisualEvent.class,
                (e) -> {
                    if (e.entity() == entity)
                        happened.add(true);
                });

        // Before the update the event should not have been recieved.
        assertTrue(happened.isEmpty());

        gameModel.update(0);

        // After an update the event must have been recieved by the listener.
        assertEquals(1, happened.size());
    }
}
