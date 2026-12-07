/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/**
 * Behaviour component for 'aggroing' / targeting purposes. Can be used by other systems to have a
 * target to focus.
 */
public class TargetBehaviourComponent implements Component {
  public Entity aggroTarget;

  /**
   * Creates a TargetBehaviourComponent.
   *
   * @param huntTarget the target to focus
   */
  public TargetBehaviourComponent(Entity aggroTarget) {
    this.aggroTarget = aggroTarget;
  }
}
