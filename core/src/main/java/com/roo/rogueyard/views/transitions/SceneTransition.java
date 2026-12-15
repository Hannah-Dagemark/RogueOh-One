/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views.transitions;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Represents a scene transition. */
public interface SceneTransition {
  /**
   * Starts a the transition displaying the given layer number.
   *
   * @param layer The layer number.
   */
  void start(int layer);

  /** If the animation has reached halfway or more. */
  boolean halfway();

  /** If the animation has just ended. */
  boolean ended();

  /** If the animation is in progress. */
  boolean inProgress();

  /**
   * Set the progress of the transition.
   *
   * @param t The progress from 0 to 1.
   */
  void setProgress(float t);

  /**
   * Draw the transition.
   *
   * @param batch The sprite batch to draw to.
   * @param deltaTime The delta time since the previous call to draw this.
   */
  public void draw(SpriteBatch batch, float deltaTime);
}
