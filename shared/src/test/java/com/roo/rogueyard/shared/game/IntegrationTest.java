package com.roo.rogueyard.shared.game;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import com.badlogic.gdx.utils.GdxNativesLoader;

/**
 * Sets up a integration test environment where every test has access to the
 * entire game model and do not affect each other.
 */
public abstract class IntegrationTest {
    protected static GameModel gameModel;

    @BeforeAll
    static void beforeAll() {
        GdxNativesLoader.load();
        gameModel = new GameModel();
    }

    @AfterAll
    static void afterAll() {
        gameModel.dispose();
    }
}
