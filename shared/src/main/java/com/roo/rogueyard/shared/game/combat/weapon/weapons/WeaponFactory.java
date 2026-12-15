/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.engine.ecs.Entity;

/** Used for creating weapons. */
public class WeaponFactory {
  protected static final SimpleRangedWeaponFactory rockFactory = new RockFactory();
  protected static final SimpleRangedWeaponFactory theFirstRockFactory = new TheFirstRockFactory();
  protected static final SimpleRangedWeaponFactory scrappyRevolverFactory =
      new RevolverFactory(25f);
  protected static final SimpleRangedWeaponFactory sacredRevolverFactory =
      new RevolverFactory(1000f);
  protected static final SimpleRangedWeaponFactory rifleFactory = new RifleFactory(1, 10f);
  protected static final SimpleRangedWeaponFactory ultraRifleFactory = new RifleFactory(5, 10f);
  protected static final SimpleRangedWeaponFactory doubleBarrelShotgunFactory =
      new DoubleBarrelShotgunFactory(12, 15f, 0.05f);
  protected static final SimpleRangedWeaponFactory sawedOffDoubleBarrelShotgunFactory =
      new DoubleBarrelShotgunFactory(48, 10f, 0.15f);

  private WeaponFactory() {}

  public static Entity createRock() {
    return rockFactory.create();
  }

  public static Entity createTheFirstRock() {
    return theFirstRockFactory.create();
  }

  public static Entity createScrappyRevolver() {
    return scrappyRevolverFactory.create();
  }

  public static Entity createSacredRevolver() {
    return sacredRevolverFactory.create();
  }

  public static Entity createRifle() {
    return rifleFactory.create();
  }

  public static Entity createUltraRifle() {
    return ultraRifleFactory.create();
  }

  public static Entity createDoubleBarrelShotgun() {
    return doubleBarrelShotgunFactory.create();
  }

  public static Entity createSawedOffDoubleBarrelShotgun() {
    return sawedOffDoubleBarrelShotgunFactory.create();
  }
}
