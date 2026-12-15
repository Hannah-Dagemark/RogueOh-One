/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.CreatedByComponent;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageFactorsComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import java.util.Optional;

/**
 * Box2D contact listener that resolves combat damage and projectile lifecycle events on entity
 * collisions.
 */
class GameContactListener implements ContactListener {

  /** Creates a new contact listener for physics combat interactions. */
  public GameContactListener() {}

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
  public void endContact(Contact contact) {}

  @Override
  public void preSolve(Contact contact, Manifold oldManifold) {}

  @Override
  public void postSolve(Contact contact, ContactImpulse impulse) {}

  private void resolveOneWayHit(Entity attacker, Entity target) {
    if (attacker == null || target == null || attacker.equals(target)) {
      return;
    }

    AllegianceComponent attackerAllegiance = attacker.getComponent(AllegianceComponent.class);
    AllegianceComponent targetAllegiance = target.getComponent(AllegianceComponent.class);

    if ((attackerAllegiance != null && targetAllegiance != null)
        && attackerAllegiance.allegiance == targetAllegiance.allegiance) {
      return;
    }

    var bullet = attacker.getComponent(BulletComponent.class);
    if (bullet != null) {
      if (bullet.pierce > 0) {
        bullet.pierce--;
      } else {
        EntityManager.getInstance().destroyEntity(attacker);
      }
    }

    var targetHealth = target.getComponent(HealthComponent.class);
    var attackerDamage = attacker.getComponent(BaseDamageComponent.class);

    if (targetHealth == null || attackerDamage == null || targetHealth.invincibilityTimer > 0) {
      return;
    }

    // NOTE: Invincibility added here to avoid double collisions on the same frame.
    targetHealth.invincibilityTimer =
        Math.max(targetHealth.invincibilityTimer, targetHealth.invincibilityDuration);

    var createdBy = attacker.getComponent(CreatedByComponent.class);
    Entity effectiveAttacker = createdBy != null ? createdBy.entity : attacker;

    targetHealth.mostRecentAttacker = Optional.of(effectiveAttacker);

    var damageFactors = effectiveAttacker.getComponent(DamageFactorsComponent.class);

    DamageTypes baseDamage = attacker.getComponent(BaseDamageComponent.class).baseDamage;
    if (damageFactors != null) {
      baseDamage = baseDamage.mul(damageFactors.damageFactors);
    }

    targetHealth.accumulatedDamage = targetHealth.accumulatedDamage.add(attackerDamage.baseDamage);
  }
}
