/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.Vector3;
import com.roo.rogueyard.render.element.ButtonElement;

public class ButtonInputProcessor extends InputAdapter {
  private final ButtonElement buttonElement;
  private final Camera projectionCamera;

  public ButtonInputProcessor(ButtonElement buttonElement, Camera projectionCamera) {
    this.buttonElement = buttonElement;
    this.projectionCamera = projectionCamera;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    // ignore if its not left mouse button or first touch pointer
    if (button != Input.Buttons.LEFT || pointer > 0) return false;
    Vector3 projectedPosition = projectionCamera.unproject(new Vector3(screenX, screenY, 0));
    System.out.println(
        "Checking button press for "
            + screenX
            + ":"
            + screenY
            + " translated to "
            + projectedPosition
            + " when button is at "
            + this.buttonElement.getHitbox()
            + " which is "
            + this.buttonElement.getHitbox().contains(projectedPosition.x, projectedPosition.y));
    if (this.buttonElement.getHitbox().contains(projectedPosition.x, projectedPosition.y)) {
      return buttonElement.pressed();
    }
    return false;
  }
}
