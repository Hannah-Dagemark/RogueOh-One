/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.npc.ecs.SpawnerBehaviourComponent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/**
 * A class to create boss npcs (right now hardcoded for a specific boss)
 */
public class BossNpcFactory implements NpcFactory {
  private static final float radius = 20;
  private static final float linearDamping = 1;
  private static final float density = 1;
  private static final Vector2 scale = new Vector2(1f, 1f);

  @Override
  public Entity createNPC(Vector2 position) {
    Entity enemy = EntityManager.getInstance().createEntity();
    enemy.addComponent(new TransformComponent(position, scale, 0f));
    enemy.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    enemy.addComponent(new HealthComponent(1000));
    enemy.addComponent(new BaseDamageComponent(new DamageTypes(0, 50, 0, 0, 0)));
    enemy.addComponent(new VisualComponent(VisualType.BOSS, true));
    enemy.addComponent(new AllegianceComponent(AllegianceType.HOSTILE));
    enemy.addComponent(new SpawnerBehaviourComponent(50, 500));
    return enemy;
  }

  /** Returns the enemy body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    return BodyBlueprint.builderFromCircle(radius)
        .linearDamping(linearDamping)
        .density(density)
        .makeStatic() // Immovable object
        .build();
  }
}
