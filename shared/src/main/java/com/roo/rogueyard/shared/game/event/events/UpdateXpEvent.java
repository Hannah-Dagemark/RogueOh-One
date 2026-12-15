/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.player.LevelComponent;

/**
 * Represents that the xp of an entity has changed.
 *
 * @param entity The entity whose xp was changed.
 * @param levelComponent The level component of that entity.
 */
public record UpdateXpEvent(Entity entity, LevelComponent levelComponent) implements GameEvent {}
