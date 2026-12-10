/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.game.visual.VisualType;

public abstract class Item {
  public Item() {}

  public abstract VisualType getItemEntityVisualType();

  public abstract String getItemName();

  public abstract String getItemDescription();
}
