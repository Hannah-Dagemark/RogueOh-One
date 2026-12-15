/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.InventoryType;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Ultra rifle item which shoots many low-damage ranged projectiles at a high rate of fire. */
public class UltraRifle extends WeaponEntityItem {
  public UltraRifle() {
    super(WeaponFactory::createUltraRifle);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.ULTRA_RIFLE;
  }

  @Override
  public String getItemName() {
    return "Ultra-Rapid-Fire Shooty";
  }

  @Override
  public String getItemDescription() {
    return "Look at you. Even you could not escape the wrath of Boolet.";
  }

  @Override
  public InventoryType getInventoryType() {
    return InventoryType.HELD;
  }
}
