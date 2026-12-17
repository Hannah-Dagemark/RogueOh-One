/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.projectile;

import com.badlogic.gdx.math.Vector2;

/** Has a method for creating a intial position for a projectile. */
@FunctionalInterface
public interface ProjectilePositionGiver {
  /**
   * Position for a projectile.
   *
   * @param direction The direction to shoot in.
   * @param initialPosition The initial position to calculate relative to.
   */
  Vector2 position(Vector2 initialPosition, Vector2 direction);

  /**
   * Placed toward direction scaled with the given offset.
   *
   * @param offset The offset from the initialPosition.
   */
  public static ProjectilePositionGiver simple(float offset) {
    return (initialPosition, direction) -> new Vector2(direction).scl(offset).add(initialPosition);
  }
}
