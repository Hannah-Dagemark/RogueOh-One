/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import java.util.function.Consumer;

public class AttackBehaviourComponent implements Component {

  public record AttackerAndAttacked(Entity attacker, Entity attacked) {}

  public Entity target;
  public float deltaBetweenAttacks;
  private float remainingAttackDelta;

  public Consumer<AttackerAndAttacked> attackMethod;

  public AttackBehaviourComponent(
      Entity target, float timeBetweenAttacks, Consumer<AttackerAndAttacked> attackMethod) {
    this.target = target;
    this.deltaBetweenAttacks = timeBetweenAttacks;
    remainingAttackDelta = deltaBetweenAttacks;
    this.attackMethod = attackMethod;
  }

  void subtractAttackDelta(float delta) {
    remainingAttackDelta = Math.max(0, remainingAttackDelta - delta);
  }

  void resetAttackDelta() {
    remainingAttackDelta = deltaBetweenAttacks;
  }

  float getRemainingDelta() {
    return remainingAttackDelta;
  }
}
