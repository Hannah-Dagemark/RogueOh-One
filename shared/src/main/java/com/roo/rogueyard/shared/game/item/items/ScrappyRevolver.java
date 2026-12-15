/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

public class ScrappyRevolver extends WeaponEntityItem {
  public ScrappyRevolver() {
    super(WeaponFactory::createScrappyRevolver);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.SCRAPPY_REVOLVER;
  }

  @Override
  public String getItemName() {
    return "Scrappy Revolver";
  }

  @Override
  public String getItemDescription() {
    return "I guess this is useful.";
  }
}
