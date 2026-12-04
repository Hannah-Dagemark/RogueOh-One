/* (C)2026 */
package com.roo.rogueyard.shared.game.npc;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.AllegianceType;
import com.roo.rogueyard.shared.game.AssetSource;
import com.roo.rogueyard.shared.game.AssetSourceComponent;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.VisualComponent;
import com.roo.rogueyard.shared.game.VisualType;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourComponent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

/**
 * Generic enemy Npc factory, which produces an enemy somewhere in the middle of the screen ( when
 * fullscreen ) which chases the player when it gets within range. At the moment, a good baseline
 * and template for expansion. Maybe a good future superclass to unify 'enemy' functionality and
 * structuring.
 */
public class EnemyNpcFactory implements NpcFactory {
  private static final float radius = 30;
  private static final float linearDamping = 1;
  private static final Vector2 scale = new Vector2(0.2f, 0.2f);

  @Override
  public Entity createNPC() {
    Entity enemy = EntityManager.getInstance().createEntity();
    enemy.addComponent(
        new TransformComponent(
            new Vector2().setToRandomDirection().scl(500).add(800, 500),
            scale,
            0));
    enemy.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    enemy.addComponent(new AssetSourceComponent(AssetSource.GOOBER));
    enemy.addComponent(new HealthComponent(100));
    enemy.addComponent(new TrackingBehaviourComponent(500, AllegianceType.HOSTILE));
    enemy.addComponent(new VisualComponent(VisualType.ENEMY, true));
    return enemy;
  }

  /** Returns the enemy body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    return BodyBlueprint.builderFromCircle(radius).linearDamping(linearDamping).build();
  }
}
