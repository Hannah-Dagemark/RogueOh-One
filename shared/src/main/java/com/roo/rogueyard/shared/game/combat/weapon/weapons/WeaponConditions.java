/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.combat.weapon.WeaponContext;
import com.roo.rogueyard.shared.game.statemachine.Condition;

final class WeaponConditions {
  public static Condition<WeaponContext> timeInState(float seconds) {
    return c -> c.timeInState() >= seconds;
  }

  public static Condition<WeaponContext> cooldown() {
    return c -> c.timeInState() >= c.cooldown;
  }

  public static Condition<WeaponContext> used() {
    return c -> c.useInput != null;
  }
}
