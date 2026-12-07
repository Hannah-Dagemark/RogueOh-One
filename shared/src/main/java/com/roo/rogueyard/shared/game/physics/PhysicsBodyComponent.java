/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.Body;
import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.ComponentWithRequirements;
import com.roo.rogueyard.shared.engine.ecs.RequiredComponentsBuilder;
import java.util.List;

/** Holds a Box2D body simulated by the PhysicsSystem every update. */
public class PhysicsBodyComponent implements ComponentWithRequirements {
  public Body body;
  public final BodyBlueprint bodyBlueprint;

  public PhysicsBodyComponent(BodyBlueprint bodyBlueprint) {
    this.bodyBlueprint = bodyBlueprint;
  }

  @Override
  public List<Class<? extends Component>> requiredComponents() {
    return new RequiredComponentsBuilder().add(TransformComponent.class).build();
  }
}
