/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.views.transitions.SceneTransition;
import com.roo.rogueyard.views.transitions.SceneTransitionFactory;

public class SceneTransitionView implements View {
  private final SpriteBatch batch;
  private final Viewport viewport;
  private SceneTransition transition;

  public SceneTransitionView() {
    batch = new SpriteBatch();

    viewport = new ScreenViewport();
    viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

    transition = SceneTransitionFactory.arrow();
  }

  /**
   * Starts a descend transition displaying the given layer number.
   *
   * @param layer The layer number.
   */
  public void startDescend(int layer) {
    transition.start(layer);
  }

  /** If the animation has reached halfway or more. */
  public boolean halfway() {
    return transition.halfway();
  }

  /**
   * Set the progress of the transition.
   *
   * @param t The progress from 0 to 1.
   */
  public void setProgress(float t) {
    transition.setProgress(t);
  }

  @Override
  public void resize(int width, int height) {
    if (!transition.inProgress()) {
      transition = SceneTransitionFactory.arrow();
    }
  }

  @Override
  public void render(float deltaTime) {
    viewport.apply();

    batch.setProjectionMatrix(viewport.getCamera().combined);

    batch.begin();
    transition.draw(batch, deltaTime);
    batch.end();
  }
}
