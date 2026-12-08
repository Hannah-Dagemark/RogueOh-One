/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/** Represents the event that a sound needs to be played. */

// need to know: position, volume, soundCue, loop, assetSource
// how do we play a sound nicely and dynamically? We take an angle, distance, volume, soundCue,
// loop, volume

public record PlaySoundEvent(
    AssetSource assetSource,
    SoundCue soundCue,
    Long volume,
    Boolean loop,
    int entityID,
    float distance,
    float angle)
    implements GameEvent {
  public PlaySoundEvent(Entity entity, SoundCue soundCue) {
    this(
        entity.getComponent(AssetSourceComponent.class).assetSource,
        soundCue,
        1L,
        false,
        entity.id(),
        0,
        0);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume) {
    this(
        entity.getComponent(AssetSourceComponent.class).assetSource,
        soundCue,
        volume,
        false,
        entity.id(),
        0,
        0);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Boolean loop) {
    this(
        entity.getComponent(AssetSourceComponent.class).assetSource,
        soundCue,
        1L,
        loop,
        entity.id(),
        0,
        0);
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
