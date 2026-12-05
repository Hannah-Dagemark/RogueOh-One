/* (C)2026 */
package com.roo.rogueyard.shared.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.GdxNativesLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * Sets up a integration test environment where every test has access to the entire game model and
 * do not affect each other.
 */
public abstract class IntegrationTest {
  protected static GameModel gameModel;

  // TODO: Sync scale values with controller.
  /** The isovalue used for marching squares and clipping the map. */
  private static final float isovalue = 0.25f;

  /** The additive scale for the layer sprite. */
  private static final float layerSpriteScale = 1f;

  /** The resolution multiplier for the layer layout used for generating the layer sprite. */
  private static final float layerSpriteResolutionFactor = 0.5f;

  /** The resolution multiplier for the layer layout used for generating the layer hitboxes. */
  private static final float layerHitboxResolutionFactor = 1 / 4f;

  /** The scale multiplier for all positions in the layer hitboxes. */
  private static final float layerHitboxScale =
    layerSpriteScale * layerSpriteResolutionFactor / layerHitboxResolutionFactor;

  @BeforeAll
  static void beforeAll() {
    GdxNativesLoader.load();
    gameModel =
      new GameModel(
        layerHitboxResolutionFactor, layerSpriteResolutionFactor, layerHitboxScale, isovalue);
  }

  @AfterAll
  static void afterAll() {
    gameModel.dispose();
  }
}
