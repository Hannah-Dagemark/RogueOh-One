/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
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
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.input.MenuInputProcessor;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.render.element.elements.ActionButtonElement;
import com.roo.rogueyard.render.element.elements.HealthBarElement;
import com.roo.rogueyard.render.element.elements.SelectButtonElement;
import com.roo.rogueyard.render.element.elements.TextInputElement;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The main menu screen. */
public class MainMenuScreen extends BaseScreen {
  TextureRegion title;
  SpriteBatch batch;
  TextInputElement seedInputElement = new TextInputElement(new Vector2(Gdx.graphics.getWidth()/2, Gdx.graphics.getHeight()/2));
  List<GameRenderableElement> inputElements = new ArrayList<>();
  TextInputElement selectedTextInputElement;
  ActionButtonElement startButtonElement;
  SelectButtonElement devModeButtonElement;
  private Viewport menuViewport;

  BitmapFont testFont;

  public MainMenuScreen(Game game) {
    super(game);
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(new MenuInputProcessor(this));
    Gdx.input.setInputProcessor(multiplexer);
    inputElements.add(seedInputElement);
  }

  public boolean keyTyped(char keyTyped) {
    if (selectedTextInputElement != null) {
      selectedTextInputElement.addToString(keyTyped);
    }
    return true;
  }

  public boolean mouseClick(int xPosition, int yPosition) {
    if (selectedTextInputElement != null) {
      Vector3 projectedLocation = menuViewport.getCamera().unproject(new Vector3(xPosition, yPosition, 0));
      if (selectedTextInputElement.getHitbox().contains(projectedLocation.x, projectedLocation.y)) {
        System.out.println("Keeping text element");
        return true;
      } else {
        selectedTextInputElement = null;
      }
    }
    for ( GameRenderableElement element : inputElements) {
      Vector3 projectedLocation = menuViewport.getCamera().unproject(new Vector3(xPosition, yPosition, 0));
      if (element.getHitbox().contains(projectedLocation.x, projectedLocation.y)) {
        if (element.getClass() == TextInputElement.class) {
          System.out.println("Setting text element");
          selectedTextInputElement = (TextInputElement) element;
          return true;
        } else {
          return false;
        }
      }
    }
    return false;
  }

  @Override
  public void show() {
    title = new Sprite(Assets.getTexture("logo.png"));

    testFont = Assets.getFont("inter.ttf", Assets.FontSize.BIG);

    batch = new SpriteBatch();

    menuViewport = new ScreenViewport();
    menuViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    Supplier<Boolean> startButtonPressed = this::startGame;
    TextureRegion[][] devButtonSpriteSheet =
      TextureRegion.split(Assets.getTexture("element/dev-button.png"), 64, 32);
    devModeButtonElement = new SelectButtonElement(devButtonSpriteSheet[0][0], devButtonSpriteSheet[1][0], new Vector2(Gdx.graphics.getWidth()/4, Gdx.graphics.getHeight()/4), menuViewport.getCamera());
    startButtonElement = new ActionButtonElement( Assets.getTexture("element/start-button.png"), new Vector2(Gdx.graphics.getWidth()/4*3, Gdx.graphics.getHeight()/4), startButtonPressed, menuViewport.getCamera());
  }

  public void resize(int width, int height) {
    menuViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    menuViewport.getCamera().update();
    batch.setProjectionMatrix(menuViewport.getCamera().combined);
  }

  @Override
  public void render(float deltaTime) {
    menuViewport.apply();
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    batch.begin();
    batch.draw(title, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

    testFont.setColor(0.3f, 0.2f, 1, 1);
    testFont.getData().setScale(1, 1);
    testFont.draw(batch, "Welcome to ROGUEYARD!!!", 50, Gdx.graphics.getHeight()*7/8);

    seedInputElement.draw(batch);
    startButtonElement.draw(batch);
    devModeButtonElement.draw(batch);

    batch.end();
  }

  private boolean startGame() {
    if (!Objects.equals(seedInputElement.getString(), "")) {
      int seed = Integer.parseInt(seedInputElement.getString());
      if (devModeButtonElement.isSelected()) {
        game.setScreen(new GameControllerScreen(game, seed, true));
      }
      game.setScreen(new GameControllerScreen(game, seed));
      return true;
    } else {
      return false;
    }
  }

  @Override
  public void hide() {
    // TODO: Add back
    // batch.dispose();
  }
}
