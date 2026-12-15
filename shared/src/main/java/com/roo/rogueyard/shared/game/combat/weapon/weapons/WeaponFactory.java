/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.engine.ecs.Entity;

public class WeaponFactory {
  private WeaponFactory() {}

  public static Entity createRock() {
    return RockFactory.create();
  }

  public static Entity createRifle() {
    return RifleFactory.create();
  }

  public static Entity createDoubleBarrelShotgun() {
    return DoubleBarrelShotgunFactory.create();
  }
}
