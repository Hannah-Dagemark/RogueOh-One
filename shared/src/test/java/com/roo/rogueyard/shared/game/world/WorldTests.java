package com.roo.rogueyard.shared.game.world;

import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class WorldTests {

    @BeforeEach
    void setUpEach() {
        Random random = new Random();
        WorldManager.getInstance().setSeed(new PseudoSeed(random.nextInt()));
        WorldManager.getInstance().generateNewMap();
        WorldManager.getInstance().initializeMap();
    }

    @Test
    void testLayerBounds() {
        int size = WorldManager.getInstance().getCurrentMapSize();
        for (int i = 0; i <= size+1; i++) {
            WorldManager.getInstance().currentMap().descendLayer();
            int position = WorldManager.getInstance().currentMap().getCurrentLayerPosition();
            assertTrue(position <= size);
        }
        assertEquals(1, WorldManager.getInstance().currentMap().getCurrentLayerPosition());
        assertTrue(WorldManager.getInstance().getCurrentMapSize() > size);
    }

    @ParameterizedTest
    @MethodSource("com.roo.rogueyard.shared.StaticMethodSources#randomIntSource")
    void testMapDeterminism(int seed) {
        WorldManager.getInstance().setSeed(new PseudoSeed(seed));
        WorldManager.getInstance().generateNewMap();
        WorldManager.getInstance().initializeMap();
        LayeredMap mapCopy = WorldManager.getInstance().currentMap();

        WorldManager.getInstance().setSeed(new PseudoSeed(seed));
        WorldManager.getInstance().generateNewMap();
        WorldManager.getInstance().initializeMap();

        for (int i = 0; i <= WorldManager.getInstance().getCurrentMapSize(); i++){
            assertEquals(mapCopy, WorldManager.getInstance().currentMap());
            mapCopy.descendLayer();
            WorldManager.getInstance().currentMap().descendLayer();
        }
    }

    @ParameterizedTest
    @MethodSource("com.roo.rogueyard.shared.StaticMethodSources#twinRandomIntSource")
    void testMapRandomness(int seed1, int seed2) {
        WorldManager.getInstance().setSeed(new PseudoSeed(seed1));
        WorldManager.getInstance().generateNewMap();
        WorldManager.getInstance().initializeMap();
        LayeredMap seed1Map = WorldManager.getInstance().currentMap();

        WorldManager.getInstance().setSeed(new PseudoSeed(seed2));
        WorldManager.getInstance().generateNewMap();
        WorldManager.getInstance().initializeMap();
        LayeredMap seed2Map = WorldManager.getInstance().currentMap();
        if (seed1 != seed2) {
            assertNotEquals(seed1Map, seed2Map);
        }
    }
}
