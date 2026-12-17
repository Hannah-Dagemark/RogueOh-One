/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

/**
 * The humble rock, a basic item which spawns on the layer floor. It can be picked up and chucked at
 * enemies for great damage, but is used up when thrown.
 */
public class Rock extends WeaponEntityItem {
  public Rock() {
    super(WeaponFactory::createRock);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.ROCK;
  }

  @Override
  public String getItemName() {
    return "A trusty rock";
  }

  @Override
  public String getItemDescription() {
    return "It may just be a rock, but a rock can do a lot. Pretty good for throwing at things.";
  }
}
