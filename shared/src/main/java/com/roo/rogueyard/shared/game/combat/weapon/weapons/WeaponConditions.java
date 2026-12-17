/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.combat.weapon.WeaponContext;
import com.roo.rogueyard.shared.game.statemachine.Condition;

/** Default conditions used for defining weapon state machines. */
final class WeaponConditions {
  /**
   * If the time in state is at least seconds.
   *
   * @param seconds The time in seconds.
   * @return The condition.
   */
  public static Condition<WeaponContext> timeInState(float seconds) {
    return c -> c.timeInState() >= seconds;
  }

  /**
   * If the time in state is greater than the cooldown.
   *
   * @return The condition.
   */
  public static Condition<WeaponContext> cooldown() {
    return c -> c.timeInState() >= c.cooldown;
  }

  /**
   * If the weapon has been used.
   *
   * @return The condition.
   */
  public static Condition<WeaponContext> used() {
    return c -> c.useInput != null;
  }
}
