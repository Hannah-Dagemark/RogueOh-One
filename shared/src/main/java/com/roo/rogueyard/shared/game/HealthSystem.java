package com.roo.rogueyard.shared.game;

import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.*;

import com.roo.rogueyard.shared.game.sound.SoundComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;



public class HealthSystem extends ECSSystemSingle<HealthComponent> {
    private CompositeEventBus eventBus = new CompositeEventBus();

    public HealthSystem(CompositeEventBus eventBus) {
        super(HealthComponent.class);
        this.eventBus = eventBus;
    }

    @Override
    protected void updateSingle(Entity entity, HealthComponent component) {
        var damage = component.accumulatedDamage.total();
        var healing = component.accumulatedHealing;

        component.health += healing;
        component.health -= damage;

        if (component.health <= 0){
            /**#TODO
             * add die
             */
        }
        else    //only publish events if player is alive
        {
            SendEventsToView(entity, damage, healing);
        }

        //reset healing and damage for next frame
        component.accumulatedHealing = 0;
        component.accumulatedDamage.reset();
    }

    private void SendEventsToView(Entity entity,float damage, float healing) {

        if (damage > 0){
            eventBus.external.publish(new PlaySoundEvent(
                entity.getComponent(SoundComponent.class).audioSource,
                SoundCue.HURT
                )
            );
        }

        if (healing > 0){
            eventBus.external.publish(
                new PlaySoundEvent(
                    entity.getComponent(SoundComponent.class).audioSource, SoundCue.HEAL)
            );
        }
    }
}
