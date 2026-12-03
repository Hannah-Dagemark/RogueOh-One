/* (C)2026 */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.MarchingSquares;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.shared.game.world.WorldManager;
import java.util.ArrayList;
import java.util.List;

/** Used for generating Box2D physics bodies from a map layout. */
public class LayerBodyFactory {
  /**
   * Generates a list of physics body blueprint from a map layout.
   *
   * @param layerLayout The layer layout.
   * @return A list of the phyiscs body blueprints.
   */
  public static List<BodyBlueprint> bodyBlueprintsFromLayerLayout(float[][] layerLayout) {
    List<BodyBlueprint> bodies = new ArrayList<>();

    Vector2 offset = new Vector2(layerLayout.length, layerLayout[0].length).scl(-0.5f);
    Vector2 scale = new Vector2(5 * 4 * 8, -5 * 4 * 8);

    List<Vector2[]> loops =
        MarchingSquares.collectToGraphs(MarchingSquares.march(layerLayout, 0.25f, 1));

    for (Vector2[] loop : loops) {
      MathUtilities.applyOffsetAndScale(loop, offset, scale);

      var shape = new ChainShape();
      shape.createLoop(loop);

      bodies.add(BodyBlueprint.builderFromShape(shape).makeStatic().build());
    }

    return bodies;
  }

  /**
   * Creates an entity that holds the physics body for the current map layer.
   *
   * @return The created entity.
   */
  public static Entity createLayerBodyEntity() {
    float[][] layerLayout =
        WorldManager.getInstance().getCurrentLayer().getLayerLayoutFloat(1 / 8f);

    List<BodyBlueprint> bodies = bodyBlueprintsFromLayerLayout(layerLayout);

    Entity entity = EntityManager.getInstance().createEntity();
    entity.addComponent(new TransformComponent(new Vector2()));
    entity.addComponent(new PhysicsBodyComponent(bodies.get(4)));

    return entity;
  }
}
