package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.AssetSource;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 * Represents the event that a new visual element needs to be created for
 * an entity in the GameModel.
 */
public record PlaySoundEvent(Entity entity, SoundCue soundCue, Boolean loop, Long volume) implements GameEvent {

    public PlaySoundEvent(Entity entity, SoundCue soundCue) {
        this(entity, soundCue, false, 1L);
    }

    public PlaySoundEvent(Entity entity, SoundCue soundCue, Boolean loop){
        this(entity, soundCue, loop, 1L);
    }

    public PlaySoundEvent (Entity entity, SoundCue soundCue, Long volume){
        this(entity, soundCue, false, volume);
    }

    public String toKeyString() {
        return entity.id() + " " + soundCue.name();
    }
}
