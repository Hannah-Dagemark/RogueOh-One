/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.ComponentWithRequirements;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.RequiredComponentsBuilder;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.npc.NpcFactory;

import java.util.List;

/**
 * Component which makes the entity spawn a number of sub entities around it.
 * Uses Allegiance for triggering within triggerDistance
 */
public class SpawnerBehaviourComponent implements ComponentWithRequirements {
  public float triggerDistance;
  public float cooldown;
  public float spawnrate;
  public Entity target;
  public NpcFactory factory;

  /**
   * Creates a SpawnerBehaviourComponent.
   *
   * @param triggerDistance The trigger distance of the spawning behaviour.
   * @param spawnrate       The rate at which it spawns NPCs
   * @param factory         The factory for the NPC that the spawner should use
   */
  public SpawnerBehaviourComponent(float triggerDistance, float spawnrate, NpcFactory factory) {
    this.triggerDistance = triggerDistance;
    this.spawnrate = spawnrate;
    this.cooldown = spawnrate;
    this.factory = factory;
    this.target = null;
  }

  @Override
  public List<Class<? extends Component>> requiredComponents() {
    return new RequiredComponentsBuilder().add(AllegianceComponent.class).build();
  }
}
