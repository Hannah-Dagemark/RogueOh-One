/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import java.util.function.Consumer;

/**
 * Component which makes the entity 'scan' for entities which have positions within the set
 * trackingDistance. It then uses allegiance, if the other entity has it, to determine if it should
 * hunt that entity.
 */
public class TrackingBehaviourComponent implements Component {

  public record TrackerAndTracked(Entity tracker, Entity tracked) {}

  /** The maximum vision distance of the player. */
  public float trackingDistance;

  public Entity trackedEntity = null;

  public Consumer<TrackerAndTracked> onLockedTarget;
  public Consumer<TrackerAndTracked> onTrackingBrokenWithTarget;

  /**
   * Creates a {@link TrackingBehaviourComponent}
   *
   * @param trackingDistance The maximum vision distance of the player.
   */
  public TrackingBehaviourComponent(
      float trackingDistance,
      Consumer<TrackerAndTracked> onLockedTarget,
      Consumer<TrackerAndTracked> onTrackingBrokenWithTarget) {
    this.trackingDistance = trackingDistance;
    this.onLockedTarget = onLockedTarget;
    this.onTrackingBrokenWithTarget = onTrackingBrokenWithTarget;
  }
}
