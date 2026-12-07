/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.ComponentWithRequirements;
import com.roo.rogueyard.shared.engine.ecs.RequiredComponentsBuilder;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import java.util.List;

/**
 * Component which makes the entity spawn a number of sub entities around it.
 * Uses Allegiance to see if (for example) the player is nearby.
 *
 *
 *
 * TODO: add field for which NPC to spawn (default now is tiny goober)
 * see SpawnerNpcFactory
 */
public class SpawnerBehaviourComponent implements ComponentWithRequirements {
  public float triggerDistance;
  public float cooldown;
  public float spawnrate;

  /**
   * Creates a HuntBehaviourComponent.
   *
   * @param triggerDistance The trigger distance of the spawning behaviour.
   * @param spawnrate The rate at which it spawns NPCs
   */
  public SpawnerBehaviourComponent(float triggerDistance, float spawnrate) {
    this.triggerDistance = triggerDistance;
    this.spawnrate = spawnrate;
    this.cooldown = spawnrate;
  }

  @Override
  public List<Class<? extends Component>> requiredComponents() {
    return new RequiredComponentsBuilder().add(AllegianceComponent.class).build();
  }

}
