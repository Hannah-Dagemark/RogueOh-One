/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.input;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.views.UIView;

public class HUDInputProcessor extends InputAdapter {
  private final UIView uiView;

  public HUDInputProcessor(UIView uiView) {
    this.uiView = uiView;
  }

  @Override
  public boolean mouseMoved(int screenX, int screenY) {
    GameRenderableElement hoveredElement =
        uiView.findElementAtLocation(new Vector2(screenX, screenY));
    if (hoveredElement != null) {
      this.uiView.addUiElementHover(hoveredElement);
      return true;
    }
    return false;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    return false;
  }
}
