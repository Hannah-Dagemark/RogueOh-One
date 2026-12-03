/* (C)2026 */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.game.sound.MusicTrack;

/** Represents the event when music should play. */
public record PlayMusicEvent(MusicTrack track, Boolean loop) implements GameEvent {}
