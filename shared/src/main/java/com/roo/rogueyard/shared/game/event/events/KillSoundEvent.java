/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 * Represents the event that a new visual element needs to be created for an entity in the
 * GameModel.
 */
public record KillSoundEvent(Entity entity, SoundCue soundCue) implements GameEvent {

  public String toKeyString() {
    return entity.id() + " " + soundCue.name();
  }
}
