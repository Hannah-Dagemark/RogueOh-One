/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.engine.utils.seed.RandomRef;

/** Holds the information for a playable map, consisting of layers. */
public class LayeredMap {
  private final WalkableLayer[] layers;
  private final int finalPosition;
  private final RandomRef enemyRandomizer;
  private final RandomRef generationRandomizer;
  private final RandomRef difficultyRandomizer;

  private int currentLayerPosition;

  /**
   * Create a new LayeredMap with 'size' layers based on the given seed. This
   * process is
   * seed-deterministic.
   *
   * @param size The desired size of the map, where size is the amount of layers.
   * @param seed The seed instance which should be used to generate the map,
   *             layers, and data
   *             therein.
   */
  public LayeredMap(int size, PseudoSeed seed) {
    this.enemyRandomizer = seed.createNewRandom();
    this.generationRandomizer = seed.createNewRandom();
    this.difficultyRandomizer = seed.createNewRandom();
    this.layers = generateLayers(size, seed);
    this.finalPosition = size - 1;
    this.currentLayerPosition = 0;
  }

  /**
   * Descend to the next layer in the map layers, clearing the current ( now
   * previous ) layer. If
   * there is no next layer, it instead triggers 'new game plus'
   */
  public void descendLayer() {
    if (this.currentLayerPosition != this.finalPosition) {
      getCurrentLayer().clearLayer();
      EntityManager.getInstance().cleanUpEntities();
      this.layers[currentLayerPosition] = null;
      this.currentLayerPosition++;
      getCurrentLayer().activateLayer(this);
    } else {
      WorldManager.getInstance().newGamePlus();
    }
  }

  /**
   * Get the current active layer
   *
   * @return the current active WalkableLayer instance
   */
  WalkableLayer getCurrentLayer() {
    return this.layers[currentLayerPosition];
  }

  /**
   * Get the current layer number
   *
   * @return vertical position from top downwards of current layer
   */
  int getCurrentLayerPosition() {
    return this.currentLayerPosition;
  }

  /**
   * Private layer generator function
   *
   * @param size the desired amount of layers to be generated
   * @param seed the seed to be used for generating the layers and in their subsequent
   *     randomiser-dependent functionalities
   * @return a fixed array of generated layer instances
   */
  private WalkableLayer[] generateLayers(int size, PseudoSeed seed) {
    WalkableLayer[] layerArray = new WalkableLayer[size];

    for (int i = 0; i < size; i++) {
      int difficultySpread =
          Math.max(
              seed.getRandom(this.difficultyRandomizer).nextInt(-1, Math.ceilDiv(i * i, 3)), 2);
      layerArray[i] =
          new WalkableLayer(
              this, seed, difficultySpread + i, this.generationRandomizer, this.enemyRandomizer);
    }

    return layerArray;
  }
}
