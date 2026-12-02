package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.roo.rogueyard.GameView;
import com.roo.rogueyard.input.HUDInputProcessor;
import com.roo.rogueyard.input.PlayerInputProcessor;
import com.roo.rogueyard.render.element.elements.HealthBarElement;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.*;

import java.util.function.Consumer;

/**
 * The main screen where the game is played. Acts as the controller part of
 * MVC.
 */
public class GameControllerScreen extends BaseScreen {
    GameModel gameModel;
    GameView gameView;

    public GameControllerScreen(Game game) {
        super(game);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        gameView.resize(width, height);
    }

    @Override
    public void show() {
        gameModel = new GameModel();
        gameView = new GameView();

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(new PlayerInputProcessor(gameModel));
        multiplexer.addProcessor(new HUDInputProcessor(gameView));
        Gdx.input.setInputProcessor(multiplexer);

        gameModel.getExternalEventBus().subscribe(
                CreateVisualEntityEvent.class,
                gameView.createVisualEntityListener);
        gameModel.getExternalEventBus().subscribe(
                DestroyVisualEntityEvent.class,
                gameView.destroyVisualEntityListener);

        gameModel.getExternalEventBus().subscribe(
                TransformPlayerEvent.class,
                gameView.transformPlayerListener);

        gameView.addUiElement(new HealthBarElement(this, new Vector2(64, gameView.camera.viewportHeight - 64)));
    }

    @Override
    public void render(float deltaTime) {
        deltaTime = Math.min(0.06f, Gdx.graphics.getDeltaTime());
        gameModel.update(deltaTime);
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        gameView.render(deltaTime);
    }

    @Override
    public void hide() {
        gameView.dispose();
    }

    public <T extends GameEvent> void subscribeToModelEvent(Class<T> eventType, Consumer<T> listener) {
        gameModel.getExternalEventBus().subscribe(
            eventType, listener
        );
    }
}
