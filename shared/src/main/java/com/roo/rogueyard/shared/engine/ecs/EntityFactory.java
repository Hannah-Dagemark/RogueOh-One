/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.ecs;

/** Something that can create an entity. */
@FunctionalInterface
public interface EntityFactory {
  /** Create the entity. */
  Entity create();
}
