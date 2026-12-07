/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.game.physics.TransformComponent;

/**
 * Represents the event that the/a player has had a Transform Component attached to them. This can
 * be used to link a function to the player position at launch.
 *
 * @param transformComponent the Transform Component that was attached to the player.
 */
public record TransformPlayerEvent(TransformComponent transformComponent) implements GameEvent {}
