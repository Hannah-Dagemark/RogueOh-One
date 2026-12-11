/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.shared.game.combat.HealthComponent;

/** Handles player movement. */
class PlayerMovement {
  /** The base movement speed. */
  private static final float baseSpeed = 10f;

  /** The dash movement speed. */
  private static final float dashSpeed = baseSpeed * 20f;

  /** The force applied when starting a dash. */
  private static final float dashForce = 5000f;

  /** The easing between easings. */
  private static final float easingEasing = 25f;

  /** The base velocity easing. */
  private static final float baseEasing = 16f;

  /** The dash velocity easing. */
  private static final float dashEasing = 25f;

  /** The easing for the target speed. */
  private static final float speedEasing = 25f;

  /** The cooldown length of the dash in seconds. */
  private static final float dashCooldownLength = 1.5f;

  /** The duration of the dash in seconds. */
  private static final float dashDuration = 0.04f;

  /** The duration of the dash invincibility in seconds. */
  private static final float dashInvincibilityDuration = dashDuration;

  /** The t value between the dash direction and the current movement input when dashing. */
  private static final float dashMovementControlT = 0.5f;

  private final Body body;
  private final HealthComponent health;

  private float currentEasing = baseEasing;
  private float currentSpeed = baseSpeed;
  private float dashStartTime = -dashCooldownLength;
  private Vector2 dashMovementInput;
  private boolean dashing;

  /**
   * Creates a new player movement.
   *
   * @param body The player physics body.
   * @param health The player health component.
   */
  public PlayerMovement(Body body, HealthComponent health) {
    this.body = body;
    this.health = health;
  }

  /**
   * Makes the player dash if cooldown elapsed.
   *
   * @param movementInput The normalized input vector to dash according to.
   */
  public void dash(Vector2 movementInput) {
    float elapsedTime = ECSManager.getInstance().getElapsedTime();
    if (elapsedTime - dashStartTime < dashCooldownLength) {
      return;
    }
    dashStartTime = elapsedTime;
    dashMovementInput = new Vector2(movementInput).nor();
    dashing = true;

    body.applyForceToCenter(new Vector2(dashMovementInput).scl(dashForce), true);

    // TODO: Disable collisions between player and enemy

    health.invincibilityTimer = Math.max(health.invincibilityTimer, dashInvincibilityDuration);
  }

  /**
   * Update the player movement.
   *
   * @param movementInput The normalized input vector to accelerate according to.
   * @param deltaTime The time since last update.
   */
  public void update(Vector2 movementInput, float deltaTime) {
    float elapsedTime = ECSManager.getInstance().getElapsedTime();
    if (dashing && elapsedTime - dashStartTime >= dashDuration) {
      dashEnd();
    }

    Vector2 currentMovementInput =
        dashing
            ? MathUtilities.lerp(dashMovementInput, movementInput, dashMovementControlT)
            : movementInput;

    float targetEasing = dashing ? dashEasing : baseEasing;
    currentEasing =
        MathUtilities.lerpDTAdjusted(currentEasing, targetEasing, easingEasing, deltaTime);

    float targetSpeed = dashing ? dashSpeed : baseSpeed;
    currentSpeed = MathUtilities.lerpDTAdjusted(currentSpeed, targetSpeed, speedEasing, deltaTime);

    Vector2 targetVelocity = new Vector2(currentMovementInput).scl(currentSpeed);

    Vector2 velocity = body.getLinearVelocity();
    velocity = MathUtilities.lerpDTAdjusted(velocity, targetVelocity, currentEasing, deltaTime);
    body.setLinearVelocity(velocity);
  }

  private void dashEnd() {
    dashing = false;

    // TODO: Enable collisions between player and enemy
  }
}
