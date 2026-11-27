package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualComponent;

/**
 *call this event when entity tragically dies.
 */
public record EntityDiedEvent(Entity entity) implements GameEvent {
}
