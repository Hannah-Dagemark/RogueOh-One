/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game;

import com.badlogic.gdx.math.Vector2;

public interface PlayerInputMethods {
  void setPointerPositionInput(Vector2 pointerPositionInput);

  void setPointerDownInput(boolean setPointerDownInput);

  void setMovementInput(Vector2 movementInput);

  void dashInput();

  void playerActionInput();

  void playerSwapSlotsInput();
}
