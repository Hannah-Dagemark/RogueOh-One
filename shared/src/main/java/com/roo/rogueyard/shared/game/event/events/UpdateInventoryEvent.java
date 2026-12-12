/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;

/**
 * Represents the even that an entity inventory has been updated / modified in some way
 *
 * @param entity entity whose inventory contents changed
 * @param inventoryComponent the inventory component which changed
 */
public record UpdateInventoryEvent(Entity entity, InventoryComponent inventoryComponent)
    implements GameEvent {}
