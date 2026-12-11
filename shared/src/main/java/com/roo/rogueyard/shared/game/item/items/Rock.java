/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.visual.VisualType;

public class Rock extends Item {

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.ROCK;
  }

  @Override
  public String getItemName() {
    return "Rapid-Fire Shooty";
  }

  @Override
  public String getItemDescription() {
    return "There are those who think they can outsmart you. Maybe, maybe. But you've yet to meet someone who can outsmart Boolet";
  }
}
