package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;

public record UpdateInventoryEvent(Entity entity, InventoryComponent inventoryComponent) implements GameEvent{
}
