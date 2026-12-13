/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.event.events.CreateVisualEntityEvent;
import com.roo.rogueyard.shared.game.event.events.DestroyVisualEntityEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class CreateDestroyVisualEventTest extends IntegrationTest {
  @Test
  void testAddVisualComponent() {
    var entity = EntityManager.getInstance().createEntity();
    entity.addComponent(new TransformComponent(new Vector2()));

    // Adding the component leads to a CreateVisualEntityEvent being queued.
    entity.addComponent(new VisualComponent(VisualType.PLAYER));

    var happened = new ArrayList<>();
    gameModel
        .getExternalEventBus()
        .subscribe(
            CreateVisualEntityEvent.class,
            e -> {
              if (e.entity() == entity) happened.add(true);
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

    // Removing the component leads to a DestroyVisualEntityEvent being queued.
    entity.removeComponent(VisualComponent.class);

    var happened = new ArrayList<>();
    gameModel
        .getExternalEventBus()
        .subscribe(
            DestroyVisualEntityEvent.class,
            e -> {
              if (e.entity() == entity) happened.add(true);
            });

    // Before the update the event should not have been recieved.
    assertTrue(happened.isEmpty());

    gameModel.update(0);

    // After an update the event must have been recieved by the listener.
    assertEquals(1, happened.size());
  }
}
