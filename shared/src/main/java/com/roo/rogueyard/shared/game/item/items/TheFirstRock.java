/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Very powerful rock weapon. */
public class TheFirstRock extends WeaponEntityItem {
  public TheFirstRock() {
    super(WeaponFactory::createTheFirstRock);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.THE_FIRST_ROCK;
  }

  @Override
  public String getItemName() {
    return "The First Rock";
  }

  @Override
  public String getItemDescription() {
    return "It speaks for itself.";
  }
}
