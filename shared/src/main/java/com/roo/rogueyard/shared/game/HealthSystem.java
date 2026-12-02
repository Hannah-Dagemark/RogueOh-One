package com.roo.rogueyard.shared.game;

import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.PlaySoundEvent;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

public class HealthSystem extends ECSSystemSingle<HealthComponent> {
    private final CompositeEventBus eventBus;

    public HealthSystem(CompositeEventBus eventBus) {
        super(HealthComponent.class);

        this.eventBus = eventBus;
    }

    @Override
    protected void updateSingle(Entity entity, HealthComponent component) {
        var damage = component.accumulatedDamage.total();
        var healing = component.accumulatedHealing;

        var previousHealth = component.health;
        component.health += healing;
        component.health -= damage;

        if (component.health <= 0 && previousHealth > 0) {
            // TODO: Die here
            die();
        }
        else if (component.health > 0)
        {
            sendEventsToView(entity, damage, healing);
        }

        if (previousHealth != component.health) {
            eventBus.external.publish(new UpdateHealthEvent(entity, component));
        }

        component.accumulatedHealing = 0;
        component.accumulatedDamage.reset();
    }

    private void die() {
        eventBus.external.publish(new PlaySoundEvent(AssetSource.PLAYER, SoundCue.DIE, false));
    }

    private void sendEventsToView(Entity entity, float damage, float healing) {
        var assetSource = entity.getComponent(AssetSourceComponent.class).assetSource;

        if (damage > 0) {
            eventBus.external.publish(new PlaySoundEvent(
                    assetSource, SoundCue.HURT, false));
        }

        if (healing > 0) {
            eventBus.external.publish(new PlaySoundEvent(
                    assetSource, SoundCue.HEAL, false));
        }
    }
}
