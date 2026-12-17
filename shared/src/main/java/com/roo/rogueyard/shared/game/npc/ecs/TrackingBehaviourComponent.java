/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;

/**
 * Component which makes the entity 'scan' for entities which have positions within the set
 * trackingDistance. It then uses allegiance, if the other entity has it, to determine if it should
 * hunt that entity.
 */
public class TrackingBehaviourComponent implements Component {
  /** The maximum vision distance of the player. */
  public float trackingDistance;

  /**
   * Creates a {@link TrackingBehaviourComponent}
   *
   * @param trackingDistance The maximum vision distance of the player.
   */
  public TrackingBehaviourComponent(float trackingDistance) {
    this.trackingDistance = trackingDistance;
  }
}
