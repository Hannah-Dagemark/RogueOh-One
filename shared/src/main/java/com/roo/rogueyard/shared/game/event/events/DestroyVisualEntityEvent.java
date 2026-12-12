/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.GameEvent;

/**
 * Represents the event that a visual element needs to be removed that previously represented an
 * entity in the GameModel.
 */
public record DestroyVisualEntityEvent(Entity entity) implements GameEvent {}
