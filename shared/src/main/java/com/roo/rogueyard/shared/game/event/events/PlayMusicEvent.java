/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.sound.MusicTrack;

/** Represents the event when music should play. */
public record PlayMusicEvent(MusicTrack track, float volume, Boolean loop) implements GameEvent {}
