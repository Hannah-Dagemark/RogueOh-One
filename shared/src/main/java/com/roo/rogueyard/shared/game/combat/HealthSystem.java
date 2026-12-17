/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.npc.ecs.XpComponent;
import com.roo.rogueyard.shared.game.player.LevelComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

public class HealthSystem extends ECSSystemSingle<HealthComponent> {
  private final CompositeEventBus eventBus;

  public HealthSystem(CompositeEventBus eventBus) {
    super(HealthComponent.class);

    this.eventBus = eventBus;
  }

  @Override
  protected void updateSingle(Entity entity, HealthComponent component) {
    float previousHealth = component.health;
    float totalAccumulatedDamage = component.accumulatedDamage.total();
    component.health += component.accumulatedHealing;
    component.health -= totalAccumulatedDamage;

    component.health = Math.clamp(component.health, 0, component.maxHealth);

    component.invincibilityTimer =
        Math.max(0, component.invincibilityTimer - ECSManager.getInstance().getDeltaTime());

    if (totalAccumulatedDamage > 0) {
      component.invincibilityTimer =
          Math.max(component.invincibilityTimer, component.invincibilityDuration);
      eventBus.external.publish(new PlaySoundEvent(entity, SoundCue.HURT));
    }

    if (component.health != previousHealth) {
      eventBus.external.publish(new UpdateHealthEvent(entity, component));
    }

    component.accumulatedHealing = 0;
    component.accumulatedDamage = DamageTypes.zero();

    if (component.health <= 0) {
      if (entity.getComponent(DeathComponent.class) != null) {
        entity.getComponent(DeathComponent.class).triggerDeathEffect();
      }

      var attackerLevel = component.mostRecentAttacker.get().getComponent(LevelComponent.class);
      var targetXp = entity.getComponent(XpComponent.class);
      if (attackerLevel != null && targetXp != null) {
        attackerLevel.accumulatedXp += targetXp.xp;
      }

      eventBus.external.publish(new PlaySoundEvent(entity, SoundCue.DIE));
      EntityManager.getInstance().destroyEntity(entity);
    }
  }
}
