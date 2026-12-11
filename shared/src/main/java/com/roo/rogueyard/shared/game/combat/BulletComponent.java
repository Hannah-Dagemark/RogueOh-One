/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** determines if an entity is a bullet, used for collision */
public class BulletComponent implements Component {
  public float pierce;

  public BulletComponent() {
    this.pierce = 0;
  }

  public BulletComponent(float pierce) {
    this.pierce = pierce;
  }
}
