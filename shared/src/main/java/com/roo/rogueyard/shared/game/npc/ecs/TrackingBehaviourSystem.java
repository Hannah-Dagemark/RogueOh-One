/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ComponentManager;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import com.roo.rogueyard.shared.game.world.WorldManager;
import java.util.Map;

/**
 * System which scans for nearby enemies to hunt, tracking them if they're within distance and
 * keeping a check on if they are within tracking distance.
 */
/*
 * TODO: Make the tracking behaviour system more dynamic, able to trigger
 * different responses beyond a simple hunt if a targetable enttiy is located
 */
public class TrackingBehaviourSystem extends ECSSystemSingle<TrackingBehaviourComponent> {
  private static final float acceleration = 30000;
  private static final float maxVelocity = 0.01f;

  public TrackingBehaviourSystem() {
    super(TrackingBehaviourComponent.class);
  }

  // TODO: Decrease the nesting in this function
  @Override
  protected void updateSingle(Entity entity, TrackingBehaviourComponent trackingBehaviour) {
    // TODO: Change this from looking at all 'positionable' to all
    // 'aligned for combat' / combat eligible. And stop the very expensive
    // creations of eligible targets EVERY ITERATION >:C
    var transform = entity.getComponent(TransformComponent.class);
    var huntBehaviour = entity.getComponent(HuntBehaviourComponent.class);

    if (huntBehaviour != null
        && huntBehaviour.huntTarget.getComponent(AllegianceComponent.class).allegiance
            == AllegianceType.CONSPICUOUS) {
      var huntedTransform = huntBehaviour.huntTarget.getComponent(TransformComponent.class);
      if (transform.position.epsilonEquals(huntedTransform.position, 1)) {
        entity.removeComponent(HuntBehaviourComponent.class);
        huntBehaviour = null;
      }
    }

    if (huntBehaviour != null
        && huntBehaviour.huntTarget.getComponent(AllegianceComponent.class).allegiance
            != AllegianceType.CONSPICUOUS) {
      var huntedTransform = huntBehaviour.huntTarget.getComponent(TransformComponent.class);
      var delta = new Vector2(transform.position).sub(huntedTransform.position);

      if (delta.len() > trackingBehaviour.trackingDistance
          || !WorldManager.getInstance()
              .hasLineOfSightInCurrentLayer(transform.position, huntedTransform.position)) {
        Entity lastKnownLocationEntity = EntityManager.getInstance().createEntity();
        lastKnownLocationEntity.addComponent(new TransformComponent(huntedTransform.position));
        lastKnownLocationEntity.addComponent(new AllegianceComponent(AllegianceType.CONSPICUOUS));

        entity.removeComponent(HuntBehaviourComponent.class);
        entity.addComponent(
            new HuntBehaviourComponent(lastKnownLocationEntity, acceleration, maxVelocity));
      }
    } else {
      Map<Entity, TransformComponent> eligibleTargets =
          ComponentManager.getInstance().getComponentsMap(TransformComponent.class);

      for (var target : eligibleTargets.entrySet()) {
        var targetEntity = target.getKey();
        var targetTransform = target.getValue();
        Vector2 delta = new Vector2(transform.position).sub(targetTransform.position);
        if (delta.len() <= trackingBehaviour.trackingDistance) {
          if (WorldManager.getInstance()
              .hasLineOfSightInCurrentLayer(transform.position, targetTransform.position)) {
            /*
             * First, check if the target has a TrackingBehaviourComponent. Then, if it
             * does, check allegiance. TODO: refactor allegiance from hunting component to
             * combat-ish component change here when that's done
             */
            if (targetEntity.getComponent(TrackingBehaviourComponent.class) != null) {
              var targetTrackingBehaviour =
                  targetEntity.getComponent(TrackingBehaviourComponent.class);

              AllegianceType allegianceA = null;
              AllegianceType allegianceB = null;

              if (targetEntity.getComponent(AllegianceComponent.class) != null) {
                allegianceB = targetEntity.getComponent(AllegianceComponent.class).allegiance;
              }
              if (entity.getComponent(AllegianceComponent.class) != null) {
                allegianceA = entity.getComponent(AllegianceComponent.class).allegiance;
              }

              if (allegianceA == allegianceB) {
                continue;
              }

            } else if (targetEntity.getClass() != PlayerEntity.class) {
              continue;
            }
            // TODO: Move the acceleration and such to somewhere else.
            // This should be defined per enemy.
            if (entity.getComponent(HuntBehaviourComponent.class) != null) {
              entity.removeComponent(HuntBehaviourComponent.class);
            }
            entity.addComponent(
                new HuntBehaviourComponent(targetEntity, acceleration, maxVelocity));
            break;
          }
        }
      }
    }
  }
}
