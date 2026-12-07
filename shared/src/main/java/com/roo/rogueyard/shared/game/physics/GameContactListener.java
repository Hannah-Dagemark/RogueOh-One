/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourComponent;

class GameContactListener implements ContactListener {
  public GameContactListener() {}

  @Override
  public void beginContact(Contact contact) {
    Fixture fixtureA = contact.getFixtureA();
    Fixture fixtureB = contact.getFixtureB();

    var entityA = (Entity) fixtureA.getBody().getUserData();
    var entityB = (Entity) fixtureB.getBody().getUserData();

    enemyOnPlayerCase(entityA, entityB);
    enemyOnPlayerCase(entityB, entityA);

    if (fixtureA.getFilterData().categoryBits == 0b000000000000010) {
      bulletOnEnemyCase(entityB, entityA);
    } else if (fixtureB.getFilterData().categoryBits == 0b000000000000010) {
      bulletOnEnemyCase(entityA, entityB);
    }
  }

  @Override
  public void endContact(Contact contact) {}

  @Override
  public void preSolve(Contact contact, Manifold oldManifold) {}

  @Override
  public void postSolve(Contact contact, ContactImpulse impulse) {}

  private void bulletOnEnemyCase(Entity entityA, Entity entityB) {
    if (entityA == null || entityB == null) {
      return;
    }

    var baseDamageB = entityB.getComponent(BaseDamageComponent.class);
    if (baseDamageB == null) {
      return;
    }

    var trackingBehaviourA = entityA.getComponent(TrackingBehaviourComponent.class);
    var healthA = entityA.getComponent(HealthComponent.class);
    if (trackingBehaviourA == null || healthA == null) {
      EntityManager.getInstance().destroyEntity(entityB);
      return;
    }

    if (healthA.invincibilityTimer > 0) {
      EntityManager.getInstance().destroyEntity(entityB);
      return;
    }

    healthA.accumulatedDamage.add(baseDamageB.baseDamage);
    EntityManager.getInstance().destroyEntity(entityB);
  }

  private void enemyOnPlayerCase(Entity entityA, Entity entityB) {
    if (entityA == null || entityB == null) {
      return;
    }

    var trackingBehaviourA = entityA.getComponent(TrackingBehaviourComponent.class);
    if (trackingBehaviourA == null) {
      return;
    }

    var healthB = entityB.getComponent(HealthComponent.class);
    if (healthB == null) {
      return;
    }

    if (healthB.invincibilityTimer > 0) {
      return;
    }

    var baseDamageA = entityA.getComponent(BaseDamageComponent.class);
    if (baseDamageA == null) {
      return;
    }

    healthB.accumulatedDamage.add(baseDamageA.baseDamage);
    healthB.invincibilityTimer += 0.5f;
  }
}
