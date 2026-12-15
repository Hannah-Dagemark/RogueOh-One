/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.ResistanceComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageResistance;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import org.junit.jupiter.api.Test;

class HealthResistanceTest extends IntegrationTest {
  @Test
  void testBasicDamage() {
    float maxHealth = 100;
    float damage = 10;

    var entity = EntityManager.getInstance().createEntity();
    entity.addComponent(new AssetSourceComponent(AssetSource.PLAYER));
    entity.addComponent(new HealthComponent(maxHealth));

    var health = entity.getComponent(HealthComponent.class);
    health.accumulatedDamage = health.accumulatedDamage.add(DamageTypes.basic(damage));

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
    entity.addComponent(new AssetSourceComponent(AssetSource.PLAYER));
    entity.addComponent(new HealthComponent(maxHealth));

    var health = entity.getComponent(HealthComponent.class);
    health.accumulatedDamage =
        health.accumulatedDamage.add(new DamageTypes(basicDamage, 0, rangedDamage, 0, 0));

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
    entity.addComponent(new AssetSourceComponent(AssetSource.PLAYER));
    entity.addComponent(new HealthComponent(maxHealth));
    entity.addComponent(new ResistanceComponent(new DamageResistance(resistance, 1f, 1f, 1f, 1f)));

    var health = entity.getComponent(HealthComponent.class);
    health.accumulatedDamage = health.accumulatedDamage.add(DamageTypes.basic(damage));

    assertEquals(maxHealth, health.health);

    gameModel.update(0);

    assertEquals(maxHealth - damage * resistance, health.health);
  }
}
