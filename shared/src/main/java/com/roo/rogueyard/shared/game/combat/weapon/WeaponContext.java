/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon;

import com.roo.rogueyard.shared.game.statemachine.GraphBundleRef;
import com.roo.rogueyard.shared.game.statemachine.StateMachineContext;

/** State machine context for weapons. */
public class WeaponContext extends StateMachineContext<WeaponContext> {
  /** The cooldown for the weapon action in seconds. */
  public float cooldown;

  /** If true the weapon continuously does its action while the input is held. */
  public boolean autoRepeat;

  /** If not null the weapon is used the next update. */
  public UseInput useInput;

  /**
   * Creates a new {@link WeaponContext}.
   *
   * @param graphBundleRef The graph bundle to assign the weapon to.
   * @param cooldown The cooldown of the weapon.
   * @param autoRepeat If true the weapon continuously does its action while the input is held.
   */
  public WeaponContext(
      GraphBundleRef<WeaponContext> graphBundleRef, float cooldown, boolean autoRepeat) {
    super(graphBundleRef);

    this.cooldown = cooldown;
    this.autoRepeat = autoRepeat;
  }
}
