/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.LoopUtils;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.shared.engine.utils.mapgeneration.MarchingSquares;
import com.roo.rogueyard.shared.game.world.WorldManager;
import java.util.ArrayList;
import java.util.List;

/** Used for generating Box2D physics bodies from a map layout. */
public class LayerBodyFactory {
  /**
   * References the following error creating a loop shape in Box2D: Assertion {@code
   * b2DistanceSquared(vertices[i-1], vertices[i]) > 0.005f * 0.005f} failed.
   */
  private static float mergeMaximumSquaredDistance = 0.006f * 0.006f;

  /** The resolution multiplier for the layer layout used for generating the layer hitboxes. */
  private final float layerHitboxResolutionFactor;

  /** The scale multiplier for all positions in the layer hitboxes. */
  private final float layerHitboxScale;

  /** The isovalue used for marching squares. */
  private final float isovalue;

  /**
   * Creates a layer body factory.
   *
   * @param layerHitboxResolutionFactor The resolution multiplier for the layer layout used for
   *     generating the layer hitboxes.
   * @param layerHitboxScale The scale multiplier for all positions in the layer hitboxes.
   */
  public LayerBodyFactory(
      float layerHitboxResolutionFactor, float layerHitboxScale, float isovalue) {
    this.layerHitboxResolutionFactor = layerHitboxResolutionFactor;
    this.layerHitboxScale = layerHitboxScale;
    this.isovalue = isovalue;
  }

  /**
   * Generates a list of physics body blueprint from a map layout.
   *
   * @param layerLayout The layer layout.
   * @return A list of the phyiscs body blueprints.
   */
  public List<BodyBlueprint> bodyBlueprintsFromLayerLayout(float[][] layerLayout) {
    List<BodyBlueprint> bodies = new ArrayList<>();

    Vector2 offset = new Vector2(layerLayout.length, layerLayout[0].length).scl(-0.5f);
    Vector2 scale = new Vector2(layerHitboxScale, -layerHitboxScale);

    List<Vector2[]> loops =
        MarchingSquares.collectToLoops(MarchingSquares.march(layerLayout, isovalue, 1));

    for (Vector2[] loop : loops) {
      MathUtilities.applyOffsetAndScale(loop, offset, scale);

      loop = LoopUtils.mergeByDistance(loop, mergeMaximumSquaredDistance);

      var shape = new ChainShape();
      shape.createChain(loop);

      bodies.add(BodyBlueprint.builderFromShape(shape).makeStatic().build());
    }

    return bodies;
  }

  /**
   * Creates an entity that holds the physics body for the current map layer.
   *
   * @return The created entity.
   */
  public Entity[] createLayerBodyEntities() {
    float[][] layerLayout =
        WorldManager.getInstance()
            .getCurrentLayer()
            .getLayerLayoutFloat(layerHitboxResolutionFactor);

    List<BodyBlueprint> bodies = bodyBlueprintsFromLayerLayout(layerLayout);

    Entity[] entities = new Entity[bodies.size()];

    for (int i = 0; i < bodies.size(); i++) {
      Entity entity = EntityManager.getInstance().createEntity();
      entity.addComponent(new TransformComponent(new Vector2()));
      entity.addComponent(new PhysicsBodyComponent(bodies.get(i)));
      entities[i] = entity;
    }

    return entities;
  }

  // TODO: Move these methods to somewhere better.
  /**
   * Get the layer hitbox scale.
   *
   * @return The scale.
   */
  public float getLayerHitboxScale() {
    return layerHitboxScale;
  }

  /**
   * Get the layer hitbox resolution factor.
   *
   * @return The resolution factor.
   */
  public float getLayerHitboxResolutionFactor() {
    return layerHitboxResolutionFactor;
  }

  /**
   * Get the isovalue used for marching squares.
   *
   * @return The isovalue.
   */
  public float getIsovalue() {
    return isovalue;
  }
}
