/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityFactory;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.world.PreserveBetweenScenesComponent;

/** An item that has a representing entity that is spawned upon equpping the item. */
public abstract class EntityItem extends Item {
  private final EntityFactory factory;
  protected Entity entity;

  /**
   * Create an EntityItem.
   *
   * @param factory The factory to used to create the entity this item represents.
   */
  public EntityItem(EntityFactory factory) {
    this.factory = factory;
  }

  @Override
  public InventoryType getInventoryType() {
    return InventoryType.HELD;
  }

  @Override
  public void onEquip() {
    entity = factory.create();
    entity.addComponent(new PreserveBetweenScenesComponent()); // All item entities need to persist.
  }

  @Override
  public void onUnequip() {
    EntityManager.getInstance().destroyEntity(entity);
    entity = null;
  }
}
