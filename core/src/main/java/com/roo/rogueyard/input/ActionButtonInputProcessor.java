package com.roo.rogueyard.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.Vector3;
import com.roo.rogueyard.render.element.elements.ActionButtonElement;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class ActionButtonInputProcessor extends InputAdapter {
  private final ActionButtonElement actionButton;
  private final Camera projectionCamera;

  public ActionButtonInputProcessor(ActionButtonElement actionButtonElement, Camera projectionCamera) {
    this.actionButton = actionButtonElement;
    this.projectionCamera = projectionCamera;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    // ignore if its not left mouse button or first touch pointer
    if (button != Input.Buttons.LEFT || pointer > 0) return false;
    System.out.println("Checking button press for " + screenX + ":" + screenY + " translated to " + projectionCamera.unproject(new Vector3( screenX, screenY, 0)) + " when button is at " + this.actionButton.getHitbox() + " which is " + this.actionButton.getHitbox().contains(screenX, screenY));
    Vector3 projectedPosition = projectionCamera.unproject(new Vector3(screenX, screenY, 0));
    if ( this.actionButton.getHitbox().contains(projectedPosition.x, projectedPosition.y) ) {
     return actionButton.pressed();
    }
    return false;
    }
}
