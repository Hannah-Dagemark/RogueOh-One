/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/** Represents the event that a sound needs to be played. */

/**
 * @param assetSource what is playing the sound?
 * @param soundCue what kind of sound is it?
 * @param volume how loud should the sound be?
 * @param loop should the sound loop?
 * @param entityID what's the ID of the entity that plays the sound?
 * @param distance how far away is the entity?
 * @param angle what angle from the player is the entity?
 */
public record PlaySoundEvent(
    AssetSource assetSource,
    SoundCue soundCue,
    Long volume,
    Boolean loop,
    int entityID,
    float distance,
    float angle)
    implements GameEvent {

  public PlaySoundEvent(AssetSource assetSource, SoundCue soundCue) {
    this(assetSource, soundCue, 1L, false, -1, 0, 0);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue) {
    this(entity, soundCue, 1L);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume) {
    this(entity, soundCue, volume, false);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume, Boolean loop) {
    this(
        entity.getComponent(AssetSourceComponent.class).assetSource,
        soundCue,
        volume,
        loop,
        entity.id(),
        0,
        0);
  }

  public String toKeyString() {
    return entityID + " " + soundCue.name();
  }
}
