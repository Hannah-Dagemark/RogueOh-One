package com.roo.rogueyard.shared.game.world;

import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.engine.utils.seed.RandomRef;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

import static com.roo.rogueyard.shared.game.world.WorldManager.getInstance;

public class LayerTests {

    @Test
    void testNewLayerHasNoEnemies() {
        PseudoSeed testSeed = new PseudoSeed(new Random().nextInt());
        LayeredMap testMap = new LayeredMap(1, testSeed);
        WalkableLayer testLayer = new WalkableLayer(testMap, testSeed, 10, testSeed.createNewRandom(), testSeed.createNewRandom());
        assertEquals(0, testLayer.getEnemies().length);
    }

    @Test
    void testLayerHasDescendPoints() {
        Random random = new Random();
        WorldManager.getInstance().setSeed(new PseudoSeed(random.nextInt()));
        WorldManager.getInstance().generateNewMap();
        WorldManager.getInstance().initializeMap();
        assertNotEquals(0, WorldManager.getInstance().currentLayer().getDescendPoints().length);
    }

    @ParameterizedTest
    @MethodSource("com.roo.rogueyard.shared.StaticMethodSources#randomIntSource")
    void testLayerLayoutDeterminism(int seed) {
        PseudoSeed testSeed = new PseudoSeed(seed);
        int size = testSeed.getMiscRandom().nextInt(100);
        LayeredMap testMap1 = new LayeredMap(size, testSeed);
        LayeredMap testMap2 = new LayeredMap(size, testSeed);
        for (int i = 0; i < size; i++) {
            /* Test layout generation */
            assertEquals(testMap1.getCurrentLayer().getLayerLayout(), testMap2.getCurrentLayer().getLayerLayout());

            /* Test enemy generation */
            assertEquals(testMap1.getCurrentLayer().getEnemies(), testMap2.getCurrentLayer().getEnemies());

            /* Test descend point generation */
            assertEquals(testMap1.getCurrentLayer().getDescendPoints(), testMap2.getCurrentLayer().getDescendPoints());

            testMap1.descendLayer();
            testMap2.descendLayer();
        }
    }

}
