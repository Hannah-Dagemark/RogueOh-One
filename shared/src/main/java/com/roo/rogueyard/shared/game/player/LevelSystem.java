/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageFactorsComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateXpEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/** Handles triggering level ups for enties and modifies their stats. */
public class LevelSystem extends ECSSystemSingle<LevelComponent> {
  private final CompositeEventBus eventBus;
  private float levelUpStatMultiplier = 1.1f;

  public LevelSystem(CompositeEventBus eventBus) {
    super(LevelComponent.class);
    this.eventBus = eventBus;
  }

  @Override
  protected void updateSingle(Entity entity, LevelComponent level) {
    level.xp += level.accumulatedXp;

    if (level.accumulatedXp > 0) {
      eventBus.external.publish(new UpdateXpEvent(entity, level));
    }

    level.accumulatedXp = 0;

    int levels = 0;
    while (level.xp >= level.xpRequiredToLevelUp) {
      level.xp -= level.xpRequiredToLevelUp;
      level.xpRequiredToLevelUp *= levelUpStatMultiplier;
      levels++;
    }

    if (levels > 0) {
      levelUp(levels, entity, level);
    }
  }

  private void levelUp(int levels, Entity entity, LevelComponent levelComponent) {
    levelComponent.level += levels;
    eventBus.external.publish(new PlaySoundEvent(AssetSource.PLAYER, SoundCue.LEVEL_UP));
    updateStats(entity, levels, levelComponent);
  }

  private void updateStats(Entity entity, int levels, LevelComponent levelComponent) {
    float totalStatGain = (float) Math.pow(levelUpStatMultiplier, levels);
    entity.getComponent(DamageFactorsComponent.class).damageFactors.scl(totalStatGain);
    var health = entity.getComponent(HealthComponent.class);
    health.maxHealth *= totalStatGain;
    health.health *= totalStatGain;
    eventBus.external.publish(new UpdateHealthEvent(entity, health));
  }
}
