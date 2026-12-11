/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageFactorsComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.PlaySoundEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/**
 * if youre wondering why this is written like a system that can work for ANY entity instead
 * of just being a singleton, the idea is that it would be easier to use when converting
 * to multiplayer.
 */
public class LevelSystem extends ECSSystemSingle<LevelComponent> {

  private CompositeEventBus eventBus;
  private float levelUpStatMultiplier = 1.1f;

  public LevelSystem(CompositeEventBus eventBus) {
    super(LevelComponent.class);
    this.eventBus = eventBus;
  }

  @Override
  protected void updateSingle(Entity entity, LevelComponent level) {
    level.xp += level.accumulatedXp;
    level.accumulatedXp = 0;

    int levels = 0;
    while (level.xp >= level.xpRequiredToLevelUp) {
      level.xp -= level.xpRequiredToLevelUp;
      levels++;
    }
    levelUp(levels, entity, level);
  }

  private void levelUp(int levels, Entity entity, LevelComponent levelComponent) {
    if (levels > 0) {
      levelComponent.level += levels;
      eventBus.external.publish(new PlaySoundEvent(AssetSource.PLAYER, SoundCue.LEVEL_UP));
      updateStats(entity, levels, levelComponent);
      /** #TODO Needs some visual effects and a number showing what level you are */
    }
  }

  private void updateStats(Entity entity, int levels, LevelComponent levelComponent) {
    while (levels > 0) {
      entity
        .getComponent(DamageFactorsComponent.class)
        .multiplyAllFactors(levelUpStatMultiplier);

      levelComponent.xpRequiredToLevelUp *= levelUpStatMultiplier;

      levels--;
    }
  }
}
