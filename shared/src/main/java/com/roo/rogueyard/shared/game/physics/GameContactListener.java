/* (C)2026 */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.combat.BaseDamageComponent;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourComponent;

class GameContactListener implements ContactListener {
  public GameContactListener() {}

  @Override
  public void beginContact(Contact contact) {
    collisionCase1(contact);
    collisionCase2(contact);
  }

  @Override
  public void endContact(Contact contact) {}

  @Override
  public void preSolve(Contact contact, Manifold oldManifold) {}

  @Override
  public void postSolve(Contact contact, ContactImpulse impulse) {}

  private void collisionCase1(Contact contact) {
    Fixture fixtureA = contact.getFixtureA();
    Fixture fixtureB = contact.getFixtureB();

    var entityA = (Entity) fixtureA.getBody().getUserData();
    var entityB = (Entity) fixtureB.getBody().getUserData();

    if (entityA == null || entityB == null) {
      return;
    }

    var trackingBehaviourA = entityA.getComponent(TrackingBehaviourComponent.class);
    if (trackingBehaviourA == null) {
      return;
    }

    var healthA = entityA.getComponent(HealthComponent.class);
    if (healthA == null) {
      return;
    }

    if (healthA.invincibilityTimer > 0) {
      return;
    }

    var baseDamageB = entityB.getComponent(BaseDamageComponent.class);
    if (baseDamageB == null) {
      return;
    }

    healthA.accumulatedDamage.add(baseDamageB.baseDamage);
    EntityManager.getInstance().destroyEntity(entityB);
  }

  private void collisionCase2(Contact contact) {
    Fixture fixtureA = contact.getFixtureA();
    Fixture fixtureB = contact.getFixtureB();

    var entityA = (Entity) fixtureA.getBody().getUserData();
    var entityB = (Entity) fixtureB.getBody().getUserData();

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
