/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Generic rifle item which shoots many low-damage ranged projectiles at a high rate of fire */
public class RevolverLegendary extends WeaponEntityItem {
  public RevolverLegendary() {
    super(WeaponFactory::createRevolverLegendary);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.RIFLE;
  }

  @Override
  public String getItemName() {
    return "Sacred Revolver";
  }

  @Override
  public String getItemDescription() {
    return "This is power.";
  }
}
