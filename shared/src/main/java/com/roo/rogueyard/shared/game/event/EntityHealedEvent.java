package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualComponent;

/**
 *call this event when entity heals
 */
public record EntityHealedEvent(Entity entity, float amount) implements GameEvent {
}
