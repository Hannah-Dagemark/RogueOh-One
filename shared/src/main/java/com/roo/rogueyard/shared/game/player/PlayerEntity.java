/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.Usable;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;
import com.roo.rogueyard.shared.game.world.WalkableLayer;
import com.roo.rogueyard.shared.game.world.WorldManager;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Core Player variant of the Entity class. This class holds the functionality unique to player
 * characters, currently being controlled by users. It is a subclass of the Entity class, making it
 * able to interface with the ECS system. This class should however only hold non-ECS functionality,
 * as ECS functions should be left to systems and components, which are attached in runtime using a
 * factory / wrapper.
 */
public class PlayerEntity extends Entity {
  private PlayerMovement movement;
  private static final float pickupRange = 15;
  private static final float descendRange = 15;

  public PlayerEntity(int id) {
    super(id);
  }

  /** Call when all starting components have been added to the player. */
  public void setup() {
    movement =
        new PlayerMovement(
            getComponent(PhysicsBodyComponent.class).body, getComponent(HealthComponent.class));
  }

  /**
   * Update the player.
   *
   * @param movementInput The normalized input vector to accelerate according to.
   * @param deltaTime The time since last update.
   */
  public void update(Vector2 movementInput, float deltaTime) {
    movement.update(movementInput, deltaTime);
  }

  /**
   * Makes the player dash if cooldown elapsed.
   *
   * @param movementInput The normalized input vector to dash according to.
   */
  public void dash(Vector2 movementInput) {
    movement.dash(movementInput);
  }

  public boolean descendPlayer() {
    DescendPointEntity[] descendPoints = WorldManager.getInstance().getCurrentLayerDescendPoints();
    for (DescendPointEntity descendPoint : descendPoints) {
      Vector2 playerPosition = this.getComponent(TransformComponent.class).position;
      Vector2 descendPointPosition = descendPoint.getComponent(TransformComponent.class).position;
      float distance = new Vector2(descendPointPosition).sub(playerPosition).len();
      if (distance < descendRange) {
        descendPoint.map.descendLayer();
        return true;
      }
    }
    return false;
  }

  public void action(CompositeEventBus eventBus) {
    Set<Entity> itemEntities = WorldManager.getInstance().getCurrentDroppedItems();
    for (Entity itemEntity : itemEntities) {
      Vector2 itemPosition = itemEntity.getComponent(TransformComponent.class).position;
      Vector2 playerPosition = this.getComponent(TransformComponent.class).position;
      float distance = new Vector2(itemPosition).sub(playerPosition).len();
      if (distance < pickupRange) {
        Item item = WorldManager.getInstance().getCurrentLayer().pickUpItemEntity(itemEntity);
        this.getComponent(InventoryComponent.class).addItem(this, item, eventBus);
        return;
      }
    }
  }

  public void positionPlayerInDescent(WalkableLayer layer) {
    System.out.println("Generating player in descend");
    Vector2 playerPosition = this.getComponent(PhysicsBodyComponent.class).body.getPosition();
    if (playerPosition != null) {
      Vector2 availablePosition = layer.getPositionWithSpace(50);
      this.getComponent(PhysicsBodyComponent.class).body.setTransform(availablePosition, 0);
    }
  }

  public void usePrimary(Vector2 pointerPosition) {
    if (this.getComponent(InventoryComponent.class).getPrimary() != null) {
      if (this.getComponent(InventoryComponent.class).getPrimary() instanceof Usable) {
        Usable primary = (Usable) this.getComponent(InventoryComponent.class).getPrimary();
        primary.use(this, pointerPosition);
      }
    }
  }
}
