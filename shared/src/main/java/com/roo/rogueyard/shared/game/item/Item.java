/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.game.visual.VisualType;

/**
 * Abstract Item Parent Class, which defines the basic methods needed for all items to be drawn both
 * as entities on the ground and icons in the player's inventory. Items which can be used by either
 * the player or enemies and can end up dropped on the layer floor should inherit from this class.
 */
public abstract class Item {
  public Item() {}

  /**
   * The item visual type.
   *
   * @return the VisualType used for the icon and world sprite for this item.
   */
  public abstract VisualType getItemEntityVisualType();

  /**
   * The item name.
   *
   * @return the name of this item used for display in the inventory, hotbar and possible index.
   */
  public abstract String getItemName();

  /**
   * The item description.
   *
   * @return a description describing this item. Will probably end up implemented as tooltip flavour
   *     or index text.
   */
  public abstract String getItemDescription();

  /** The inventory type of this item. */
  public abstract InventoryType getInventoryType();

  /** Run when this item is equipped. */
  public void onEquip() {}

  /** Run when this item is unequipped. */
  public void onUnequip() {}
}
