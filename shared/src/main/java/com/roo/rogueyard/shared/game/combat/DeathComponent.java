package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

public class DeathComponent implements Component {
  private final Runnable onDeath;
  public DeathComponent(Runnable onDeathTriggeredEvent) {
    this.onDeath = onDeathTriggeredEvent;
  }

  public void triggerDeathEffect() {
    this.onDeath.run();
  }
}
