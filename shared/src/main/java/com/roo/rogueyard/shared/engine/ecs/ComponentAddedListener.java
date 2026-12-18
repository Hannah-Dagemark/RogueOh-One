/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.ecs;

/** Represents a listener for recieving when a component has been added to an entity. */
public interface ComponentAddedListener {
  /**
   * What to do when a component has been added.
   *
   * @param entity The entity which the component was added to.
   * @param componentType The type of the added component.
   * @param component The added component.
   */
  void onComponentAdded(Entity entity, Class<?> componentType, Object component);
}
