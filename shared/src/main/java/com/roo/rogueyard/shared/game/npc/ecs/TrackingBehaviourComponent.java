/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.game.combat.AllegianceType;

/**
 * Component which makes the entity 'scan' for entities which have positions within the set
 * trackingDistance. It then uses allegiance, if the other entity has it, to determine if it should
 * hunt that entity.
 */
public class TrackingBehaviourComponent implements Component {
  public float trackingDistance;

  public TrackingBehaviourComponent(float trackingDistance) {
    this.trackingDistance = trackingDistance;
  }
}
