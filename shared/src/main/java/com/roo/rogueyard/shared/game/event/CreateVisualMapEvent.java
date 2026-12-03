/* (C)2026 */
package com.roo.rogueyard.shared.game.event;

/** Represents the event that a new map layout should be sent to the renderer */
public record CreateVisualMapEvent(int[][] mapLayout) implements GameEvent {}
