/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/**
 * Generic NPC factory interface, use this to create entities and create spawner functions which
 * take these as argument.
 */
public interface NpcFactory {
  /**
   * Create the NPC.
   *
   * @param position The initial position of the NPC.
   */
  Entity createNPC(Vector2 position);
}
