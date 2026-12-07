/* (C)2026 */
package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.input.MenuInputProcessor;
import com.roo.rogueyard.render.element.elements.TextInputElement;

import java.util.HashMap;
import java.util.Map;

/** The main menu screen. */
public class MainMenuScreen extends BaseScreen {
  TextureRegion title;
  SpriteBatch batch;
  TextInputElement inputElement = new TextInputElement(new Vector2(500, 200));
  Map<String, String> inputMap = new HashMap<>();

  BitmapFont testFont;

  public MainMenuScreen(Game game) {
    super(game);
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(new MenuInputProcessor(this));
    Gdx.input.setInputProcessor(multiplexer);
  }

  public boolean keyTyped(char keyTyped) {
    inputElement.addToString(keyTyped);
    return true;
  }

  @Override
  public void show() {
    title = new Sprite(Assets.getTexture("logo.png"));

    testFont = Assets.getFont("inter.ttf", Assets.FontSize.BIG);

    batch = new SpriteBatch();
    batch.getProjectionMatrix().setToOrtho2D(0, 0, 1920, 1080);
  }

  @Override
  public void render(float deltaTime) {
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    batch.begin();
    batch.draw(title, 100, 0, 1400, 1000);

    testFont.setColor(0.3f, 0.2f, 1, 1);
    testFont.getData().setScale(1, 1);
    testFont.draw(batch, "WELCOME TO ROGUEYARD!!!", 400, 400);

    inputElement.draw(batch);

    batch.end();
  }

  @Override
  public void hide() {
    // TODO: Add back
    // batch.dispose();
  }
}
