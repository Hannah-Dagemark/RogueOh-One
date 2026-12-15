/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

/**
 * Represents the event that the/a player has been created.
 *
 * @param transform The player transform component.
 * @param physicsBody The player physics body component.
 */
public record PlayerCreatedEvent(TransformComponent transform, PhysicsBodyComponent physicsBody)
    implements GameEvent {}
