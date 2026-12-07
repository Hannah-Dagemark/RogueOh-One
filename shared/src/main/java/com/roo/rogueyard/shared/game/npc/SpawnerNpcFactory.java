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
 * Generic enemy Npc factory, which produces an enemy somewhere in the middle of
 * the screen ( when
 * fullscreen ) which chases the player when it gets within range. At the
 * moment, a good baseline
 * and template for expansion. Maybe a good future superclass to unify 'enemy'
 * functionality and
 * structuring.
 */
public class SpawnerNpcFactory implements NpcFactory {
  // TODO: these fields should probably be defined for each type of NPC instead of
  // being hardcoded into the spawner
  private static final float radius = 5;
  private static final float linearDamping = 1;
  private static final float density = 3f;
  private static final Vector2 scale = new Vector2(1f, 1f);

  public SpawnerNpcFactory() {
    // TODO: make this generalized for all NPC types
    // this would require the enemies to be defined in classes
    // (or something similar)
  }

  // TEMP: only spawns small goobers for now, see todo above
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
