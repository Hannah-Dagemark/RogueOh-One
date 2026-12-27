/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.weapon.UseInput;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.events.DescendEvent;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.Usable;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;
import com.roo.rogueyard.shared.game.world.WalkableLayer;
import com.roo.rogueyard.shared.game.world.WorldManager;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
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
  private static final float pickupRange = 5;
  private static final float descendRange = 5;
  private static final float percentageHealingPerSecond = 0.02f;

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

    var health = getComponent(HealthComponent.class);
    health.accumulatedHealing += deltaTime * percentageHealingPerSecond * health.maxHealth;
  }

  /**
   * Makes the player dash if cooldown elapsed.
   *
   * @param movementInput The normalized input vector to dash according to.
   */
  public void dash(Vector2 movementInput) {
    movement.dash(movementInput);
  }

  /**
   * Method called when the player user has inputted an "action" keypress. This checks relevant user
   * items and surroundings for the ability to perform an action, such as using an ability.
   *
   * @param eventBus the eventBus to be used in the case of event dispatches from used items or
   *     interacted-with surroundings.
   */
  public void action(CompositeEventBus eventBus) {
    Entity closestItemEntity = getClosestValidItemEntity();
    DescendPointEntity closestDescendPointEntity = getClosestValidDescendPoint();

    if (closestItemEntity != null) {
      if (closestDescendPointEntity == null
          || distanceToPlayer(closestItemEntity.getComponent(TransformComponent.class).position)
              < distanceToPlayer(
                  closestDescendPointEntity.getComponent(TransformComponent.class).position)) {
        Item item =
            WorldManager.getInstance().getCurrentLayer().pickUpItemEntity(closestItemEntity);
        this.getComponent(InventoryComponent.class).addItem(this, item, eventBus);
      } else {
        publishDescendEvent(eventBus);
      }
    } else {
      if (closestDescendPointEntity != null) {
        publishDescendEvent(eventBus);
      }
    }
  }

  public DescendPointEntity getClosestValidDescendPoint() {
    DescendPointEntity[] descendPoints = WorldManager.getInstance().getCurrentLayerDescendPoints();
    Set<Entity> descendPointEntitySet = Set.of(descendPoints);
    return (DescendPointEntity)
        getClosestEntity(
            descendPointEntitySet,
            this.getComponent(TransformComponent.class).position,
            descendRange);
  }

  public Entity getClosestValidItemEntity() {
    return getClosestEntity(
        WorldManager.getInstance().getCurrentDroppedItems(),
        this.getComponent(TransformComponent.class).position,
        pickupRange);
  }

  private float distanceToPlayer(Vector2 position) {
    return new Vector2(position).sub(this.getComponent(TransformComponent.class).position).len();
  }

  public Entity getClosestEntity(Set<Entity> entitySet, Vector2 positionToApproximate) {
    return getClosestEntity(entitySet, positionToApproximate, 100000);
  }

  public Entity getClosestEntity(
      Set<Entity> entitySet, Vector2 positionToApproximate, float maximumDistance) {
    Vector2 closestEntityPosition = null;
    Entity closestEntity = null;

    for (Entity entity : entitySet) {
      Vector2 entityPosition = entity.getComponent(TransformComponent.class).position;
      float distance = new Vector2(entityPosition).sub(positionToApproximate).len();

      if (distance < maximumDistance) {

        if (closestEntityPosition != null) {
          float closestEntityDistance =
              new Vector2(closestEntityPosition).sub(positionToApproximate).len();
          if (distance < closestEntityDistance) {
            closestEntityPosition = entityPosition;
            closestEntity = entity;
          }
        } else {
          closestEntityPosition = entityPosition;
          closestEntity = entity;
        }
      }
    }
    return closestEntity;
  }

  private void publishDescendEvent(CompositeEventBus eventBus) {
    var event = new DescendEvent(WorldManager.getInstance().getCurrentLayerNumber() + 1);
    eventBus.external.publish(new PlaySoundEvent(AssetSource.DESCEND_POINT, SoundCue.DESCEND));
    eventBus.internal.publish(event);
    eventBus.external.publish(event);
  }

  public void positionPlayerInDescent(WalkableLayer layer) {
    Vector2 playerPosition = this.getComponent(PhysicsBodyComponent.class).body.getPosition();
    if (playerPosition != null) {
      this.getComponent(PhysicsBodyComponent.class)
          .body
          .setTransform(layer.getPlayerSpawnPoint(), 0);
    }
  }

  /**
   * Method called when the player user inputs a "primary" keypress ( typically left mouse button /
   * right trigger ). Any things which may be triggered by a primary click by the user should go
   * here.
   *
   * @param relativePointerPosition the mouse / joystick pointer Position relative to the player at
   *     the time of the input event.
   */
  public void usePrimary(Vector2 relativePointerPosition) {
    if (this.getComponent(InventoryComponent.class).getPrimary() != null) {
      if (this.getComponent(InventoryComponent.class).getPrimary() instanceof Usable) {
        Usable primary = (Usable) this.getComponent(InventoryComponent.class).getPrimary();
        var transform = getComponent(TransformComponent.class);
        var worldPosition = new Vector2(transform.position).add(relativePointerPosition);
        System.out.println(
            "Attacker position "
                + this.getComponent(TransformComponent.class).position
                + "\nAttacked position "
                + worldPosition);
        primary.use(new UseInput(this, worldPosition));
      }
    }
  }

  /**
   * Swaps the hotbar of the player.
   *
   * @param eventBus The event bus to send events over.
   */
  public void swapSlots(CompositeEventBus eventBus) {
    getComponent(InventoryComponent.class).swapSlots(this, eventBus);
  }
}
