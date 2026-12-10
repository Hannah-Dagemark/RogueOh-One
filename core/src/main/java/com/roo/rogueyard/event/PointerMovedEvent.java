/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.event;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.game.event.GameEvent;

/**
 * Represents the event that the pointer position moved.
 *
 * @param pointerPosition The screen space pointer position.
 */
public record PointerMovedEvent(Vector2 pointerPosition) implements GameEvent {}
