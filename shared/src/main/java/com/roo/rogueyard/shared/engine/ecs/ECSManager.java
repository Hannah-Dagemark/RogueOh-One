package com.roo.rogueyard.shared.engine.ecs;

import com.roo.rogueyard.shared.engine.HasStaticState;

/**
 * Handles updating the entire ECS system and time.
 */
public final class ECSManager implements HasStaticState {
    private static ECSManager instance = new ECSManager();

    private float deltaTime = 0;
    private float elapsedTime = 0;

    private ECSManager() {
    }

    /**
     * Returns the singleton instance of this class.
     */
    public static ECSManager getInstance() {
        return instance;
    }

    @Override
    public void reset() {
        instance = new ECSManager();
    }

    /**
     * Returns the deltaTime of the latest update.
     */
    public float getDeltaTime() {
        return deltaTime;
    }

    /**
     * Returns the elapsed time of the latest update.
     */
    public float getElapsedTime() {
        return elapsedTime;
    }

    public void update(float deltaTime) {
        this.deltaTime = deltaTime;
        elapsedTime += deltaTime;

        SystemManager.getInstance().update();

        EntityManager.getInstance().cleanUpEntities();
    }
}
