package com.roo.rogueyard.shared.engine.ecs;

/** Something that can create an entity. */
@FunctionalInterface
public interface EntityFactory {
  /** Create the entity. */
  Entity create();
}
