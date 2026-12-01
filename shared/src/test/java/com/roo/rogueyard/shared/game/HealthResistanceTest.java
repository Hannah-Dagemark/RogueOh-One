package com.roo.rogueyard.shared.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

<<<<<<< HEAD
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
=======
>>>>>>> main
import org.junit.jupiter.api.Test;

import com.roo.rogueyard.shared.engine.ecs.EntityManager;

<<<<<<< HEAD
class HealthResistanceTest {
    @BeforeAll
    static void setUp() {
        new ResistanceSystem();
        new HealthSystem(new CompositeEventBus());
    }

    @BeforeEach
    void beforeEach() {
        EntityManager.getInstance().clearEntities();
    }

=======
class HealthResistanceTest extends IntegrationTest {
>>>>>>> main
    @Test
    void testBasicDamage() {
        float maxHealth = 100;
        float damage = 10;

        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new HealthComponent(maxHealth));

        var health = entity.getComponent(HealthComponent.class);
        health.accumulatedDamage.basic += damage;

        assertEquals(maxHealth, health.health);

        gameModel.update(0);

        assertEquals(maxHealth - damage, health.health);
    }

    @Test
    void testMultipleDamageTypes() {
        float maxHealth = 100;
        float basicDamage = 10;
        float rangedDamage = 40;

        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new HealthComponent(maxHealth));

        var health = entity.getComponent(HealthComponent.class);
        health.accumulatedDamage.basic += basicDamage;
        health.accumulatedDamage.ranged += rangedDamage;

        assertEquals(maxHealth, health.health);

        gameModel.update(0);

        assertEquals(maxHealth - basicDamage - rangedDamage, health.health);
    }

    @Test
    void testDamageWithResistance() {
        float maxHealth = 100;
        float damage = 10;
        float resistance = 0.5f;

        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new HealthComponent(maxHealth));
        entity.addComponent(new ResistanceComponent(
                new DamageResistance(resistance, 1f, 1f, 1f, 1f)));

        var health = entity.getComponent(HealthComponent.class);
        health.accumulatedDamage.basic += damage;

        assertEquals(maxHealth, health.health);

        gameModel.update(0);

        assertEquals(maxHealth - damage * resistance, health.health);
    }
}
