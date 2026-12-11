/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.UpdateInventoryEvent;

public class InventoryComponent implements Component {
  private Item primary;
  private Item secondary;
  private CompositeEventBus eventBus;

  public InventoryComponent() {}

  public void swapSlots(Entity entity, CompositeEventBus eventBus) {
    Item temp = this.primary;
    this.primary = this.secondary;
    this.secondary = temp;
    System.out.println("Swapped " + primary + " with " + secondary);
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }

  public void addItem(Entity entity, Item item, CompositeEventBus eventBus) {
    if (primary != null && secondary == null) {
      secondary = item;
    } else {
      primary = item;
    }
    this.eventBus = eventBus;
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }

  public void expendPrimary(Entity entity) {
    this.primary = null;
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }

  public Item getPrimary() {
    return primary;
  }

  public Item getSecondary() {
    return secondary;
  }
}
