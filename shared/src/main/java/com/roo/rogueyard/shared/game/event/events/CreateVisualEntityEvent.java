/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;

/**
 * Represents the event that a new visual element needs to be created for an entity in the {@link
 * GameModel}.
 *
 * @param entity The entity.
 * @param visualComponent The visual component on the entity.
 */
public record CreateVisualEntityEvent(Entity entity, VisualComponent visualComponent)
    implements GameEvent {}
