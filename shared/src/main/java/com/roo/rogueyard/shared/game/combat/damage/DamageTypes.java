/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.damage;

/** Holds one value for every damage type. */
public class DamageTypes {
  public float basic;
  public float melee;
  public float ranged;
  public float bleed;
  public float poison;

  public DamageTypes(float basic, float melee, float ranged, float bleed, float poison) {
    this.basic = basic;
    this.melee = melee;
    this.ranged = ranged;
    this.bleed = bleed;
    this.poison = poison;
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
   * A DamageTypes with all types set to the given value.
   *
   * @param value The value.
   */
  public static DamageTypes all(float value) {
    return new DamageTypes(value, value, value, value, value);
  }

  /**
   * Multiplies all damage types with the given damageTypes.
   *
   * @param factors The damage types to multiply with.
   */
  public void mul(DamageTypes factors) {
    basic *= factors.basic;
    melee *= factors.melee;
    ranged *= factors.ranged;
    bleed *= factors.bleed;
    poison *= factors.poison;
  }

  /**
   * Multiplies all damage types by the given scalar.
   *
   * @param scale The scale to multiply with.
   */
  public void scl(float scale) {
    this.mul(all(scale));
  }
}
