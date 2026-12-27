/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.world.WorldManager;

public class WanderBehaviourSystem extends ECSSystemSingle<WanderBehaviourComponent> {
  private static final float acceleration = 30000;
  private static final float maxVelocity = 0.01f;

  public WanderBehaviourSystem() {
    super(WanderBehaviourComponent.class);
  }

  @Override
  protected void updateSingle(Entity entity, WanderBehaviourComponent component) {
    if (component.wanderTargetPosition != null) {
      var transform = entity.getComponent(TransformComponent.class);
      var body = entity.getComponent(PhysicsBodyComponent.class).body;

      Vector2 force =
          new Vector2(component.wanderTargetPosition)
              .sub(transform.position)
              .nor()
              .scl(acceleration);
      body.applyForceToCenter(force, true);

      Vector2 velocity = body.getLinearVelocity();
      if (velocity.len() > maxVelocity) {
        velocity.nor().scl(maxVelocity);
        body.setLinearVelocity(velocity);
      }
      if (transform.position.epsilonEquals(component.wanderTargetPosition, 1f)) {
        component.wanderTargetPosition = null;
      }
    } else if (component.wandering) {
      component.subtractWanderDelta(ECSManager.getInstance().getDeltaTime());
      if (component.getRemainingDelta() == 0) {
        Vector2 entityPosition = entity.getComponent(TransformComponent.class).position;
        var positionAttempt =
            WorldManager.getInstance()
                .getCurrentLayer()
                .getPositionWithSpaceNearOrigin(
                    5, component.wanderMovementDistanceMaximum, entityPosition, true);
        positionAttempt.ifPresent(position -> component.wanderTargetPosition = position);
        component.resetWanderDelta();
      }
    }
  }
}
