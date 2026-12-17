/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** Determines if an entity is a bullet, used for collision. */
public class BulletComponent implements Component {
  /** The amount of entites the bullet can pass through before being destroyed. */
  public float pierce;

  /** Creates a {@link BulletComponent} with no pierce */
  public BulletComponent() {
    this.pierce = 0;
  }

  /**
   * Creates a {@link BulletComponent}
   *
   * @param pierce The amount of entites the bullet can pass through before being destroyed.
   */
  public BulletComponent(float pierce) {
    this.pierce = pierce;
  }
}
