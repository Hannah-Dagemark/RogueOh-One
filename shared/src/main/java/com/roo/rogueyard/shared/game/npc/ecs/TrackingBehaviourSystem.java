/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ComponentManager;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.world.WorldManager;
import java.util.Map;

/**
 * System which scans for nearby enemies to hunt, tracking them if they're within distance and
 * keeping a check on if they are within tracking distance.
 */
/*
 * TODO: Make the tracking behaviour system more dynamic, able to trigger
 * different responses beyond a simple hunt if a targetable entity is located
 */
public class TrackingBehaviourSystem extends ECSSystemSingle<TrackingBehaviourComponent> {
  public TrackingBehaviourSystem() {
    super(TrackingBehaviourComponent.class);
  }

  @Override
  protected void updateSingle(Entity entity, TrackingBehaviourComponent trackingBehaviour) {
    var transform = entity.getComponent(TransformComponent.class);
    Entity trackedEntity = trackingBehaviour.trackedEntity;

    if (trackedEntity != null) {
      var trackedTransform = trackedEntity.getComponent(TransformComponent.class);
      var delta = new Vector2(transform.position).sub(trackedTransform.position);

      if (delta.len() > trackingBehaviour.trackingDistance
          || !WorldManager.getInstance()
              .hasLineOfSightInCurrentLayer(transform.position, trackedTransform.position)) {
        trackingBehaviour.onTrackingBrokenWithTarget.accept(
            new TrackingBehaviourComponent.TrackerAndTracked(entity, trackedEntity));
        trackingBehaviour.trackedEntity = null;
      }
    } else {
      Map<Entity, AllegianceComponent> eligibleTargets =
          ComponentManager.getInstance().getComponentsMap(AllegianceComponent.class);

      for (var target : eligibleTargets.entrySet()) {
        Entity targetEntity = target.getKey();

        if (isEligibleTarget(entity, targetEntity, trackingBehaviour)) {
          trackingBehaviour.onLockedTarget.accept(
              new TrackingBehaviourComponent.TrackerAndTracked(entity, targetEntity));
          trackingBehaviour.trackedEntity = targetEntity;
        }
      }
    }
  }

  private boolean isEligibleTarget(
      Entity tracker, Entity target, TrackingBehaviourComponent trackingBehaviour) {
    TransformComponent transform = tracker.getComponent(TransformComponent.class);
    TransformComponent targetTransform = target.getComponent(TransformComponent.class);

    Vector2 delta = new Vector2(transform.position).sub(targetTransform.position);
    if (delta.len() <= trackingBehaviour.trackingDistance) {
      if (WorldManager.getInstance()
          .hasLineOfSightInCurrentLayer(transform.position, targetTransform.position)) {

        AllegianceType allegianceA = null;
        AllegianceType allegianceB = null;

        if (target.getComponent(AllegianceComponent.class) != null) {
          allegianceB = target.getComponent(AllegianceComponent.class).allegiance;
        }
        if (tracker.getComponent(AllegianceComponent.class) != null) {
          allegianceA = tracker.getComponent(AllegianceComponent.class).allegiance;
        }

        return allegianceA != allegianceB;
      }
    }
    return false;
  }
}
