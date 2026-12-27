/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.HasStaticState;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;
import java.util.Set;

/**
 * The Manager which handles the playable world. This is the main interface to use when referencing
 * the current world state, including current layer and enemies.
 */
public final class WorldManager implements HasStaticState {
  private static WorldManager instance = new WorldManager();

  private static final int DEFAULT_MAP_STARTING_SIZE = 30;

  private PseudoSeed seed;
  private LayeredMap currentMap;
  private int currentMapSize = DEFAULT_MAP_STARTING_SIZE;

  private WorldManager() {}

  /** Returns the singleton instance of this class. */
  public static WorldManager getInstance() {
    return instance;
  }

  @Override
  public void reset() {
    instance = new WorldManager();
  }

  /**
   * Set a new seed instance for the World Manager to use when generating the world and entities
   * within it
   *
   * @param newSeed PseudoSeed instance to use for Randomisers.
   */
  public void setSeed(PseudoSeed newSeed) {
    seed = newSeed;
  }

  /** Generate a new map based on the current seed */
  public void generateNewMap() {
    currentMap = new LayeredMap(currentMapSize, seed);
  }

  /** Initialise the currently generated map */
  public void initializeMap() {
    try {
      currentMap.getCurrentLayer().activateLayer(currentMap);
    } catch (RuntimeException e) {
      System.out.println("WARNING: First layer failed to generate");
      // Descend again if the layer fails to generate
      currentMap.descendLayer();
    }
  }

  /** Clear current map, and generate a new one with increased layer amount */
  public void newGamePlus() {
    currentMapSize += 20;
    currentMap.getCurrentLayer().clearLayer();
    generateNewMap();
    initializeMap();
  }

  /**
   * Get the current layer the player is on
   *
   * @return current active layer
   */
  public WalkableLayer getCurrentLayer() {
    return currentMap.getCurrentLayer();
  }

  /**
   * Get the number of the current layer the player is on
   *
   * @return number of current active layer vertically from the top downwards
   */
  public int getCurrentLayerNumber() {
    return currentMap.getCurrentLayerPosition();
  }

  public boolean hasLineOfSightInCurrentLayer(Vector2 origin, Vector2 destination) {
    return currentMap.getCurrentLayer().hasLineOfSight(origin, destination);
  }

  /**
   * Get the enemies present on the current layer
   *
   * @return list containing enemy Entities on current layer
   */
  public Entity[] getCurrentLayerEnemies() {
    return currentMap.getCurrentLayer().getEnemies();
  }

  /**
   * Get the descend points on the current layer
   *
   * @return list containing descend points on current layer
   */
  public DescendPointEntity[] getCurrentLayerDescendPoints() {
    return currentMap.getCurrentLayer().getDescendPoints();
  }

  /**
   * Get the current active map
   *
   * @return LayeredMap instance of the current map
   */
  public LayeredMap getCurrentMap() {
    return currentMap;
  }

  /**
   * Get the size ( number of layers ) of the current active map
   *
   * @return size of the current active map
   */
  public int getCurrentMapSize() {
    return currentMapSize;
  }

  public Set<Entity> getCurrentDroppedItems() {
    return currentMap.getCurrentLayer().getItems();
  }
}
