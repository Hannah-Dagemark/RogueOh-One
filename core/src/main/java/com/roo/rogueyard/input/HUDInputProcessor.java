/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.input;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.GameView;
import com.roo.rogueyard.render.element.GameRenderableElement;

public class HUDInputProcessor extends InputAdapter {
  private final GameView gameView;

  public HUDInputProcessor(GameView gameView) {
    this.gameView = gameView;
  }

  @Override
  public boolean mouseMoved(int screenX, int screenY) {
    GameRenderableElement hoveredElement =
        gameView.findElementAtLocation(new Vector2(screenX, screenY));
    if (hoveredElement != null) {
      this.gameView.addUiElementHover(hoveredElement);
      return true;
    }
    return false;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    return false;
  }
}
