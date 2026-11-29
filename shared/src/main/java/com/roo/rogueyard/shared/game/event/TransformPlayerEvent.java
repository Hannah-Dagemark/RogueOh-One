package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.game.physics.TransformComponent;

public record TransformPlayerEvent(TransformComponent transformComponent) implements GameEvent {
}
