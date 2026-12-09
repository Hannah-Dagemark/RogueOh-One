/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

import com.badlogic.gdx.audio.Sound;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 *
 * @param loopID the ID of the loop that needs to be killed. Is created the same way it is created
 *               when stored in the loopingSounds map and will therefore find the sound its
 *               refering to.
 */
public record KillSoundEvent(String loopID) implements GameEvent {

  public KillSoundEvent(AssetSource assetSource, SoundCue soundCue) {
    this(
      assetSource.name() + soundCue.name()
    );
  }

  public KillSoundEvent(Entity entity, SoundCue soundCue){
    this(
      entity.id() + soundCue.name()
    );
  }
}
