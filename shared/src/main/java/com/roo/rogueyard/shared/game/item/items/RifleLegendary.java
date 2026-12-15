/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Legnedary rifle item which shoots many low-damage ranged projectiles at a high rate of fire */
public class RifleLegendary extends WeaponEntityItem {
  public RifleLegendary() {
    super(WeaponFactory::createRifleLegendary);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.RIFLE;
  }

  @Override
  public String getItemName() {
    return "Ultra-Rapid-Fire Shooty";
  }

  @Override
  public String getItemDescription() {
    return "There are those who think they can outsmart you. Maybe, maybe. But you've yet to meet"
        + " someone who can outsmart Boolet";
  }
}
