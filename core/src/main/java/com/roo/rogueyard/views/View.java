/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

/**
 * Interface representing the 'View' part of MVC, used as instances by the controller. Having
 * separate view classes to handle different parts of render, such as game entities and UI being
 * separate, is good for SoC, readability and maintainability.
 */
public interface View {
  /**
   * Called when the window is resized.
   *
   * @param width The new window width.
   * @param height The new window height.
   */
  void resize(int width, int height);

  /**
   * Called when the view should be rendered.
   *
   * @param deltaTime The time since the previous render.
   */
  void render(float deltaTime);
}
