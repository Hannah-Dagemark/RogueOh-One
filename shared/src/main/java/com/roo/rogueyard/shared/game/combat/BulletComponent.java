/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** determines if an entity is a bullet, used for collision */
public class BulletComponent implements Component {

  private static final int DEFAULT_PIERCE = 0;

  /* pass through damage */
  public float pierce;

  public BulletComponent() {
    this.pierce = DEFAULT_PIERCE;
  }

  public BulletComponent(float pierce) {
    this.pierce = pierce;
  }
}
