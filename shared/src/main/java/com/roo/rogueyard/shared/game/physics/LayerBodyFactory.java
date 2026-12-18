/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.LoopUtils;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.shared.engine.utils.mapgeneration.MarchingSquares;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.CollisionMask.CategoryBits;
import com.roo.rogueyard.shared.game.world.WalkableLayer;
import java.util.ArrayList;
import java.util.List;

/** Used for generating Box2D physics bodies from a map layout. */
public class LayerBodyFactory {
  /** The isovalue used for marching squares. */
  public static final float isovalue = WalkableLayer.WALL_CLIPPING_VALUE;

  /**
   * The factor of linear interpolation for marching squares. A value of 0 is no interpolation and 1
   * is maximum interpolation.
   */
  public static final float interpolation = 1;

  /** The resolution multiplier for the layer layout used for generating the layer hitboxes. */
  public static final float layerHitboxResolutionFactor = 1 / 4f;

  /** The base scale for layer hitbox positions not accounting for the resolution. */
  public static final float layerHitboxBaseScale = 0.3f;

  /** The scale multiplier for all positions in the layer hitboxes. */
  public static final float layerHitboxScale = layerHitboxBaseScale / layerHitboxResolutionFactor;

  /**
   * References the following error creating a loop shape in Box2D: Assertion {@code
   * b2DistanceSquared(vertices[i-1], vertices[i]) > 0.005f * 0.005f} failed.
   */
  private static float mergeMaximumSquaredDistance = 0.005f * 0.005f;

  /** The amount of merging iterations to do at the max. */
  private static int maxMergeIterations = 10;

  /**
   * Generates a list of physics body blueprint from a map layout.
   *
   * @param layerLayout The layer layout.
   * @return A list of the phyiscs body blueprints.
   */
  public static List<BodyBlueprint> bodyBlueprintsFromLayerLayout(float[][] layerLayout) {
    List<BodyBlueprint> bodies = new ArrayList<>();

    List<Vector2[]> loops = bodyBlueprintLoops(layerLayout);

    for (Vector2[] loop : loops) {
      var shape = new ChainShape();
      shape.createLoop(loop);

      short categoryMask = CollisionMask.builder().only(CategoryBits.STATIC).build().getMask();

      short collideMask = CollisionMask.builder().allExcept(CategoryBits.STATIC).build().getMask();

      BodyBlueprint bp =
          BodyBlueprint.builderFromShape((shape))
              .makeStatic()
              .categoryBits(categoryMask)
              .maskBits(collideMask)
              .build();

      bodies.add(bp);
    }

    return bodies;
  }

  /**
   * Generates a list of loops of vertices that would be physics bodies. ONLY USE FOR DEBUGGING.
   *
   * @param layerLayout The layer layout.
   * @return A list of the loops of vertices.
   */
  public static List<Vector2[]> debugBodyBlueprintLoops(float[][] layerLayout) {
    return bodyBlueprintLoops(layerLayout);
  }

  /**
   * Generates a list of loops of vertices that would be physics bodies. ONLY PUBLIC USE FOR
   * DEBUGGING.
   *
   * @param layerLayout The layer layout.
   * @return A list of the loops of vertices.
   */
  private static List<Vector2[]> bodyBlueprintLoops(float[][] layerLayout) {
    Vector2 offset = new Vector2(layerLayout.length, layerLayout[0].length).scl(-0.5f);
    Vector2 scale = new Vector2(layerHitboxScale, -layerHitboxScale);

    List<Vector2[]> loops =
        MarchingSquares.collectToLoops(MarchingSquares.march(layerLayout, isovalue, interpolation));

    List<Vector2[]> resultLoops = new ArrayList<>();

    for (Vector2[] loop : loops) {
      MathUtilities.applyOffsetAndScale(loop, offset, scale);

      for (int i = 0; i < maxMergeIterations; i++) {
        int beforeLength = loop.length;
        loop = LoopUtils.mergeByDistance(loop, mergeMaximumSquaredDistance);
        if (beforeLength == loop.length) {
          break;
        }
      }

      if (loop.length < 3) {
        continue;
      }

      resultLoops.add(loop);
    }

    return resultLoops;
  }

  /**
   * Creates an entity that holds the physics body for the given map layer.
   *
   * @param layer The layer to generate based on.
   * @return The created entities.
   */
  public static Entity[] createLayerBodyEntities(WalkableLayer layer) {
    float[][] layerLayout =
        layer.getConnectedLayerLayoutFloat(layerHitboxResolutionFactor, isovalue);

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
}
