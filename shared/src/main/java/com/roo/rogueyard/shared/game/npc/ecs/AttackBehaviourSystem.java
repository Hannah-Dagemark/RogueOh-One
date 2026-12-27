/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.ecs.ECSSystemSingle;
import com.roo.rogueyard.shared.engine.ecs.Entity;

public class AttackBehaviourSystem extends ECSSystemSingle<AttackBehaviourComponent> {

  public AttackBehaviourSystem() {
    super(AttackBehaviourComponent.class);
  }

  @Override
  protected void updateSingle(Entity entity, AttackBehaviourComponent component) {
    if (component.getRemainingDelta() > 0) {
      component.subtractAttackDelta(ECSManager.getInstance().getDeltaTime());
    } else {
      component.attackMethod.accept(
          new AttackBehaviourComponent.AttackerAndAttacked(entity, component.target));
      component.resetAttackDelta();
    }
  }
}
