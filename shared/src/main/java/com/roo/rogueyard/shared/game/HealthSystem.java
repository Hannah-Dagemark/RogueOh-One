package com.roo.rogueyard.shared.game;

import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.EntityDamagedEvent;
import com.roo.rogueyard.shared.game.event.EntityHealedEvent;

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
        else    //only publish damagedevents if player is alive
        {
            if (damage > 0){
                eventBus.external.publish(new EntityDamagedEvent(entity, damage));
            }
            if (healing > 0){
                eventBus.external.publish(new EntityHealedEvent(entity, healing));
            }
        }

        //reset healing and damage for next frame
        component.accumulatedHealing = 0;
        component.accumulatedDamage.reset();
    }
}
