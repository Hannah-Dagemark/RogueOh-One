package com.roo.rogueyard;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.item.items.Rock;

/**
 * Processor for the Player class. Used for movement and combat input. Should
 * be lowest in input multiplexor, as user input to player character should
 * take the least precedent.
 */
public class PlayerInputProcessor extends InputAdapter {
    private static final Vector2 leftVector = new Vector2(-1f, 0);
    private static final Vector2 rightVector = new Vector2(1f, 0);
    private static final Vector2 upVector = new Vector2(0, 1f);
    private static final Vector2 downVector = new Vector2(0, -1f);

    private final GameModel gameModel;

    private boolean left;
    private boolean right;
    private boolean up;
    private boolean down;

    public PlayerInputProcessor(GameModel gameModel) {
        this.gameModel = gameModel;
    }

    private void updateInputVector() {
        gameModel.setMovementInput(new Vector2()
                .mulAdd(leftVector, left ? 1 : 0)
                .mulAdd(rightVector, right ? 1 : 0)
                .mulAdd(upVector, up ? 1 : 0)
                .mulAdd(downVector, down ? 1 : 0)
                .nor());
    }

    @Override
    public boolean keyDown(int keycode) {
        return switch (keycode) {
            case Input.Keys.LEFT -> {
                left = true;
                updateInputVector();
                yield true;
            }
            case Input.Keys.RIGHT -> {
                right = true;
                updateInputVector();
                yield true;
            }
            case Input.Keys.UP -> {
                up = true;
                updateInputVector();
                yield true;
            }
            case Input.Keys.DOWN -> {
                down = true;
                updateInputVector();
                yield true;
            }
            case Input.Keys.SHIFT_LEFT -> {
                gameModel.setSprintInput(true);
                yield true;
            }
            case Input.Keys.H -> {
                gameModel.hurtPlayer();
                yield true;
            }
            case Input.Keys.R -> {
                gameModel.grantPlayer(new Rock());
                yield true;
            }
            case Input.Keys.ENTER -> {
                gameModel.descendInput();
                yield true;
            }
            default -> false;
        };
    }

    @Override
    public boolean keyUp(int keycode) {
        return switch (keycode) {
            case Input.Keys.LEFT -> {
                left = false;
                updateInputVector();
                yield true;
            }
            case Input.Keys.RIGHT -> {
                right = false;
                updateInputVector();
                yield true;
            }
            case Input.Keys.UP -> {
                up = false;
                updateInputVector();
                yield true;
            }
            case Input.Keys.DOWN -> {
                down = false;
                updateInputVector();
                yield true;
            }
            case Input.Keys.SHIFT_LEFT -> {
                gameModel.setSprintInput(false);
                yield true;
            }
            default -> false;
        };
    }
}
