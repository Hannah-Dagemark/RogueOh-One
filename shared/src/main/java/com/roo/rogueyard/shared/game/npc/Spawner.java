/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/** A spawner class for spawning entities continously, for behaviour, see SpawnerBehaviourSystem */
public class Spawner {

  private final NpcFactory npcFactory;

  public Spawner(NpcFactory npcFactory) {
    this.npcFactory = npcFactory;
  }

  public Entity spawn(Vector2 position) {
    return npcFactory.createNPC(position);
  }
}
