package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

/**
 * System which sets target entity velocity to be a vector of size ( magnitude ) equal to the hunt speed in
 * a direction from the entity to its target
 */
public class HuntBehaviourSystem extends ECSSystemSingle<HuntBehaviourComponent> {
    public HuntBehaviourSystem() {
        super(HuntBehaviourComponent.class);
    }

    @Override
    protected void updateSingle(Entity entity, HuntBehaviourComponent huntBehaviour) {
        var transform = entity.getComponent(TransformComponent.class);
        var body = entity.getComponent(PhysicsBodyComponent.class).body;
        var targetTransform = huntBehaviour.huntTarget.getComponent(TransformComponent.class);

        Vector2 velocity = body.getLinearVelocity();
        if (velocity.len() > huntBehaviour.maxVelocity) {
            velocity
                    .nor()
                    .scl(huntBehaviour.maxVelocity);
            body.setLinearVelocity(velocity);
        }

        Vector2 force = new Vector2(targetTransform.position)
                .sub(transform.position)
                .nor()
                .scl(huntBehaviour.acceleration);
        body.applyForceToCenter(force, true);
    }
}
