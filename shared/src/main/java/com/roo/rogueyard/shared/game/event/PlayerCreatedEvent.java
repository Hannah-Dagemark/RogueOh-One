/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;

/**
 * Represents the event that the/a player has been created.
 *
 * @param player The player entity.
 */
public record PlayerCreatedEvent(Entity player) implements GameEvent {}
