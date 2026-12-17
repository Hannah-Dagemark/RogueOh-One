/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** Determines if an entity is a bullet, used for collision. */
public class BulletComponent implements Component {
  private static final int DEFAULT_PIERCE = 0;

  /** The amount of entites the bullet can pass through before being destroyed. */
  public int pierce;

  /** Creates a {@link BulletComponent} with the default amount of pierce */
  public BulletComponent() {
    this.pierce = DEFAULT_PIERCE;
  }

  /**
   * Creates a {@link BulletComponent}
   *
   * @param pierce The amount of entites the bullet can pass through before being destroyed.
   */
  public BulletComponent(int pierce) {
    this.pierce = pierce;
  }
}
