/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
    LayeredMap testMap1 = new LayeredMap(3, new PseudoSeed(seed));
    LayeredMap testMap2 = new LayeredMap(3, new PseudoSeed(seed));
    testMap1.getCurrentLayer().activateLayer(testMap1);
    testMap2.getCurrentLayer().activateLayer(testMap2);
    for (int i = 0; i < 2; i++) {
      /* Test layout generation */
      assertArrayEquals(
          testMap1.getCurrentLayer().getLayerLayout(), testMap2.getCurrentLayer().getLayerLayout());

      /* Test enemy generation */
      assertTrue(
          positionableEntityArraysMatch(
              testMap1.getCurrentLayer().getEnemies(), testMap2.getCurrentLayer().getEnemies()));

      /* Test descend point generation */
      assertTrue(
          positionableEntityArraysMatch(
              testMap1.getCurrentLayer().getDescendPoints(),
              testMap2.getCurrentLayer().getDescendPoints()));

      testMap1.descendLayer();
      testMap2.descendLayer();
    }

    testMap1.getCurrentLayer().clearLayer();
    testMap2.getCurrentLayer().clearLayer();
  }

  private boolean positionableEntityArraysMatch(Entity[] entityArrOne, Entity[] entityArrTwo) {
    if (entityArrOne.length != entityArrTwo.length) {
      return false;
    }

    for (int i = 0; i <= entityArrOne.length - 1; i++) {
      Vector2 firstEntityPosition = entityArrOne[i].getComponent(TransformComponent.class).position;
      Vector2 secondEntityPosition =
          entityArrOne[i].getComponent(TransformComponent.class).position;
      if (!firstEntityPosition.epsilonEquals(secondEntityPosition)) {
        return false;
      }
    }

    return true;
  }
}
