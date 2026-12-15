/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.projectile;

import com.badlogic.gdx.math.Vector2;
import java.util.Random;

/** Has a method for creating a intial velocity for a projectile. */
@FunctionalInterface
public interface ProjectileVelocityGiver {
  /**
   * Velocity for a projectile.
   *
   * @param direction The direction to shoot in.
   */
  Vector2 velocity(Vector2 direction);

  /**
   * Velocity toward direction scaled with the given speed.
   *
   * @param speed The move speed.
   */
  public static ProjectileVelocityGiver simple(float speed) {
    return direction -> new Vector2(direction).nor().scl(speed);
  }

  /**
   * Velocity toward direction scaled with the given speed.
   *
   * @param speed The move speed.
   * @param spread The amount of spread. A value of 0 is no spread.
   * @param random The random generator to use.
   */
  public static ProjectileVelocityGiver withSpread(float speed, float spread, Random random) {
    return direction -> {
      var velocity = new Vector2(direction);
      if (spread > 0f) {
        velocity.add(
            new Vector2(random.nextFloat(-spread, spread), random.nextFloat(-spread, spread)));
      }
      return velocity.scl(speed);
    };
  }
}
