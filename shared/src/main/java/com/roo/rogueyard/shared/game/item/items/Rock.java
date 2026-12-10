/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.visual.VisualType;

public class Rock extends Item {

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.ROCK;
  }
}
