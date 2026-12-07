/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.ComponentWithRequirements;
import com.roo.rogueyard.shared.engine.ecs.RequiredComponentsBuilder;
import java.util.List;

/** Basic component which holds velocity for an entity as a gdx.math Vector2 :D */
public class VelocityComponent implements ComponentWithRequirements {
  public Vector2 velocity;

  public VelocityComponent(Vector2 velocity) {
    this.velocity = velocity;
  }

  @Override
  public List<Class<? extends Component>> requiredComponents() {
    return new RequiredComponentsBuilder().add(TransformComponent.class).build();
  }
}
