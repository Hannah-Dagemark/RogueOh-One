/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.engine.ecs.Entity;

/** Used for creating weapons. */
public class WeaponFactory {
  protected static final SimpleRangedWeaponFactory rockFactory = new RockFactory();
  protected static final SimpleRangedWeaponFactory revolverFactory = new RevolverFactory(10f);
  protected static final SimpleRangedWeaponFactory revolverLegendaryFactory =
      new RevolverFactory(20f);
  protected static final SimpleRangedWeaponFactory rifleFactory = new RifleFactory(1, 10f);
  protected static final SimpleRangedWeaponFactory rifleLegendaryFactory = new RifleFactory(5, 10f);
  protected static final SimpleRangedWeaponFactory doubleBarrelShotgunFactory =
      new DoubleBarrelShotgunFactory(12, 15f, 0.05f);
  protected static final SimpleRangedWeaponFactory doubleBarrelShotgunLegendaryFactory =
      new DoubleBarrelShotgunFactory(48, 10f, 0.15f);

  private WeaponFactory() {}

  public static Entity createRock() {
    return rockFactory.create();
  }

  public static Entity createRockLegendary() {
    return rockFactory.create();
  }

  public static Entity createRevolver() {
    return revolverFactory.create();
  }

  public static Entity createRevolverLegendary() {
    return revolverFactory.create();
  }

  public static Entity createRifle() {
    return rifleFactory.create();
  }

  public static Entity createRifleLegendary() {
    return rifleLegendaryFactory.create();
  }

  public static Entity createDoubleBarrelShotgun() {
    return doubleBarrelShotgunFactory.create();
  }

  public static Entity createDoubleBarrelShotgunLegendary() {
    return doubleBarrelShotgunLegendaryFactory.create();
  }
}
