/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

/**
 * Interface representing the 'View' part of MVC, used as instances by the controller. Having
 * separate view classes to handle different parts of render, such as game entities and UI being
 * separate, is good for SoC, readability and maintainability.
 */
public interface View {
  void resize(int width, int height);

  void render(float deltaTime);
}
