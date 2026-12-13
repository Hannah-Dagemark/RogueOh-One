/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.item.Ammo;
import com.roo.rogueyard.shared.game.item.InventoryType;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.visual.VisualType;

public class ShotgunShell extends Ammo {

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.SHOTGUN_SHELL;
  }

  @Override
  public String getItemName() {
    return "Shotgun Shell";
  }

  @Override
  public String getItemDescription() {
    return "Gun needs bullet, shotgun needs shell. This ought to do the trick";
  }
}
