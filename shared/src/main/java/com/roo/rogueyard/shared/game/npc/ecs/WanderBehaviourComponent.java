/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Component;

public class WanderBehaviourComponent implements Component {
  public Vector2 wanderTargetPosition;
  public float deltaBetweenWander;
  public float wanderMovementDistanceMaximum;

  public WanderBehaviourComponent() {
    wanderTargetPosition = null;
    deltaBetweenWander = 0f;
    wanderMovementDistanceMaximum = 0f;
  }
}
