/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.item.Item;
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
  private static final float baseAcceleration = 1500f;
  private static final float sprintAccelerationFactor = 5f;
  private static final float baseMaxVelocity = 0.001f;
  private static final float sprintMaxVelocityFactor = 3f;
  private static final float pickupRange = 50;

  // NOTE: Placeholder
  private final List<Entity> bullets = new ArrayList<>();

  private boolean sprint;

  public PlayerEntity(int id) {
    super(id);
  }

  /** Makes the player sprint, increasing movement speed. */
  public void sprint() {
    sprint = true;
  }

  /** Makes the player stop sprinting, setting movement speed to the default. */
  public void stopSprint() {
    sprint = false;
  }

  // TODO: Remove was only used for testing
  public void hurtPlayer() {
    this.getComponent(HealthComponent.class).accumulatedDamage.basic = 8;
  }

  public boolean descendPlayer() {
    DescendPointEntity[] descendPoints = WorldManager.getInstance().getCurrentLayerDescendPoints();
    for (DescendPointEntity descendPoint : descendPoints) {
      Vector2 playerPosition = this.getComponent(TransformComponent.class).position;
      Vector2 descendPointPosition = descendPoint.getComponent(TransformComponent.class).position;
      float distance = new Vector2(descendPointPosition).sub(playerPosition).len();
      if (distance < 50) {
        descendPoint.map.descendLayer();

        // NOTE: Placeholder
        for (Entity entity : bullets) {
          EntityManager.getInstance().destroyEntity(entity);
        }
        bullets.clear();

        return true;
      }
    }
    return false;
  }

  public void action(CompositeEventBus eventBus) {
    Set<Entity> itemEntities = WorldManager.getInstance().getCurrentDroppedItems();
    for (Entity itemEntity : itemEntities ) {
      Vector2 itemPosition = itemEntity.getComponent(TransformComponent.class).position;
      Vector2 playerPosition = this.getComponent(TransformComponent.class).position;
      float distance = new Vector2(itemPosition).sub(playerPosition).len();
      if ( distance < pickupRange ) {
        Item item = WorldManager.getInstance().getCurrentLayer().pickUpItemEntity(itemEntity);
        this.getComponent(InventoryComponent.class).addItem(this, item, eventBus);
        return;
      }
    }
  }

  public void positionPlayerInDescent(WalkableLayer layer) {
    Vector2 playerPosition = this.getComponent(PhysicsBodyComponent.class).body.getPosition();
    if (playerPosition != null) {
      Vector2 availablePosition = layer.getPositionWithSpace(50);
      this.getComponent(PhysicsBodyComponent.class).body.setTransform(availablePosition, 0);
    }


  }

  /**
   * Accelerate the player.
   *
   * @param movementInput The normalized input vector to accelerate according to.
   */
  public void accelerate(Vector2 movementInput) {
    Body body = getComponent(PhysicsBodyComponent.class).body;

    Vector2 velocity = body.getLinearVelocity();

    float maxVelocity = baseMaxVelocity * (sprint ? sprintMaxVelocityFactor : 1);
    if (velocity.len() > maxVelocity) {
      velocity.nor().scl(maxVelocity);
      body.setLinearVelocity(velocity);
    }

    float acceleration = baseAcceleration * (sprint ? sprintAccelerationFactor : 1);
    var force = new Vector2(movementInput).nor().scl(acceleration);

    body.applyForceToCenter(force, true);
  }

  // TODO: Remove this just placeholder for MVP!
  /** Shoot bullet. */
  public void shoot(Vector2 pointerPosition) {
    Vector2 position = getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(pointerPosition).sub(position).nor();

    Entity bullet = EntityManager.getInstance().createEntity();
    bullet.addComponent(
        new TransformComponent(
            new Vector2(position).add(direction.scl(2f)),
            new Vector2(1f, 1f),
            direction.angleDeg()));
    bullet.addComponent(
        new PhysicsBodyComponent(
            BodyBlueprint.builderFromCircle(0.3f)
                .bullet()
                .initialVelocity(new Vector2(direction).scl(100f))
                .categoryBits((short) 0b000000000000010)
                .maskBits((short) 0b111111111111101)
                .build()));
    bullet.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 2f, 0, 0)));
    bullet.addComponent(new VisualComponent(VisualType.BULLET));

    bullets.add(bullet);
  }
}
