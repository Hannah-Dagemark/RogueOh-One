package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.game.sound.AudioSource;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 * Represents the event that a new visual element needs to be created for
 * an entity in the GameModel.
 */
public record PlaySoundEvent(AudioSource audioSource, SoundCue soundCue) implements GameEvent {
}
