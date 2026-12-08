/* (C)2026 */
package com.roo.rogueyard.shared.game.event;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.AssetSource;
import com.roo.rogueyard.shared.game.AssetSourceComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 * Represents the event that a new visual element needs to be created for an entity in the
 * GameModel.
 */

//need to know: position, volume, soundCue, loop, assetSource
//how do we play a sound nicely and dynamically? We take an angle, distance, volume, soundCue, loop, volume

public record PlaySoundEvent(AssetSource assetSource,
                             SoundCue soundCue,
                             Long volume,
                             Boolean loop,
                             int entityID,
                             float distance,
                             float angle)
implements GameEvent
{
  public PlaySoundEvent(Entity entity, SoundCue soundCue) {
    this(entity.getComponent(AssetSourceComponent.class).assetSource,
      soundCue,
      1L,
      false,
      entity.id(),
      0,
      0);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume) {
    this(entity, soundCue, false, volume);
  }

  public String toKeyString() {
    return entityID + " " + soundCue.name();
  }

}

public record PlaySoundEvent(Entity entity, SoundCue soundCue, Boolean loop, Long volume)
    implements GameEvent {

  public PlaySoundEvent(Entity entity, SoundCue soundCue) {
    this(entity, soundCue, false, 1L);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Boolean loop) {
    this(entity, soundCue, loop, 1L);
  }

  public PlaySoundEvent(Entity entity, SoundCue soundCue, Long volume) {
    this(entity, soundCue, false, volume);
  }

  public String toKeyString() {
    return entity.id() + " " + soundCue.name();
  }
}
