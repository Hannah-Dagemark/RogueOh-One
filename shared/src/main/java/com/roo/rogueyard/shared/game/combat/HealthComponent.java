/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import java.util.Optional;

public class HealthComponent implements Component {
  public float health;
  public float maxHealth;
  public float invincibilityTimer;
  public float invincibilityDuration;
  public float accumulatedHealing;
  public DamageTypes accumulatedDamage;
  public Optional<Entity> mostRecentAttacker;

  public HealthComponent(float maxHealth) {
    this.health = maxHealth;
    this.maxHealth = maxHealth;
    this.invincibilityTimer = 0;
    this.accumulatedHealing = 0;
    this.accumulatedDamage = DamageTypes.zero();
    this.mostRecentAttacker = Optional.empty();
  }
}
