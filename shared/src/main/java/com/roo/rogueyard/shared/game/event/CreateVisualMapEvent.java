package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualComponent;

/**
 * Represents the event that a new map layout should be sent
 * to the renderer
 */
public record CreateVisualMapEvent(double[][] mapLayout) implements GameEvent {

}
