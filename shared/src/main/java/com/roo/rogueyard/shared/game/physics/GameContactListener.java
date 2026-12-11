/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;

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

    var entityA = (Entity) fixtureA.getBody().getUserData();
    var entityB = (Entity) fixtureB.getBody().getUserData();

    if (entityA == null || entityB == null || entityA.equals(entityB)) {
      return;
    }

    resolveOneWayHit(entityA, entityB);
    resolveOneWayHit(entityB, entityA);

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

  private void resolveOneWayHit(Entity attacker, Entity target) {
    if (attacker == null || target == null || attacker.equals(target)) {
      return;
    }

    var targetHealth = target.getComponent(HealthComponent.class);
    var attackerDamage = attacker.getComponent(BaseDamageComponent.class);

    if (targetHealth != null && attackerDamage != null && targetHealth.invincibilityTimer <= 0) {
      targetHealth.accumulatedDamage.add(attackerDamage.baseDamage);
    }

    var bullet = attacker.getComponent(BulletComponent.class);
    if (bullet != null) {
      if (bullet.pierce > 0) {
        bullet.pierce--;
        // TODO: reduce damage with damage factor here
      } else {
        EntityManager.getInstance().destroyEntity(attacker);
      }
    }
  }
}
