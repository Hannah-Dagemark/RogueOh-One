package com.roo.rogueyard.shared.game;

import java.util.List;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.ComponentWithRequirements;
import com.roo.rogueyard.shared.engine.ecs.RequiredComponentsBuilder;

public class HealthComponent implements ComponentWithRequirements {
    public float health;
    public float maxHealth;
    public float accumulatedHealing;
    public AccumulatedDamage accumulatedDamage;

    public HealthComponent(float maxHealth) {
        this.health = maxHealth;
        this.maxHealth = maxHealth;
        this.accumulatedHealing = 0;
        this.accumulatedDamage = new AccumulatedDamage();
    }

    @Override
    public List<Class<? extends Component>> requiredComponents() {
        return new RequiredComponentsBuilder()
                .add(AssetSourceComponent.class)
                .build();
    }
}
