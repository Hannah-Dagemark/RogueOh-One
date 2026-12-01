package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
<<<<<<< HEAD
import com.roo.rogueyard.shared.game.HealthComponent;
=======
import com.roo.rogueyard.shared.game.physics.TransformComponent;
>>>>>>> main
import com.roo.rogueyard.shared.game.physics.VelocityComponent;
import com.roo.rogueyard.shared.game.physics.VelocityFactorComponent;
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
    private static final String sprintLabel = "sprint";

    public PlayerEntity(int id) {
        super(id);
    }

    /**
     * Makes the player enter 'sprint', which increases additiveVelocityFactor by
     * adding sprint factor source
     */
    public void sprint() {
        this.getComponent(VelocityFactorComponent.class).additiveFactorSources.put(sprintLabel, 3f);
    }

    /**
     * Makes the player leave 'sprint', which removes the sprint
     * additiveFactorSource.
     */
    public void stopSprint() {
        this.getComponent(VelocityFactorComponent.class).additiveFactorSources.remove(sprintLabel);
    }

<<<<<<< HEAD
    public void hurtPlayer() {
        this.getComponent(HealthComponent.class).accumulatedDamage.basic = 8;
=======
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
>>>>>>> main
    }

    /**
     * Set the direction the player will move.
     *
     * @param direction The direction vector to move in.
     */
    public void setMovementDirection(Vector2 direction) {
        VelocityComponent velocityComponent = this.getComponent(VelocityComponent.class);

        velocityComponent.velocity = new Vector2(direction);
    }
}
