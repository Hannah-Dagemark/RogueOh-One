/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourComponent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/**
 * Funny little goobers :D
 * does poison damage
 */
public class GooberNpcFactory implements NpcFactory {
  private static final float radius = 5;
  private static final float linearDamping = 1;
  private static final float density = 3f;
  private static final Vector2 scale = new Vector2(1f, 1f);

  @Override
  public Entity createNPC(Vector2 position) {
    Entity goober = EntityManager.getInstance().createEntity();
    goober.addComponent(new TransformComponent(position, scale, 0f));
    goober.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    goober.addComponent(new HealthComponent(25));
    goober.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 0, 0, 15)));
    goober.addComponent(new TrackingBehaviourComponent(200, AllegianceType.HOSTILE));
    goober.addComponent(new VisualComponent(VisualType.GOOBER, true));
    return goober;
  }

  /** Returns the enemy body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    return BodyBlueprint.builderFromCircle(radius)
        .linearDamping(linearDamping)
        .density(density)
        .build();
  }
}
