/* (C)2026 */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.visual.VisualComponent;

/**
 * Represents the event that a new visual element needs to be created for an entity in the
 * GameModel.
 */
public record CreateVisualEntityEvent(Entity entity, VisualComponent visualComponent)
    implements GameEvent {}
