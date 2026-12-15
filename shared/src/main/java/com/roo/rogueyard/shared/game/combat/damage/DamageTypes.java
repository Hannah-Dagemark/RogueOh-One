/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.damage;

/** Holds one value for every damage type. */
public class DamageTypes {
  public final float basic;
  public final float melee;
  public final float ranged;
  public final float bleed;
  public final float poison;

  public DamageTypes(float basic, float melee, float ranged, float bleed, float poison) {
    this.basic = basic;
    this.melee = melee;
    this.ranged = ranged;
    this.bleed = bleed;
    this.poison = poison;
  }

  /**
   * A DamageTypes with all types set to the given value.
   *
   * @param value The value.
   */
  public static DamageTypes all(float value) {
    return new DamageTypes(value, value, value, value, value);
  }

  /** A DamageTypes with all types set to 1. */
  public static DamageTypes zero() {
    return all(0);
  }

  /** A DamageTypes with all types set to 1. */
  public static DamageTypes one() {
    return all(1);
  }

  /**
   * A DamageTypes with only basic set to the given value.
   *
   * @param basic The basic value.
   * @return The created DamageTypes.
   */
  public static DamageTypes basic(float basic) {
    return new DamageTypes(basic, 0, 0, 0, 0);
  }

  /**
   * A DamageTypes with only melee set to the given value.
   *
   * @param melee The melee value.
   * @return The created DamageTypes.
   */
  public static DamageTypes melee(float melee) {
    return new DamageTypes(0, 0, melee, 0, 0);
  }

  /**
   * A DamageTypes with only ranged set to the given value.
   *
   * @param ranged The ranged value.
   * @return The created DamageTypes.
   */
  public static DamageTypes ranged(float ranged) {
    return new DamageTypes(0, 0, ranged, 0, 0);
  }

  /**
   * A DamageTypes with only bleed set to the given value.
   *
   * @param bleed The bleed value.
   * @return The created DamageTypes.
   */
  public static DamageTypes bleed(float bleed) {
    return new DamageTypes(0, 0, bleed, 0, 0);
  }

  /**
   * A DamageTypes with only poison set to the given value.
   *
   * @param poison The poison value.
   * @return The created DamageTypes.
   */
  public static DamageTypes poison(float poison) {
    return new DamageTypes(0, 0, poison, 0, 0);
  }

  /**
   * Adds all damage types with the given damageTypes.
   *
   * @param damageTypes The damage types to add.
   * @return The new DamageTypes.
   */
  public DamageTypes add(DamageTypes damageTypes) {
    return new DamageTypes(
        basic + damageTypes.basic,
        melee + damageTypes.melee,
        ranged + damageTypes.ranged,
        bleed + damageTypes.bleed,
        poison + damageTypes.poison);
  }

  /**
   * Multiplies all damage types with the given damageTypes.
   *
   * @param factors The damage types to multiply with.
   * @return The new DamageTypes.
   */
  public DamageTypes mul(DamageTypes factors) {
    return new DamageTypes(
        basic * factors.basic,
        melee * factors.melee,
        ranged * factors.ranged,
        bleed * factors.bleed,
        poison * factors.poison);
  }

  /**
   * Multiplies all damage types by the given scalar.
   *
   * @param scale The scale to multiply with.
   * @return The new DamageTypes.
   */
  public DamageTypes scl(float scale) {
    return this.mul(all(scale));
  }

  /**
   * The total amount of damage in this DamageTypes.
   *
   * @return The total amount of damage.
   */
  public float total() {
    return basic + melee + ranged + bleed + poison;
  }
}
