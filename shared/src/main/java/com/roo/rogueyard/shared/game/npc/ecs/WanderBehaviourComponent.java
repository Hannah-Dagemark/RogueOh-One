/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Component;

public class WanderBehaviourComponent implements Component {
  public Vector2 wanderTargetPosition = null;
  public float deltaBetweenWander;
  public float wanderMovementDistanceMaximum;
  private float remainingWanderDelta;
  public boolean wandering;

  public WanderBehaviourComponent() {
    this(0f, 0f, false);
  }

  public WanderBehaviourComponent(
      float deltaBetweenWander, float wanderMovementDistanceMaximum, boolean wanderOnStart) {
    this.deltaBetweenWander = deltaBetweenWander;
    this.wanderMovementDistanceMaximum = wanderMovementDistanceMaximum;
    remainingWanderDelta = deltaBetweenWander;
    wandering = wanderOnStart;
  }

  void subtractWanderDelta(float delta) {
    remainingWanderDelta = Math.max(0, remainingWanderDelta - delta);
  }

  void resetWanderDelta() {
    remainingWanderDelta = deltaBetweenWander;
  }

  public void wanderToPosition(Vector2 position) {
    wanderToPosition(position, true);
  }

  public void wanderToPosition(Vector2 position, boolean wanderAfterArrival) {
    wandering = wanderAfterArrival;
    remainingWanderDelta = deltaBetweenWander;
    wanderTargetPosition = position;
  }

  public void stopWandering() {
    wandering = false;
    wanderTargetPosition = null;
    remainingWanderDelta = deltaBetweenWander;
  }

  float getRemainingDelta() {
    return remainingWanderDelta;
  }
}
