/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.game.combat.weapon.UseInput;

/**
 * Indicates that an item can be 'used' with the primary use key. Gets context entity and position
 * used at.
 */
public interface Usable {
  public boolean use(UseInput useInput);
}
