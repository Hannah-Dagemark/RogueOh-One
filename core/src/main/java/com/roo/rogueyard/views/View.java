/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views;

public interface View {
  void resize(int width, int height);

  void render(float deltaTime);
}
