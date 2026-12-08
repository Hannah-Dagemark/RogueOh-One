/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import java.util.ArrayList;
import java.util.List;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.UpdateInventoryEvent;

public class InventoryComponent implements Component {
  private Item primary;
  private Item secondary;

  public InventoryComponent() {
  }

  public void swapSlots() {
    Item temp = this.primary;
    this.primary = this.secondary;
    this.secondary = temp;
  }

  public void addItem(Entity entity, Item item, CompositeEventBus eventBus) {
    if (primary != null && secondary == null) {
      secondary = item;
    } else {
      primary = item;
    }
    eventBus.external.publish(new UpdateInventoryEvent(entity, this));
  }
}
