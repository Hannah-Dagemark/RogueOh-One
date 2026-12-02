package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.game.AssetSource;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 * Represents the event that a new visual element needs to be created for
 * an entity in the GameModel.
 */
public record PlaySoundEvent(AssetSource assetSource, SoundCue soundCue, Boolean loop) implements GameEvent {

    public String toKeyString() {
        return assetSource.name() + " " + soundCue.name();
    }
}
