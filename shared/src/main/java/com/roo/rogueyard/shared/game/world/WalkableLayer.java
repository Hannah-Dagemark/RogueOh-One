/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.mapgeneration.LayerGenerator;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.engine.utils.seed.RandomRef;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.items.Rock;
import com.roo.rogueyard.shared.game.npc.BulkerNpcFactory;
import com.roo.rogueyard.shared.game.npc.PeeperNpcFactory;
import com.roo.rogueyard.shared.game.physics.LayerBodyFactory;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
import com.roo.rogueyard.shared.game.world.entities.DescendPointFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/** Represents the spaces the player navigates in and moves between in the world. */
public class WalkableLayer {
  /** The clipping point between 0 and 1. Under this value is ground and over it is wall. */
  public static final float WALL_CLIPPING_VALUE = 0.25f;

  /**
   * Increase for more aggressive generation of walls around the edges, creating a larger buffer
   * between map edge and playable area.
   */
  private static final double MAP_DISTANCE_TAPER = 7;

  /**
   * Scales the map in or out in sharpness. Lower values tends to mean less cohesion. Behaves
   * similar to zooming in or out.
   */
  private static final double MAP_SCALE_FACTOR = 0.14;

  /*
   * the number of checks until exception when finding spawn location for enemies
   */
  private static final int SPAWN_LOCATION_CHECK_COUNT = 50;

  /* Player parameters */
  private static final int PLAYER_SPAWN_ZONE_DIAMETER = 30;
  /* Enemy parameters */
  private static final int ENEMY_SPAWN_ZONE_DIAMETER = 5;
  private static final float ENEMY_MIN_DISTANCE_TO_PLAYER_SPAWN_POINT = 100f;
  /* descend point parameters */
  private static final int DESCEND_POINT_SPAWN_ZONE_DIAMETER = 10;
  private static final int DESCEND_POINT_SPAWN_MIN_COUNT = 8;
  private static final int DESCEND_POINT_SPAWN_MAX_COUNT = 15;
  private static final float DESCEND_POINT_MIN_DISTANCE_TO_PLAYER_SPAWN_POINT = 200f;
  /* stone (weapon) parameters */
  private static final int STONE_SPAWN_ZONE_DIAMETER = 10;
  private static final int STONE_SPAWN_MIN_COUNT = 5;
  private static final int STONE_SPAWN_MAX_COUNT = 10;

  private DescendPointEntity[] descendPoints;
  private Map<Entity, Item> droppedItems = new HashMap<>();
  private final PseudoSeed seed;
  private final int difficultyFactor;
  private final double layoutSeed;
  private final int[][] standardScaleLayerLayout;
  private final Map<Float, int[][]> layerLayoutAtScaleMap = new HashMap<>();
  private final RandomRef enemyRandomizer;
  private final RandomRef generationRandomizer;
  private final Vector2 playerSpawnPoint = new Vector2();
  private final int width;
  private final int height;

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
    this.generationRandomizer = generationRandomizer;
    this.enemyRandomizer = enemyRandomizer;
    this.layoutSeed = seed.getRandom(generationRandomizer).nextDouble();
    this.standardScaleLayerLayout = getLayerLayout(1);
    this.difficultyFactor = difficultyFactor;
    this.width = getLayerLayout().length;
    this.height = getLayerLayout()[0].length;

    this.playerSpawnPoint.set(trySelectPlayerSpawn());
  }

  /** Activates the current layer, making objects visible and spawns enemies. */
  void activateLayer(LayeredMap mapToActiveFor) {
    enemies = generateEnemies(seed.getRandom(enemyRandomizer), difficultyFactor);

    descendPoints = generateDescentPoints(seed.getRandom(generationRandomizer), mapToActiveFor);

    for (DescendPointEntity descendPoint : descendPoints) {
      descendPoint.getComponent(VisualComponent.class).visible = true;
    }

    layerBodyEntities = LayerBodyFactory.createLayerBodyEntities(this);

    generateStones(seed.getRandom(generationRandomizer));
  }

  /**
   * Clears the layer of all associated entities and objects, destroying them. This is in essence
   * 'unloading' a layer.
   */
  void clearLayer() {
    EntityManager.getInstance().clearSceneEntities();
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
    BulkerNpcFactory standardEnemyFactory = new BulkerNpcFactory(randomNumberGenerator);
    PeeperNpcFactory specialEnemyFactory = new PeeperNpcFactory(randomNumberGenerator);
    int amountOfEnemies = randomNumberGenerator.nextInt(difficultyFactor, difficultyFactor * 2);
    Entity[] enemies = new Entity[amountOfEnemies];
    for (int i = 0; i < amountOfEnemies; i++) {
      Vector2 position =
          tryGetPositionWithSpace(
              ENEMY_SPAWN_ZONE_DIAMETER, ENEMY_MIN_DISTANCE_TO_PLAYER_SPAWN_POINT);
      if (i % 3 == 2) {
        enemies[i] = specialEnemyFactory.createNPC(position);
      } else {
        enemies[i] = standardEnemyFactory.createNPC(position);
      }
    }
    return enemies;
  }

  /**
   * Private generator function for generating all descend points in a layer
   *
   * @param randomPositionGenerator The randomiser that should be used for descend point positions
   *     and amounts.
   * @param map The map the descend points should belong to and reference (for descending in the
   *     map).
   * @return A fixed array of the descend points.
   */
  private DescendPointEntity[] generateDescentPoints(
      Random randomPositionGenerator, LayeredMap map) {
    int amountOfDescendPoints =
        randomPositionGenerator.nextInt(STONE_SPAWN_MIN_COUNT, STONE_SPAWN_MAX_COUNT);
    DescendPointEntity[] descendPoints = new DescendPointEntity[amountOfDescendPoints];
    for (int i = 0; i < amountOfDescendPoints; i++) {
      Vector2 descendPointLocation =
          tryGetPositionWithSpace(
              DESCEND_POINT_SPAWN_ZONE_DIAMETER, DESCEND_POINT_MIN_DISTANCE_TO_PLAYER_SPAWN_POINT);
      descendPoints[i] = DescendPointFactory.createDescendPoint(descendPointLocation, map);
    }
    return descendPoints;
  }

  private void generateStones(Random randomNumberGenerator) {
    int amountOfStones =
        randomNumberGenerator.nextInt(DESCEND_POINT_SPAWN_MIN_COUNT, DESCEND_POINT_SPAWN_MAX_COUNT);
    for (int i = 0; i < amountOfStones; i++) {
      Vector2 stonePosition = tryGetPositionWithSpace(STONE_SPAWN_ZONE_DIAMETER, 0f);
      Rock rock = new Rock();
      dropItemOntoLayer(rock, stonePosition);
    }
  }

  public void dropItemOntoLayer(Item item, Vector2 position) {
    Entity itemEntity = EntityManager.getInstance().createEntity();
    itemEntity.addComponent(new TransformComponent(position));
    itemEntity.addComponent(new VisualComponent(item.getItemEntityVisualType()));
    droppedItems.put(itemEntity, item);
  }

  public Item pickUpItemEntity(Entity entity) {
    Item item = droppedItems.get(entity);
    EntityManager.getInstance().destroyEntity(entity);
    droppedItems.remove(entity);
    return item;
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
   * @param resolutionFactor A floating point scalar multiplier of the resolution of the layer
   *     layout plane.
   * @return A 2-dimensional array of 0 or 1 integers, representing walls or walkable terrain.
   */
  public int[][] getLayerLayout(float resolutionFactor) {
    if (layerLayoutAtScaleMap.containsKey(resolutionFactor)) {
      return layerLayoutAtScaleMap.get(resolutionFactor);
    } else {
      int[][] map =
          LayerGenerator.generateSimplexNoiseMap(
              layoutSeed,
              resolutionFactor,
              MAP_SCALE_FACTOR,
              WALL_CLIPPING_VALUE,
              MAP_DISTANCE_TAPER);
      layerLayoutAtScaleMap.put(resolutionFactor, map);
      return map;
    }
  }

  /**
   * Generate a float scaled representation of the layer layout.
   *
   * @param resolutionFactor A floating point scalar multiplier of the resolution of the layer
   *     layout plane.
   * @return A 2-dimensional array of values between 0 and 1, representing walls or walkable
   *     terrain.
   */
  public float[][] getLayerLayoutFloat(float resolutionFactor) {
    return LayerGenerator.generateSimplexNoiseMapFloat(
        layoutSeed, resolutionFactor, MAP_SCALE_FACTOR, MAP_DISTANCE_TAPER);
  }

  /**
   * Generate a float scaled representation of the layer layout that is fully connected.
   *
   * @param resolutionFactor A floating point scalar multiplier of the resolution of the layer
   *     layout plane.
   * @param clippingValue The clipping point between 0 and 1. Under this value is ground and over it
   *     is wall.
   * @return A 2-dimensional array of values between 0 and 1, representing walls or walkable
   *     terrain.
   */
  public float[][] getConnectedLayerLayoutFloat(float resolutionFactor, double clippingValue) {
    return LayerGenerator.generateConnectedNoiseMapFloat(
        layoutSeed, resolutionFactor, MAP_SCALE_FACTOR, clippingValue, MAP_DISTANCE_TAPER);
  }

  private Vector2 trySelectPlayerSpawn() {
    return tryGetPositionWithSpace(PLAYER_SPAWN_ZONE_DIAMETER, 0f);
  }

  /**
   * Selects a position away from the player by reducing the requirements if none were found.
   *
   * @param zoneDiameter The side length of a square of tiles that need to be free around a selected
   *     position.
   * @param minimumPlayerSpawnPointDistance The minimum distance from the player spawn point.
   * @return The position.
   * @throws RuntimeException If no position was found.
   */
  public Vector2 tryGetPositionWithSpace(int zoneDiameter, float minimumPlayerSpawnPointDistance) {
    var spawnPointAttempt = getPositionWithSpace(zoneDiameter, minimumPlayerSpawnPointDistance);
    if (spawnPointAttempt.isPresent()) {
      return spawnPointAttempt.get();
    }
    spawnPointAttempt = getPositionWithSpace(zoneDiameter, minimumPlayerSpawnPointDistance / 2f);
    if (spawnPointAttempt.isPresent()) {
      return spawnPointAttempt.get();
    }
    return tryGetPositionWithSpace(zoneDiameter);
  }

  /**
   * Gets a position with the given clearance and a minimum distance from the player spawn point
   * reducing the requirements if none were found.
   *
   * @param zoneDiameter The side length of a square of tiles that need to be free around a selected
   *     position.
   * @throws RuntimeException If no position was found.
   */
  public Vector2 tryGetPositionWithSpace(int zoneDiameter) {
    var spawnPointAttempt = getPositionWithSpace(zoneDiameter);
    if (spawnPointAttempt.isPresent()) {
      return spawnPointAttempt.get();
    }
    spawnPointAttempt = getPositionWithSpace(zoneDiameter / 2);
    if (spawnPointAttempt.isPresent()) {
      return spawnPointAttempt.get();
    }
    spawnPointAttempt = getPositionWithSpace(1);
    if (spawnPointAttempt.isPresent()) {
      return spawnPointAttempt.get();
    }
    throw new RuntimeException("Could not find spawn position.");
  }

  /**
   * Gets a position with the given clearance.
   *
   * @param zoneDiameter The side length of a square of tiles that need to be free around a selected
   *     position.
   * @return The position if found, otherwise empty.
   */
  public Optional<Vector2> getPositionWithSpace(int zoneDiameter) {
    return findPositionSatisfying(position -> inBounds(position, zoneDiameter));
  }

  /**
   * Gets a position with the given clearance and a minimum distance from the player spawn point.
   *
   * @param zoneDiameter The side length of a square of tiles that need to be free around a selected
   *     position.
   * @param minimumPlayerSpawnPointDistance The minimum distance from the player spawn point.
   * @return The position if found, otherwise empty.
   */
  public Optional<Vector2> getPositionWithSpace(
      int zoneDiameter, float minimumPlayerSpawnPointDistance) {
    return findPositionSatisfying(position ->
        inBounds(position, zoneDiameter)
            && awayFromPosition(
                position,
                minimumPlayerSpawnPointDistance,
                worldPositionToTilePosition(playerSpawnPoint)));
  }

  public Optional<Vector2> getPositionWithSpaceNearOrigin(
      int zoneDiameter, float maximumDistanceFromOrigin, Vector2 origin) {
    return getPositionWithSpaceNearOrigin(zoneDiameter, maximumDistanceFromOrigin, origin, false);
  }

  public Optional<Vector2> getPositionWithSpaceNearOrigin(
      int zoneDiameter,
      float maximumDistanceFromOrigin,
      Vector2 origin,
      boolean needsLineOfSightToOrigin) {
    return findPositionSatisfying(position ->
        inBounds(position, zoneDiameter)
            && !awayFromPosition(
                position, maximumDistanceFromOrigin, worldPositionToTilePosition(origin))
            && (!needsLineOfSightToOrigin
                || hasLineOfSight(origin, tilePositionToWorldPosition(position))));
  }

  /**
   * Finds a position satisfying the given requirement.
   *
   * @param requirement The position requirement.
   * @return The position if found, otherwise empty.
   */
  private Optional<Vector2> findPositionSatisfying(PositionRequirement requirement) {
    Random positionRandom = seed.getRandom(generationRandomizer);
    Vector2 halfLayerSize = new Vector2(width, height).scl(0.5f);

    Vector2 position;
    int i = 0;
    do {
      position =
          new Vector2(
                  positionRandom.nextInt((int) -halfLayerSize.x, (int) halfLayerSize.x),
                  positionRandom.nextInt((int) -halfLayerSize.y, (int) halfLayerSize.y))
              .add(halfLayerSize);

      i += 1;
      if (i > SPAWN_LOCATION_CHECK_COUNT) {
        return Optional.empty();
      }
    } while (!requirement.valid(position));

    return Optional.of(tilePositionToWorldPosition(position));
  }

  /**
   * If the given position is free within the given zone.
   *
   * @param position The position to check.
   * @param zoneDiameter The side length of a square of tiles that need to be free around the given
   *     position.
   * @return If the position is free.
   */
  public boolean inBounds(Vector2 position, int zoneDiameter) {
    for (int i = (int) position.x - Math.floorDiv(zoneDiameter, 2);
        i <= (int) position.x + Math.floorDiv(zoneDiameter, 2);
        i++) {
      for (int j = (int) position.y - Math.floorDiv(zoneDiameter, 2);
          j <= (int) position.y + Math.floorDiv(zoneDiameter, 2);
          j++) {
        if (i > 0 && i < getLayerLayout().length && j > 0 && j < getLayerLayout()[0].length) {
          if (getLayerLayout()[i][j] == 1) {
            return false;
          }
        }
      }
    }
    return true;
  }

  boolean hasLineOfSight(Vector2 origin, Vector2 destination) {
    origin = worldPositionToTilePosition(origin);
    destination = worldPositionToTilePosition(destination);
    Vector2 directionVector = new Vector2(destination).sub(origin).setLength(1);
    int i = 0;
    for (Vector2 checkPosition = new Vector2(origin);
        !checkPosition.epsilonEquals(destination, 1);
        checkPosition.add(directionVector)) {
      if (getLayerLayout()[(int) checkPosition.x][(int) checkPosition.y] == 1) {
        return false;
      }
      i += 1;
      if (i > 1000) {
        throw new RuntimeException("Too many checks");
      }
    }
    return true;
  }

  /**
   * If the given position is at least the given minimum distance away from other given position
   *
   * @param position The position to check.
   * @param minimumDistance The minimum distance from the player spawn point.
   * @param toPosition The other position.
   * @return If it is far enough away.
   */
  public boolean awayFromPosition(Vector2 position, float minimumDistance, Vector2 toPosition) {
    return new Vector2(position).sub(toPosition).len() >= minimumDistance;
  }

  /**
   * The player spawn point for this layer.
   *
   * @return The spawn position.
   */
  public Vector2 getPlayerSpawnPoint() {
    return new Vector2(playerSpawnPoint);
  }

  /**
   * Converts a position from tile space to world space.
   *
   * @param position The tile space position.
   * @param width The layer map width.
   * @param height The layer map height.
   * @return The world position.
   */
  public static Vector2 tilePositionToWorldPosition(Vector2 position, int width, int height) {
    return new Vector2(position)
        .sub(width / 2f, height / 2f)
        .scl(LayerBodyFactory.layerHitboxBaseScale, -LayerBodyFactory.layerHitboxBaseScale);
  }

  /**
   * Converts a position from tile space to world space.
   *
   * @param position The tile space position.
   * @return The world position.
   */
  public Vector2 tilePositionToWorldPosition(Vector2 position) {
    return tilePositionToWorldPosition(position, width, height);
  }

  /**
   * Converts a world space position to a position aligned to the tile grid.
   *
   * @param position The world space position.
   * @param width The layer map width.
   * @param height The layer map height.
   * @return The tile space position.
   */
  public static Vector2 worldPositionToTilePosition(Vector2 position, int width, int height) {
    return new Vector2(position)
        .scl(1 / LayerBodyFactory.layerHitboxBaseScale, -1 / LayerBodyFactory.layerHitboxBaseScale)
        .add(width / 2f, height / 2f);
  }

  /**
   * Converts a world space position to a position aligned to the tile grid.
   *
   * @param position The world space position.
   * @return The tile space position.
   */
  public Vector2 worldPositionToTilePosition(Vector2 position) {
    return worldPositionToTilePosition(position, width, height);
  }

  /*
   * The functions below are marked as package-local since they should only be
   * referenced to the current layer through the world manager
   */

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

  Set<Entity> getItems() {
    return droppedItems.keySet();
  }

  @FunctionalInterface
  private interface PositionRequirement {
    boolean valid(Vector2 position);
  }
}
