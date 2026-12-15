/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.events.UpdateInventoryEvent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.world.WorldManager;

public class InventoryComponent implements Component {
  private Item primary;
  private Item secondary;
  private CompositeEventBus eventBus;

  public InventoryComponent() {}

  /**
   * Swap the items in the currently equipped primary and secondary slots
   *
   * @param entity the entity whose Inventory is having its slots swapped
   * @param eventBus the eventBus for triggering an "Update Inventory Event"
   */
  public void swapSlots(Entity entity, CompositeEventBus eventBus) {
    Item temp = this.primary;
    setPrimary(this.secondary);
    setSecondary(temp);
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }

  /**
   * Attempt to add an item to the inventory. The primary slot is prioritised, with items only being
   * added into the secondary slot when the primary is occupied but the secondary is not. If both
   * are full, the current primary is dropped onto the layer floor and replaced with the picked up
   * item.
   */
  public void addItem(Entity entity, Item item, CompositeEventBus eventBus) {
    if (primary == null) {
      setPrimary(item);
    } else if (secondary == null) {
      setSecondary(item);
    } else {
      WorldManager.getInstance()
          .getCurrentLayer()
          .dropItemOntoLayer(primary, entity.getComponent(TransformComponent.class).position);
      setPrimary(item);
    }

    this.eventBus = eventBus;
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }

  /**
   * Set the primary item to null and dispatch Update Inventory Event
   *
   * @param entity entity whose Inventory was effected
   */
  public void expendPrimary(Entity entity) {
    setPrimary(secondary);
    setSecondary(null);
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }

  /**
   * @return Primary item
   */
  public Item getPrimary() {
    return primary;
  }

  /**
   * @return Secondary item
   */
  public Item getSecondary() {
    return secondary;
  }

  public CompositeEventBus getEventBus() {
    return eventBus;
  }

  private void setPrimary(Item primary) {
    if (this.primary != null) {
      this.primary.onUnequip();
    }
    if (primary != null) {
      primary.onEquip();
    }
    this.primary = primary;
  }

  private void setSecondary(Item secondary) {
    this.secondary = secondary;
  }
}
