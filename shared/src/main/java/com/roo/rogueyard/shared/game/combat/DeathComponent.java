/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

/**
 * Component which holds functionality related to entities 'dying' ( in this case going to or below
 * 0 hp, not to be confused with entities being 'Destroyed' by the Entity Manager ).
 */
public class DeathComponent implements Component {
  private final Runnable onDeath;

  public DeathComponent(Runnable onDeathTriggeredEvent) {
    this.onDeath = onDeathTriggeredEvent;
  }

  public void triggerDeathEffect() {
    this.onDeath.run();
  }
}
