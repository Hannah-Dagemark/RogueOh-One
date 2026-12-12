/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/**
 * Indicates that an item can be 'used' with the primary use key. Gets context entity and position
 * used at.
 */
public interface Usable {
  public boolean use(Entity usedByEntity, Vector2 usedDirectionPosition);
}
