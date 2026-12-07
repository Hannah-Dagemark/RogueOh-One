/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.ecs;

/** Represents a listener for recieving when a component has been added to an entity. */
public interface ComponentAddedListener {
  void onComponentAdded(Entity entity, Class<?> componentType, Object component);
}
