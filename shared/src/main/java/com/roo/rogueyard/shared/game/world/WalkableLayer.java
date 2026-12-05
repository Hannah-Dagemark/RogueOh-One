/* (C)2026 */
package com.roo.rogueyard.shared.game.world;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.ImageWriter;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.engine.utils.seed.RandomRef;
import com.roo.rogueyard.shared.game.VisualComponent;
import com.roo.rogueyard.shared.game.npc.EnemyNpcFactory;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
import com.roo.rogueyard.shared.game.world.entities.DescendPointFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Represents the spaces the player navigates in and moves between in the world. */
public class WalkableLayer {
  private static final double distanceTaper =
      7; // increase for more aggressive generation of walls around the edges
  private static final double scaleFactor =
      0.14; // Scales the image in or out in sharpness. Lower values tends to mean less cohesion.

  private final DescendPointEntity[] descendPoints;
  private final PseudoSeed seed;
  private final int difficultyFactor;
  private final double layoutSeed;
  private final int[][] standardScaleLayerLayout;
  private final Map<Float, int[][]> layerLayoutAtScaleMap = new HashMap<>();
  private final RandomRef enemyRandomizer;

  private Entity[] layerBodyEntities;
  private Entity[] enemies;

  /**
   * Creates a new walkable layer for a Layered Map using a seed. This process is seed
   * deterministic. The layout and static environment elements / entities are generated upon
   * creation, but active entities like enemies are only created upon activation using
   * activateLayer().
   *
   * @param map The map which the layer belongs to
   * @param seed The seed instance which should be used for random generation
   * @param difficultyFactor The difficulty factor of the layer
   * @param generationRandomizer The randomiser the layer should use for generating terrain and
   *     objects
   * @param enemyRandomizer The randomiser the layer should use for generating enemies and enemy
   *     properties
   */
  WalkableLayer(
      LayeredMap map,
      PseudoSeed seed,
      int difficultyFactor,
      RandomRef generationRandomizer,
      RandomRef enemyRandomizer) {
    this.seed = seed;
    this.layoutSeed = seed.getRandom(generationRandomizer).nextDouble();
    this.standardScaleLayerLayout = getLayerLayout(1);
    this.difficultyFactor = difficultyFactor;
    this.descendPoints = generateDescentPoints(seed.getRandom(generationRandomizer), map);
    this.enemyRandomizer = enemyRandomizer;
  }

  /** Activates the current layer, making objects visible and spawns enemies. */
  void activateLayer() {
    enemies = generateEnemies(this.seed.getRandom(enemyRandomizer), this.difficultyFactor);

    for (DescendPointEntity descendPoint : descendPoints) {
      descendPoint.getComponent(VisualComponent.class).visible = true;
    }

    layerBodyEntities = WorldManager.getInstance().getLayerBodyFactory().createLayerBodyEntities();
  }

  /**
   * Clears the layer of all associated entities and objects, destroying them. This is in essence
   * 'unloading' a layer.
   */
  void clearLayer() {
    for (Entity enemy : enemies) {
      EntityManager.getInstance().destroyEntity(enemy);
    }

    for (Entity descendPoint : descendPoints) {
      EntityManager.getInstance().destroyEntity(descendPoint);
    }

    for (Entity layerBodyEntity : layerBodyEntities) {
      EntityManager.getInstance().destroyEntity(layerBodyEntity);
    }
  }

  /**
   * Private generator function for generating all enemies in a layer
   *
   * @param randomNumberGenerator The generator that should be used for enemies
   * @param difficultyFactor The difficulty factor that should be used for enemies ( typicaly
   *     layer's difficulty factor )
   * @return A fixed array of the generated enemies
   */
  private Entity[] generateEnemies(Random randomNumberGenerator, int difficultyFactor) {
    EnemyNpcFactory standardEnemyFactory = new EnemyNpcFactory();
    int amountOfEnemies = randomNumberGenerator.nextInt(difficultyFactor, 3 + difficultyFactor * 2);
    Entity[] enemies = new Entity[amountOfEnemies];
    for (int i = 0; i < amountOfEnemies; i++) {
      Vector2 randomPositionVector =
          new Vector2(
              randomNumberGenerator.nextFloat(-1, 1), randomNumberGenerator.nextFloat(-1, 1));
      int randomPositionScalar = randomNumberGenerator.nextInt(100, 800);
      randomPositionVector.scl(randomPositionScalar);
      enemies[i] = standardEnemyFactory.createNPC();
      enemies[i].getComponent(TransformComponent.class).position =
          getPositionWithSpace(randomPositionVector, 100);
    }
    return enemies;
  }

  /**
   * Private generator function for generating all descend points in a layer
   *
   * @param randomPositionGenerator The randomiser that should be used for descend point positions
   *     and amounts
   * @param map The map the descend points should belong to and reference ( for descending in the
   *     map )
   * @return A fixed array of the descend points
   */
  private DescendPointEntity[] generateDescentPoints(
      Random randomPositionGenerator, LayeredMap map) {
    int amountOfDescendPoints = randomPositionGenerator.nextInt(1, 4);
    DescendPointEntity[] descendPoints = new DescendPointEntity[amountOfDescendPoints];
    for (int i = 0; i < amountOfDescendPoints; i++) {
      Vector2 point =
          new Vector2(
              randomPositionGenerator.nextInt(-250, 250),
              randomPositionGenerator.nextInt(-250, 250));
      Vector2 descendPointLocation = getPositionWithSpace(point, 100);
      descendPoints[i] = DescendPointFactory.createDescendPoint(descendPointLocation, map);
      System.out.println("Placed descend point at " + descendPointLocation);
    }
    return descendPoints;
  }

  /**
   * Get the standard layout of the Layer given by the layout generation function
   *
   * @return a 2-dimensional array of 0 or 1 integers, representing walls or walkable terrain
   */
  public int[][] getLayerLayout() {
    return this.standardScaleLayerLayout;
  }

  /**
   * Generate a scaled representation of the layer layout.
   *
   * @param scale A floating point scalar multiplier of the resolution of the layer layout plane.
   * @return A 2-dimensional array of 0 or 1 integers, representing walls or walkable terrain.
   */
  public int[][] getLayerLayout(float scale) {
    if (layerLayoutAtScaleMap.containsKey(scale)) {
      return layerLayoutAtScaleMap.get(scale);
    } else {
      int[][] map =
          ImageWriter.generateSimplexNoiseMap(
              this.layoutSeed,
              scale,
              scaleFactor,
              WorldManager.getInstance().getIsovalue(),
              distanceTaper);
      layerLayoutAtScaleMap.put(scale, map);
      return map;
    }
  }

  /**
   * Generate a float scaled representation of the layer layout.
   *
   * @param scale A floating point scalar multiplier of the resolution of the layer layout plane.
   * @return A 2-dimensional array of values between 0 and 1, representing walls or walkable
   *     terrain.
   */
  public float[][] getLayerLayoutFloat(float scale) {
    return ImageWriter.generateSimplexNoiseMapFloat(
        this.layoutSeed, scale, scaleFactor, distanceTaper);
  }

  public Vector2 getPositionWithSpace(Vector2 origin, int zoneDiameter) {
    int i = 1;
    Vector2 position = new Vector2(origin).add(500, 500);
    while (isOutOfBounds(position, zoneDiameter)) {
      for (int j = 0; j < i; j += Math.ceilDiv(zoneDiameter, 10)) {
        for (int k = 0; k < i; k += Math.ceilDiv(zoneDiameter, 10)) {
          if (!isOutOfBounds(new Vector2(position).add(j, k), zoneDiameter)) {
            return new Vector2(j, k).add(origin);
          } else if (!isOutOfBounds(new Vector2(position).add(j, -k), zoneDiameter)) {
            return new Vector2(j, -k).add(origin);
          } else if (!isOutOfBounds(new Vector2(position).add(-j, k), zoneDiameter)) {
            return new Vector2(-j, k).add(origin);
          } else if (!isOutOfBounds(new Vector2(position).add(-j, -k), zoneDiameter)) {
            return new Vector2(-j, -k).add(origin);
          }
        }
      }
      i += Math.ceilDiv(zoneDiameter, 25);
      if (i > 500) {
        return null;
      }
    }
    return (position);
  }

  public boolean isOutOfBounds(Vector2 position, int zoneDiameter) {
    for (int i = (int) position.x - Math.floorDiv(zoneDiameter, 2);
        i <= (int) position.x + Math.floorDiv(zoneDiameter, 2);
        i++) {
      for (int j = (int) position.y - Math.floorDiv(zoneDiameter, 2);
          j <= (int) position.y + Math.floorDiv(zoneDiameter, 2);
          j++) {
        if (i > 0 && i < 1000 && j > 0 && j < 1000) {
          if (getLayerLayout()[i][j] == 1) {
            return true;
          }
        }
      }
    }
    return false;
  }

  /* The functions below are marked as package-local since they should only be referenced to the current layer through the world manager */

  /**
   * Get the layers descend points.
   *
   * @return A fixed array of descend point entities.
   */
  DescendPointEntity[] getDescendPoints() {
    return descendPoints;
  }

  /**
   * Get the layers enemies.
   *
   * @return A fixed array of all the layers enemies.
   */
  Entity[] getEnemies() {
    return enemies;
  }
}
