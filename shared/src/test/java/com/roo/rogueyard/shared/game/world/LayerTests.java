/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.IntegrationTest;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class LayerTests extends IntegrationTest {
  private record LayerSnapshot(int[][] layout, Vector2[] descendPoints, Vector2[] enemies) {}

  @Test
  void testNewLayerHasNoEnemies() {
    PseudoSeed testSeed = new PseudoSeed(new Random().nextInt());
    LayeredMap testMap = new LayeredMap(1, testSeed);
    WalkableLayer testLayer =
        new WalkableLayer(
            testMap, testSeed, 10, testSeed.createNewRandom(), testSeed.createNewRandom());
    assertNull(testLayer.getEnemies());
  }

  @Test
  void testLayerHasDescendPoints() {
    Random random = new Random();
    WorldManager.getInstance().setSeed(new PseudoSeed(random.nextInt()));
    WorldManager.getInstance().generateNewMap();
    WorldManager.getInstance().initializeMap();
    assertNotEquals(0, WorldManager.getInstance().getCurrentLayer().getDescendPoints().length);
  }

  @ParameterizedTest
  @MethodSource("com.roo.rogueyard.shared.StaticMethodSources#randomIntSource")
  void testLayerLayoutDeterminism(int seed) {
    LayerSnapshot[] map1 = generateMapSnapshots(seed, 3);
    LayerSnapshot[] map2 = generateMapSnapshots(seed, 3);

    assertEquals(map1.length, map2.length);

    for (int i = 0; i < map1.length; i++) {
      /* Test layout generation */
      assertArrayEquals(map1[i].layout(), map2[i].layout(), "Layer layout differs at layer " + i);

      assertPositionsMatch(
          map1[i].descendPoints(), map2[i].descendPoints(), "Descend points differ at layer " + i);

      assertPositionsMatch(map1[i].enemies(), map2[i].enemies(), "Enemies differ at layer " + i);
    }
  }

  @Test
  void testPositionConvertionIdentity() {
    PseudoSeed testSeed = new PseudoSeed(new Random().nextInt());
    LayeredMap testMap = new LayeredMap(1, testSeed);
    WalkableLayer testLayer =
        new WalkableLayer(
            testMap, testSeed, 10, testSeed.createNewRandom(), testSeed.createNewRandom());
    var random = new Random();
    var position = new Vector2(random.nextFloat(-1000, 1000), random.nextFloat(-1000, 1000));
    var transformedPosition =
        testLayer.tilePositionToWorldPosition(testLayer.worldPositionToTilePosition(position));

    // The position should remain the same
    assertTrue(new Vector2(position).sub(transformedPosition).len() < 0.1f);
  }

  private LayerSnapshot[] generateMapSnapshots(int seed, int size) {
    LayeredMap map = new LayeredMap(size, new PseudoSeed(seed));
    LayerSnapshot[] snapshots = new LayerSnapshot[size];

    try {
      for (int i = 0; i < size; i++) {
        map.getCurrentLayer().activateLayer(map);

        snapshots[i] =
            new LayerSnapshot(
                map.getCurrentLayer().getLayerLayout(),
                getPositions(map.getCurrentLayer().getDescendPoints()),
                getPositions(map.getCurrentLayer().getEnemies()));

        if (i < size - 1) {
          map.descendLayer();
        }
      }
    } finally {
      map.getCurrentLayer().clearLayer();
    }

    return snapshots;
  }

  /** Extracts independent position copies from an array of entities. */
  private Vector2[] getPositions(Entity[] entities) {
    Vector2[] positions = new Vector2[entities.length];

    for (int i = 0; i < entities.length; i++) {
      TransformComponent transform = entities[i].getComponent(TransformComponent.class);

      positions[i] = new Vector2(transform.position);
    }

    return positions;
  }

  /** Compares two arrays of positions using LibGDX's epsilon comparison. */
  private void assertPositionsMatch(Vector2[] first, Vector2[] second, String message) {

    assertEquals(first.length, second.length, message + ": different entity counts");

    for (int i = 0; i < first.length; i++) {
      assertTrue(
          first[i].epsilonEquals(second[i]),
          message
              + ": position mismatch at index "
              + i
              + " (expected "
              + first[i]
              + ", got "
              + second[i]
              + ")");
    }
  }
}
