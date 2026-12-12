/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game;

import com.badlogic.gdx.utils.GdxNativesLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * Sets up a integration test environment where every test has access to the entire game model and
 * do not affect each other.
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
