package com.roo.rogueyard.shared.game.world;

import com.roo.rogueyard.shared.engine.HasStaticState;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.CreateVisualMapEvent;
import com.roo.rogueyard.shared.game.world.entities.DescendPointEntity;

/**
 * The Manager which handles the playable world. This is the main interface to
 * use when referencing the current
 * world state, including current layer and enemies.
 */
public final class WorldManager implements HasStaticState {
    private static WorldManager instance = new WorldManager();

    private WorldManager() {
    }

    private PseudoSeed seed;
    private LayeredMap currentMap;
    private int currentMapSize = 30;

    /**
     * Returns the singleton instance of this class.
     */
    public static WorldManager getInstance() {
        return instance;
    }

    @Override
    public void reset() {
        instance = new WorldManager();
    }

    /**
     * Set a new seed instance for the World Manager to use when generating the
     * world and entities within it
     *
     * @param newSeed PseudoSeed instance to use for Randomisers.
     */
    public void setSeed(PseudoSeed newSeed) {
        seed = newSeed;
    }

    /**
     * Generate a new map based on the current seed
     */
    public void generateNewMap() {
        currentMap = new LayeredMap(currentMapSize, seed);
    }

    /**
     * Initialise the currently generated map
     */
    public void initializeMap() {
        currentMap.getCurrentLayer().activateLayer();
    }

    /**
     * Clear current map, and generate a new one with increased layer amount
     */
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

    public void sendMap(CompositeEventBus eventBus) {
        int[][] mapToSend = WorldManager.getInstance().getCurrentLayer().getLayerLayout(5);
        eventBus.external
                .publish(new CreateVisualMapEvent(mapToSend));
    }
}
