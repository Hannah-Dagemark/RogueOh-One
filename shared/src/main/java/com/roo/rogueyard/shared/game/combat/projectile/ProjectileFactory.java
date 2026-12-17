/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.projectile;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.weapon.ProjectileSize;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** A factory for projectiles. */
@FunctionalInterface
public interface ProjectileFactory {
  /**
   * Create a projectile.
   *
   * @param position The intial position of the projectile.
   * @param velocity The intial velocity of the projectile.
   */
  Entity create(Vector2 position, Vector2 velocity);

  static final short categoryMask =
      CollisionMask.builder().only(CollisionMask.CategoryBits.PLAYER).build().getMask();

  static final short collideMask =
      CollisionMask.builder().allExcept(CollisionMask.CategoryBits.PLAYER).build().getMask();

  /**
   * A basic projectile factory.
   *
   * @param size The projectile size.
   * @param damage What damage the projectile should do.
   * @param visualType The visual type of the projectile.
   */
  public static ProjectileFactory simple(
      ProjectileSize size, DamageTypes damage, VisualType visualType) {
    return (position, velocity) -> {
      Entity projectile = EntityManager.getInstance().createEntity();
      projectile.addComponent(
          new TransformComponent(position, new Vector2(1f, 1f), velocity.angleDeg()));

      projectile.addComponent(
          new PhysicsBodyComponent(
              BodyBlueprint.builderFromCircle(size.radius())
                  .bullet()
                  .initialVelocity(velocity)
                  .categoryBits(categoryMask)
                  .maskBits(collideMask)
                  .build()));

      projectile.addComponent(new BaseDamageComponent(damage));
      projectile.addComponent(new VisualComponent(visualType));
      projectile.addComponent(new BulletComponent());

      return projectile;
    };
  }
}
