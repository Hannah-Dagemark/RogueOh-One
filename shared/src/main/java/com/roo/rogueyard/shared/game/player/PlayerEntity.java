package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.world.WalkableLayer;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
import com.roo.rogueyard.shared.game.world.WorldManager;

/**
 * Core Player variant of the Entity class. This class holds the functionality
 * unique to player characters, currently being controlled by users.
 * It is a subclass of the Entity class, making it able to interface with the
 * ECS system. This class should however only hold non-ECS functionality,
 * as ECS functions should be left to systems and components, which are
 * attached in runtime using a factory / wrapper.
 */
public class PlayerEntity extends Entity {
    private static final float baseAcceleration = 1000000;
    private static final float sprintAccelerationFactor = 5;
    private static final float baseMaxVelocity = 0.5f;
    private static final float sprintMaxVelocityFactor = 3;

    private boolean sprint;

    public PlayerEntity(int id) {
        super(id);
    }

    /**
     * Makes the player sprint, increasing movement speed.
     */
    public void sprint() {
        sprint = true;
    }

    /**
     * Makes the player stop sprinting, setting movement speed to the default.
     */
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
            if (distance < 100) {
                descendPoint.map.descendLayer();
                return true;
            }
        }
        return false;
    }

    public void positionPlayerInDescent(WalkableLayer layer) {
      Vector2 playerPosition = this.getComponent(TransformComponent.class).position;
      Vector2 centeredPlayerPosition = new Vector2(playerPosition).add(500, 500);
      int i = -250;
      int j = -250;
      while(layer.isOutOfBounds(centeredPlayerPosition, 100)) {
        playerPosition =
          new Vector2(i,j);
        centeredPlayerPosition = new Vector2(playerPosition).add(500, 500);
        if (i < 250) {
          i ++;
        } else {
          i = -250;
          j ++;
        }
      }
      this.getComponent(PhysicsBodyComponent.class).body.setTransform(i,j,0);
      System.out.println("Fixed player positioning, moved to " + new Vector2(i,j));
      System.out.println("Got component: " + this.getComponent(PhysicsBodyComponent.class).body.getPosition());
    }

    /**
     * Accelerate the player.
     *
     * @param movementInput The normalized input vector to accelerate according to.
     */
    public void accelerate(Vector2 movementInput) {
        Body body = getComponent(PhysicsBodyComponent.class).body;

        Vector2 velocity = body.getLinearVelocity();

        float maxVelocity = baseMaxVelocity *
                (sprint ? sprintMaxVelocityFactor : 1);
        if (velocity.len() > maxVelocity) {
            velocity
                    .nor()
                    .scl(maxVelocity);
            body.setLinearVelocity(velocity);
        }

        float acceleration = baseAcceleration *
            (sprint ? sprintAccelerationFactor : 1);
        var force = new Vector2(movementInput)
                .nor()
                .scl(acceleration);

        body.applyForceToCenter(force, true);
    }
}
