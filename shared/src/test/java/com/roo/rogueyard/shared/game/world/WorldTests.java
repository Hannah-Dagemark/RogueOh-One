package com.roo.rogueyard.shared.game.world;

import com.roo.rogueyard.shared.engine.ecs.ComponentManager;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.HealthSystem;
import com.roo.rogueyard.shared.game.npc.ecs.HuntBehaviourSystem;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourSystem;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.physics.VelocityFactorSystem;
import com.roo.rogueyard.shared.game.physics.VelocitySystem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class WorldTests {

    @BeforeAll
    static void setupAll() {
        ComponentManager.getInstance().registerComponent(TransformComponent.class);
        new HealthSystem();
        new TrackingBehaviourSystem();
        new HuntBehaviourSystem();
        new VelocitySystem();
        new VelocityFactorSystem();
    }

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
        for (int i = 0; i <= size; i++) {
            WorldManager.getInstance().getCurrentMap().descendLayer();
            int position = WorldManager.getInstance().getCurrentMap().getCurrentLayerPosition();
            assertTrue(position <= size);
        }
        assertEquals(1, WorldManager.getInstance().getCurrentMap().getCurrentLayerPosition());
        assertTrue(WorldManager.getInstance().getCurrentMapSize() > size);
    }
}
