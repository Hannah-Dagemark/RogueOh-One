/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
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

/**
 * Core Player variant of the Entity class. This class holds the functionality unique to player
 * characters, currently being controlled by users. It is a subclass of the Entity class, making it
 * able to interface with the ECS system. This class should however only hold non-ECS functionality,
 * as ECS functions should be left to systems and components, which are attached in runtime using a
 * factory / wrapper.
 */
public class PlayerEntity extends Entity {
  private static final float baseAcceleration = 1000f;
  private static final float dashAcceleration = baseAcceleration * 2f;
  private static final float dashInstantAcceleration = 20000f;

  private static final float baseMaxVelocity = 10f;
  private static final float dashMaxVelocity = baseMaxVelocity * 3f;

  private static final float dashCooldownLength = 1.5f;
  private static final float dashDuration = 0.3f;

  // NOTE: Placeholder
  private final List<Entity> bullets = new ArrayList<>();

  private float dashStartTime = -dashCooldownLength;
  private Vector2 dashMovementInput;

  public PlayerEntity(int id) {
    super(id);
  }

  /**
   * Makes the player dash if cooldown elapsed.
   *
   * @param movementInput The normalized input vector to accelerate according to.
   */
  public void dash(Vector2 movementInput) {
    float elapsedTime = ECSManager.getInstance().getElapsedTime();
    if (elapsedTime - dashStartTime < dashCooldownLength) {
      return;
    }

    dashStartTime = elapsedTime;
    dashMovementInput = new Vector2(movementInput);

    Body body = getComponent(PhysicsBodyComponent.class).body;

    var force = new Vector2(movementInput).nor().scl(dashInstantAcceleration);
    body.applyForceToCenter(force, true);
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

    float elapsedTime = ECSManager.getInstance().getElapsedTime();
    boolean dashing = elapsedTime - dashStartTime < dashDuration;
    float dashT = 1 - Math.clamp((elapsedTime - dashStartTime) / dashDuration, 0, 1);

    float maxVelocity = MathUtilities.lerp(baseMaxVelocity, dashMaxVelocity, dashT);
    if (velocity.len() > maxVelocity) {
      velocity.nor().scl(maxVelocity);
      body.setLinearVelocity(velocity);
    }

    Vector2 input = dashing ? dashMovementInput : movementInput;
    float acceleration = MathUtilities.lerp(baseAcceleration, dashAcceleration, dashT);
    var force = new Vector2(input).nor().scl(acceleration);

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
