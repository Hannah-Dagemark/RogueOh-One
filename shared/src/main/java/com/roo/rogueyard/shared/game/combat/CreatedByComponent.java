/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/** Holds the creator entity of the entity this component is on. */
public class CreatedByComponent implements Component {
  /** The entity that created this entity. */
  public final Entity entity;

  public CreatedByComponent(Entity entity) {
    this.entity = entity;
  }
}
