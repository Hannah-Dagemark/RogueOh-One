/* (C)2026 */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.game.combat.damage.AccumulatedDamage;

public class HealthComponent implements Component {
  public float health;
  public float maxHealth;
  public float invincibilityTimer;
  public float accumulatedHealing;
  public AccumulatedDamage accumulatedDamage;

  public HealthComponent(float maxHealth) {
    this.health = maxHealth;
    this.maxHealth = maxHealth;
    this.invincibilityTimer = 0;
    this.accumulatedHealing = 0;
    this.accumulatedDamage = new AccumulatedDamage();
  }
}
