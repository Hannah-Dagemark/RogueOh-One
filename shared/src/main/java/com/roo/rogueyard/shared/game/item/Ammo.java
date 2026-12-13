/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.game.visual.VisualType;

public abstract class Ammo extends Item{

  public InventoryType getInventoryType() {
    return InventoryType.AMMO;
  }
}
