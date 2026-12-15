/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon;

/** Default sizes for projectiles. */
public enum ProjectileSize {
  SMALL(0.1f),
  MEDIUM(0.3f),
  BIG(0.5f);

  private float radius;

  private ProjectileSize(float radius) {
    this.radius = radius;
  }

  /** The projectile radius. */
  public float radius() {
    return radius;
  }
}
