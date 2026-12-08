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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.input.MenuInputProcessor;
import com.roo.rogueyard.render.GameRenderable;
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
  private Viewport menuViewport;
  private Stage menuStage;
  private Table menuTable;
  private boolean devMode = false;

  TextureRegion title;
  SpriteBatch batch;
  TextInputElement seedInputElement = new TextInputElement(new Vector2(Gdx.graphics.getWidth()/2, Gdx.graphics.getHeight()/2), "seed");
  List<GameRenderableElement> uiElements = new ArrayList<>();
  TextInputElement selectedTextInputElement;
  ActionButtonElement startButtonElement;
  SelectButtonElement devModeButtonElement;


  BitmapFont testFont;

  public MainMenuScreen(Game game) {
    super(game);
    menuStage = new Stage();
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(new MenuInputProcessor(this));
    multiplexer.addProcessor(menuStage);
    Gdx.input.setInputProcessor(multiplexer);
    uiElements.add(seedInputElement);
  }

  @Override
  public void show() {

    menuTable = new Table();
    menuTable.setFillParent(true);
    menuStage.addActor(menuTable);
    menuTable.setDebug(true);

    testFont = Assets.getFont("inter.ttf", Assets.FontSize.BIG);

    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = testFont;


    TextureRegion[][] devButtonSpriteSheet = TextureRegion.split(Assets.getTexture("element/dev-button.png"), 64, 32);

    Button.ButtonStyle devButtonStyle = new Button.ButtonStyle();
    devButtonStyle.up = new TextureRegionDrawable(devButtonSpriteSheet[0][0]);
    devButtonStyle.checked = new TextureRegionDrawable(devButtonSpriteSheet[1][0]);

    Button devButton = new Button(devButtonStyle);
    devButton.addListener(new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        changeDebug();
      }
    });
    Label logoLabel = new Label("Welcome to Rogueyard!", labelStyle);
    Label infoLabel = new Label("This is fun!", labelStyle);
    menuTable.add(logoLabel).expand().top();
    menuTable.row();
    menuTable.add(infoLabel).expand().top();
    menuTable.row();
    menuTable.add(devButton).expand();

    title = new Sprite(Assets.getTexture("logo.png"));

    batch = new SpriteBatch();

    menuViewport = new ScreenViewport();
    menuViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

    addUiElements(batch);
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

    for (GameRenderableElement element : uiElements) {
      element.draw(batch);
    }

    menuStage.act(Gdx.graphics.getDeltaTime());
    menuStage.draw();

    batch.end();
  }

  private boolean startGame() {
    if (!Objects.equals(seedInputElement.getString(), "")) {
      int seed = Integer.parseInt(seedInputElement.getString());
      if (devMode) {
        game.setScreen(new GameControllerScreen(game, seed, true));
        return true;
      }
      game.setScreen(new GameControllerScreen(game, seed));
      return true;
    } else {
      return false;
    }
  }

  private void addUiElements(SpriteBatch batch) {
    Supplier<Boolean> startButtonPressed = this::startGame;
    TextureRegion[][] devButtonSpriteSheet = TextureRegion.split(Assets.getTexture("element/dev-button.png"), 64, 32);
    devModeButtonElement = new SelectButtonElement(devButtonSpriteSheet[0][0], devButtonSpriteSheet[1][0], new Vector2((float) Gdx.graphics.getWidth() /4, (float) Gdx.graphics.getHeight() /4), menuViewport.getCamera());
    uiElements.add(devModeButtonElement);

    startButtonElement = new ActionButtonElement( Assets.getTexture("element/start-button.png"), new Vector2((float) Gdx.graphics.getWidth() /4*3, (float) Gdx.graphics.getHeight() /4), startButtonPressed, menuViewport.getCamera());
    uiElements.add(startButtonElement);

  }

  @Override
  public void hide() {
    // TODO: Add back
    // batch.dispose();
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
    for ( GameRenderableElement element : uiElements) {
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

  public void changeDebug() {
    devMode = !devMode;
  }
}
