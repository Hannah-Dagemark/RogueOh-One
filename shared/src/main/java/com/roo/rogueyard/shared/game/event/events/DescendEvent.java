package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.game.event.GameEvent;

/**
 * Represents the event of descending to another layer.
 *
 * @param layer The layer index to descend to.
 */
public record DescendEvent(int layer) implements GameEvent {}
