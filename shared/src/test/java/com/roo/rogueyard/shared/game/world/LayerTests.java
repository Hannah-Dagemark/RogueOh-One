package com.roo.rogueyard.shared.game.world;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ComponentManager;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.HealthSystem;
import com.roo.rogueyard.shared.game.ResistanceSystem;
import com.roo.rogueyard.shared.game.VisualSystem;
import com.roo.rogueyard.shared.game.npc.ecs.HuntBehaviourSystem;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourSystem;
import com.roo.rogueyard.shared.game.physics.PhysicsSystem;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.physics.VelocityFactorSystem;
import com.roo.rogueyard.shared.game.physics.VelocitySystem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class LayerTests {
    @BeforeAll
    static void setupAll() {
        ComponentManager.getInstance().registerComponent(TransformComponent.class);
        new HealthSystem();
        new TrackingBehaviourSystem();
        new HuntBehaviourSystem();
        new VelocitySystem();
        new VelocityFactorSystem();
    }

    @Test
    void testNewLayerHasNoEnemies() {
        PseudoSeed testSeed = new PseudoSeed(new Random().nextInt());
        LayeredMap testMap = new LayeredMap(1, testSeed);
        WalkableLayer testLayer = new WalkableLayer(testMap, testSeed, 10, testSeed.createNewRandom(), testSeed.createNewRandom());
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
        LayeredMap testMap1 = new LayeredMap(5, new PseudoSeed(seed));
        LayeredMap testMap2 = new LayeredMap(5, new PseudoSeed(seed));
        testMap1.getCurrentLayer().activateLayer();
        testMap2.getCurrentLayer().activateLayer();
        for (int i = 0; i < 5; i++) {
            /* Test layout generation */
            assertArrayEquals(testMap1.getCurrentLayer().getLayerLayout(), testMap2.getCurrentLayer().getLayerLayout());

            /* Test enemy generation */
            assertTrue(positionableEntityArraysMatch(testMap1.getCurrentLayer().getEnemies(), testMap2.getCurrentLayer().getEnemies()));

            /* Test descend point generation */
            assertTrue(positionableEntityArraysMatch(testMap1.getCurrentLayer().getDescendPoints(), testMap2.getCurrentLayer().getDescendPoints()));

            testMap1.descendLayer();
            testMap2.descendLayer();
        }
    }

    private boolean positionableEntityArraysMatch(Entity[] entityArrOne, Entity[] entityArrTwo) {
        if (entityArrOne.length == entityArrTwo.length) {
            for (int i = 0; i <= entityArrOne.length-1; i++) {
                Vector2 firstEntityPosition = entityArrOne[i].getComponent(TransformComponent.class).position;
                Vector2 secondEntityPosition = entityArrOne[i].getComponent(TransformComponent.class).position;
                if (!firstEntityPosition.epsilonEquals(secondEntityPosition)) {
                    return false;
                }
            }
            return true;
        } else {
            return false;
        }
    }

}
