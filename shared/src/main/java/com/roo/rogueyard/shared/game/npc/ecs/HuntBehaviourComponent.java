/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/**
 * Behaviuor component for entities which are 'hunting' other entities. In this case, 'hunting'
 * means chasing towards a target entity at a set hunt speed. If an entity has a hunt component, it
 * will continously move towards the hunt target at a hunt speed.
 */
public class HuntBehaviourComponent implements Component {
  public Entity huntTarget;
  public float acceleration;
  public float maxVelocity;

  /**
   * Creates a HuntBehaviourComponent.
   *
   * @param huntTarget The target to move towards.
   * @param acceleration The rate of which the entity will accelerate toward its target.
   * @param maxVelocity The max velocity the entity will chase at.
   */
  public HuntBehaviourComponent(Entity huntTarget, float acceleration, float maxVelocity) {
    this.huntTarget = huntTarget;
    this.acceleration = acceleration;
    this.maxVelocity = maxVelocity;
  }
}
