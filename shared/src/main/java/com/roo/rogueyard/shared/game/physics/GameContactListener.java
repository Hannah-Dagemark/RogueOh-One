/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Filter;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourComponent;

/**
 * Handles damage
 */
class GameContactListener implements ContactListener {
  public GameContactListener() {
  }

  @Override
  public void beginContact(Contact contact) {
    Fixture fixtureA = contact.getFixtureA();
    Fixture fixtureB = contact.getFixtureB();

    generalCase(fixtureA, fixtureB);
    generalCase(fixtureB, fixtureA);
  }

  @Override
  public void endContact(Contact contact) {
  }

  @Override
  public void preSolve(Contact contact, Manifold oldManifold) {
  }

  @Override
  public void postSolve(Contact contact, ContactImpulse impulse) {
  }

  private void generalCase(Fixture fixtureA, Fixture fixtureB) {

    var entityA = (Entity) fixtureA.getBody().getUserData();
    var entityB = (Entity) fixtureB.getBody().getUserData();

    if (entityA == null || entityB == null) {
      return;
    }

    if (checkMasks(fixtureA, fixtureB)) {
      damage(entityB);
    }
  }

  private void damage(Entity entity) {
    var healthB = entity.getComponent(HealthComponent.class);
    if (healthB == null) {
      return;
    }

    if (healthB.invincibilityTimer > 0) {
      return;
    }

    var baseDamageA = entity.getComponent(BaseDamageComponent.class);
    if (baseDamageA == null) {
      return;
    }

    healthB.accumulatedDamage.add(baseDamageA.baseDamage);
    // healthB.invincibilityTimer += 0.5f; // TODO: centralize inv time

  }

  /**
   * check the masks if the fixtures should collide
   */
  private boolean checkMasks(Fixture fixtureA, Fixture fixtureB) {
    Filter filterA = fixtureA.getFilterData();
    Filter filterB = fixtureB.getFilterData();

    boolean collide = (filterA.maskBits & filterB.categoryBits) != 0 && (filterA.categoryBits & filterB.maskBits) != 0;

    return collide;
  }
}
