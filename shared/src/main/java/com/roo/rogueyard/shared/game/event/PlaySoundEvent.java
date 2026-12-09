/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/** Represents the event that a sound needs to be played. */

/**
 * @param assetSource what is playing the sound?
 * @param soundCue what kind of sound is it?
 * @param volume how loud should the sound be?
 * @param loop should the sound loop?
 * @param loopID what's the ID of the loop so we can end the loop?
 * @param distance how far away is the entity?
 * @param angle what angle from the player is the entity?
 */
public record PlaySoundEvent(
    AssetSource assetSource,
    SoundCue soundCue,
    float volume,
    Boolean loop,
    String loopID,
    float distance,
    float angle)
    implements GameEvent {


public PlaySoundEvent(AssetSource assetSource, SoundCue soundCue){
  this(
    assetSource,
    soundCue,
    1L
  );
}

  public PlaySoundEvent(AssetSource assetSource, SoundCue soundCue, Long volume){
    this(
      assetSource,
      soundCue,
      1L,
      false
    );
  }

  public PlaySoundEvent(AssetSource assetSource, SoundCue soundCue, Long volume, Boolean loop){
    this(
      assetSource,
      soundCue,
      volume,
      loop,
      (assetSource.name()+soundCue.name()),
      0,
      0
    );
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue) {
    this(
      entity,
      soundCue,
      1L
    );
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume) {
    this(
      entity,
      soundCue,
      volume,
      false
    );
    }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume, Boolean loop) {
    this(
        entity.getComponent(AssetSourceComponent.class).assetSource,
        soundCue,
        volume,
        loop,
        entity.id() + soundCue.name(),
        0,
        0);
    }
  }
