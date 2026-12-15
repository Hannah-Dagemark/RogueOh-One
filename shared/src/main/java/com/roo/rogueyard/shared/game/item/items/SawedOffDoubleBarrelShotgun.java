/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

public class SawedOffDoubleBarrelShotgun extends WeaponEntityItem {
  public SawedOffDoubleBarrelShotgun() {
    super(WeaponFactory::createSawedOffDoubleBarrelShotgun);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.SAWED_OFF_DOUBLE_BARREL_SHOTGUN;
  }

  @Override
  public String getItemName() {
    return "Sawed-Off Double Barrel Shotty";
  }

  @Override
  public String getItemDescription() {
    return "This is pure destruction.";
  }
}
