/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.roo.rogueyard.shared.game.PlayerInputMethods;
import com.roo.rogueyard.shared.game.UIModelInputMethods;

/**
 * Processor for the Player class. Used for movement and combat input. Should be lowest in input
 * multiplexer, as user input to player character should take the least precedent.
 */
public class PlayerInputProcessor extends InputAdapter {
  private static final Vector2 leftVector = new Vector2(-1f, 0);
  private static final Vector2 rightVector = new Vector2(1f, 0);
  private static final Vector2 upVector = new Vector2(0, 1f);
  private static final Vector2 downVector = new Vector2(0, -1f);

  private static final int leftKey = Input.Keys.A;
  private static final int rightKey = Input.Keys.D;
  private static final int upKey = Input.Keys.W;
  private static final int downKey = Input.Keys.S;
  private static final int dashKey = Input.Keys.SHIFT_LEFT;
  private static final int actionKey = Input.Keys.E;
  private static final int swapHotbarKey = Input.Keys.TAB;
  private static final int pauseKey = Input.Keys.ESCAPE;

  private final PlayerInputMethods gameModelPlayerInputMethods;
  private final UIModelInputMethods gameModelUIInputMethods;
  private final OrthographicCamera camera;

  private boolean left;
  private boolean right;
  private boolean up;
  private boolean down;

  private Vector3 touchPoint = new Vector3();
  private boolean dragging;

  /**
   * Creates a player input processor.
   *
   * @param gameModelPlayerInputMethods The player input methods of the GameModel.
   * @param camera The game camera.
   */
  public PlayerInputProcessor(
      UIModelInputMethods gameModelUIInputMethods,
      PlayerInputMethods gameModelPlayerInputMethods,
      OrthographicCamera camera) {
    this.gameModelUIInputMethods = gameModelUIInputMethods;
    this.gameModelPlayerInputMethods = gameModelPlayerInputMethods;
    this.camera = camera;
  }

  private void updateInputVector() {
    gameModelPlayerInputMethods.setMovementInput(
        new Vector2()
            .mulAdd(leftVector, left ? 1 : 0)
            .mulAdd(rightVector, right ? 1 : 0)
            .mulAdd(upVector, up ? 1 : 0)
            .mulAdd(downVector, down ? 1 : 0)
            .nor());
  }

  @Override
  public boolean keyDown(int keycode) {
    return switch (keycode) {
      case leftKey -> {
        left = true;
        updateInputVector();
        yield true;
      }
      case rightKey -> {
        right = true;
        updateInputVector();
        yield true;
      }
      case upKey -> {
        up = true;
        updateInputVector();
        yield true;
      }
      case downKey -> {
        down = true;
        updateInputVector();
        yield true;
      }
      case dashKey -> {
        gameModelPlayerInputMethods.dashInput();
        yield true;
      }
      case actionKey -> {
        gameModelPlayerInputMethods.playerActionInput();
        yield true;
      }
      case swapHotbarKey -> {
        gameModelPlayerInputMethods.playerSwapSlotsInput();
        yield true;
      }
      case pauseKey -> {
        gameModelUIInputMethods.changePauseState();
        yield true;
      }
      default -> false;
    };
  }

  @Override
  public boolean keyUp(int keycode) {
    return switch (keycode) {
      case leftKey -> {
        left = false;
        updateInputVector();
        yield true;
      }
      case rightKey -> {
        right = false;
        updateInputVector();
        yield true;
      }
      case upKey -> {
        up = false;
        updateInputVector();
        yield true;
      }
      case downKey -> {
        down = false;
        updateInputVector();
        yield true;
      }
      default -> false;
    };
  }

  @Override
  public boolean mouseMoved(int screenX, int screenY) {
    updatePointerPositionInput(screenX, screenY);
    return false;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    // ignore if its not left mouse button or first touch pointer
    if (button != Input.Buttons.LEFT || pointer > 0) return false;
    updatePointerPositionInput(screenX, screenY);
    dragging = true;
    updatePointerDownInput();
    return true;
  }

  @Override
  public boolean touchDragged(int screenX, int screenY, int pointer) {
    if (!dragging) return false;
    updatePointerPositionInput(screenX, screenY);
    return false;
  }

  @Override
  public boolean touchUp(int screenX, int screenY, int pointer, int button) {
    if (button != Input.Buttons.LEFT || pointer > 0) return false;
    updatePointerPositionInput(screenX, screenY);
    dragging = false;
    updatePointerDownInput();
    return true;
  }

  private void updatePointerPositionInput(int screenX, int screenY) {
    touchPoint.set(screenX, screenY, 0);
    camera.unproject(touchPoint);
    gameModelPlayerInputMethods.setPointerPositionInput(new Vector2(touchPoint.x, touchPoint.y));
  }

  private void updatePointerDownInput() {
    gameModelPlayerInputMethods.setPointerDownInput(dragging);
  }
}
