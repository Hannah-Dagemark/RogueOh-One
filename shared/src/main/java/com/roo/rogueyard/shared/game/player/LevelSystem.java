package com.roo.rogueyard.shared.game.player;

import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.GameEventBus;
import com.roo.rogueyard.shared.game.event.PlaySoundEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

public class LevelSystem extends ECSSystemSingle<LevelComponent> {

  private CompositeEventBus eventBus;

  public LevelSystem(CompositeEventBus eventBus) {
    super(LevelComponent.class);
    this.eventBus = eventBus;
  }

  @Override
  protected void updateSingle(Entity entity, LevelComponent level) {
    level.xp += level.accumulatedXp;

    int levels = 0;
    while (level.xp >= level.xpRequiredToLevelUp) {
      level.xp -= level.xpRequiredToLevelUp;
      levels++;
    }
    levelUp(levels, entity, level);
  }

  private void levelUp(int levels, Entity entity, LevelComponent levelComponent) {
    if (levels > 0){
      levelComponent.level += levels;
      eventBus.external.publish(new PlaySoundEvent(entity, SoundCue.LEVEL_UP));
      /**#TODO
       * Needs some visual effects
       * and a number showing what level you are
       */
    }
  }
}
