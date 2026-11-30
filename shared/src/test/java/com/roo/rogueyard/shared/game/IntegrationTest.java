package com.roo.rogueyard.shared.game;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * Sets up a integration test environment where every test has access to the
 * entire game model and do not affect each other.
 */
public abstract class IntegrationTest {
    protected static GameModel gameModel;

    @BeforeAll
    static void beforeAll() {
        gameModel = new GameModel();
    }

    @AfterAll
    static void afterAll() {
        GameModel.resetAllManagers();
    }
}
