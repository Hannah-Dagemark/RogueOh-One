/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ComponentManager;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.npc.EnemyNpcFactory;
import com.roo.rogueyard.shared.game.npc.SpawnerNpcFactory;
import com.roo.rogueyard.shared.game.physics.TransformComponent;


import java.util.Map;

/**
 * System which spawns NPCs on the entity
 * keeping a check on if an entity is within spawning distance.
 *
 * A SpawnerBehaviourComponent requires an allegiance
 */
public class SpawnerBehaviourSystem extends ECSSystemSingle<SpawnerBehaviourComponent> {

  public SpawnerBehaviourSystem() {
    super(SpawnerBehaviourComponent.class);
  }

  @Override
  protected void updateSingle(Entity entity, SpawnerBehaviourComponent spawnerBehaviour) {
    var transform = entity.getComponent(TransformComponent.class);
    var targetBehaviour = entity.getComponent(TargetBehaviourComponent.class);


    if (targetBehaviour != null) {
      var targetTransform = targetBehaviour.aggroTarget.getComponent(TransformComponent.class);
      var delta = new Vector2(transform.position).sub(targetTransform.position);

      // TODO: specify here which npc to spawn

      // TODO: use deltatime here
      if(spawnerBehaviour.cooldown <= 0) {
        SpawnerNpcFactory spawnerNpcFactory = new SpawnerNpcFactory();
        spawnerNpcFactory.createNPC(transform.position);
        spawnerBehaviour.cooldown = spawnerBehaviour.spawnrate;
      } else {
        spawnerBehaviour.cooldown--;
      }

      if (delta.len() > spawnerBehaviour.triggerDistance) {
        entity.removeComponent(HuntBehaviourComponent.class);
      }

    } else {
      Map<Entity, TransformComponent> eligibleTargets = ComponentManager.getInstance()
          .getComponentsMap(TransformComponent.class);

      for (var target : eligibleTargets.entrySet()) {
        var targetEntity = target.getKey();
        var targetTransform = target.getValue();
        Vector2 delta = new Vector2(transform.position).sub(targetTransform.position);
        if (delta.len() <= spawnerBehaviour.triggerDistance) {

          if (targetEntity.getComponent(AllegianceComponent.class) != null) {
            // Allegiance is required component for this entity, hence no nullcheck
            var entityAllegiance = entity.getComponent(AllegianceComponent.class).allegiance;
            var targetAllegiance = targetEntity.getComponent(AllegianceComponent.class).allegiance;

            if (targetAllegiance == entityAllegiance) {
              continue;
            }
          }
          entity.addComponent(new TargetBehaviourComponent(targetEntity));
          break;
        }
      }
    }
  }
}
