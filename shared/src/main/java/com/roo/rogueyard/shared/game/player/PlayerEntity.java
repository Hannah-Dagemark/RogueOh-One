package com.roo.rogueyard.shared.game.player;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.DirectionType;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.physics.VelocityComponent;
import com.roo.rogueyard.shared.game.physics.VelocityFactorComponent;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
import com.roo.rogueyard.shared.game.world.WorldManager;

/**
 * Core Player variant of the Entity class. This class holds the functionality unique to player characters, currently being controlled by users.
 * It is a subclass of the Entity class, making it able to interface with the ECS system. This class should however only hold non-ECS functionality,
 * as ECS functions should be left to systems and components, which are attached in runtime using a factory / wrapper.
 */
public class PlayerEntity extends Entity {
    private final Vector2 leftVector = new Vector2(-1f, 0);
    private final Vector2 rightVector = new Vector2(1f, 0);
    private final Vector2 upVector = new Vector2(0, 1f);
    private final Vector2 downVector = new Vector2(0, -1f);
    public float movementSpeedMultiplier;

    public PlayerEntity(int id) {
        super(id);
    }

    /**
     * Makes the player enter 'sprint', which increases additiveVelocityFactor by adding sprint factor source
     */
    public void sprint() {
        this.getComponent(VelocityFactorComponent.class).additiveFactorSources.put("sprint", 3f);
    }

    /**
     * Makes the player leave 'sprint', which removes the sprint additiveFactorSource.
     */
    public void stopSprint() {
        this.getComponent(VelocityFactorComponent.class).additiveFactorSources.remove("sprint");
    }

    public boolean descendPlayer () {
       DescendPointEntity[] descendPoints = WorldManager.getInstance().getCurrentLayerDescendPoints();
       for (DescendPointEntity descendPoint : descendPoints) {
           Vector2 playerPosition = this.getComponent(TransformComponent.class).position;
           Vector2 descendPointPosition = descendPoint.getComponent(TransformComponent.class).position;
           float distance = new Vector2(descendPointPosition).sub(playerPosition).len();
           if ( distance < 100 ) {
               descendPoint.map.descendLayer();
               return true;
           }
       }
       return false;
    }

    /**
     * Make the player begin moving in a specific direction
     * @param direction Direction in which to move the player
     * @return Boolean; true if the move was successful, false if the player was unable to begin moving
     */
    public boolean movePlayer (DirectionType direction) {
        VelocityComponent velocityComponent = this.getComponent(VelocityComponent.class);
        TransformComponent transformComponent = this.getComponent(TransformComponent.class);
        return switch (direction) {
            case DirectionType.LEFT -> {
                if (canMovePlayerBy(leftVector)) {
                    velocityComponent.velocity.add(leftVector);
                    yield true;
                }
                yield false;
            }
            case DirectionType.RIGHT -> {
                if (canMovePlayerBy(rightVector)) {
                    velocityComponent.velocity.add(rightVector);
                    yield true;
                }
                yield false;
            }
            case DirectionType.UP -> {
                if (canMovePlayerBy(upVector)) {
                    velocityComponent.velocity.add(upVector);
                    yield true;
                }
                yield false;
            }
            case DirectionType.DOWN -> {
                if (canMovePlayerBy(downVector)) {
                    velocityComponent.velocity.add(downVector);
                    yield true;
                }
                yield false;
            }
        };
    }

    /**
     * Stop the players current movement in a direction.
     * @param direction Direction to stop moving in
     * @return Boolean; true if the player stopped moving in a direction, false if it was unable to stop - most likely because it was not moving in that direction
     */
    public boolean stopMovingPlayer (DirectionType direction) {
        VelocityComponent velocityComponent = this.getComponent(VelocityComponent.class);
        return switch (direction) {
            case DirectionType.LEFT -> {
                if (velocityComponent.velocity.x < 0){
                    velocityComponent.velocity.x = 0;
                    yield true;
                }
                yield false;
            }
            case DirectionType.RIGHT -> {
                if (velocityComponent.velocity.x > 0){
                    velocityComponent.velocity.x = 0;
                    yield true;
                }
                yield false;
            }
            case DirectionType.UP -> {
                if (velocityComponent.velocity.y > 0){
                    velocityComponent.velocity.y = 0;
                    yield true;
                }
                yield false;
            }
            case DirectionType.DOWN -> {
                if (velocityComponent.velocity.y < 0){
                    velocityComponent.velocity.y = 0;
                    yield true;
                }
                yield false;
            }
        };
    }

    /* Private func to check if a move is eligible */
    private boolean canMovePlayerBy(Vector2 movement){
        float maxX = 4000;
        float maxY = 4000;
        /* Currently max position values are arbitrary, TODO: make player-map hitbox detection and use that instead */

        Vector2 newPosition = new Vector2(this.getComponent(TransformComponent.class).position).add(movement);
        return (newPosition.x >= 0 && newPosition.x <= maxX) && (newPosition.y >= 0 && newPosition.y <= maxY); /* Position after movement is not outside of screen check*/
    }
}
