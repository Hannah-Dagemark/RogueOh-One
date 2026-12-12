/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.Assets;
import java.util.Objects;

/** The main menu screen. */
public class MainMenuScreen extends BaseScreen {
  private Viewport menuViewport;
  private final Stage menuStage;
  private Table menuTable;
  private boolean devMode = false;
  private int seed = 0;

  TextureRegion title;
  SpriteBatch batch;

  BitmapFont testFont;

  public MainMenuScreen(Game game) {
    super(game);
    menuStage = new Stage();
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(menuStage);
    Gdx.input.setInputProcessor(multiplexer);
  }

  @Override
  public void show() {

    menuTable = new Table();
    menuTable.setFillParent(true);
    menuStage.addActor(menuTable);

    testFont = Assets.getFont("inter.ttf", Assets.FontSize.BIG);

    title = new Sprite(Assets.getTexture("logo.png"));

    batch = new SpriteBatch();

    menuViewport = new ScreenViewport();
    menuViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

    addUiElements();
  }

  public void resize(int width, int height) {
    menuViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    menuViewport.getCamera().update();
    batch.setProjectionMatrix(menuViewport.getCamera().combined);
    menuStage.getViewport().update(width, height, true);
  }

  @Override
  public void render(float deltaTime) {
    menuViewport.apply();
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    batch.begin();
    batch.draw(title, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

    batch.end();

    menuStage.act(Gdx.graphics.getDeltaTime());
    menuStage.draw();
  }

  private void addUiElements() {
    TextField.TextFieldStyle seedInputStyle = new TextField.TextFieldStyle();
    seedInputStyle.font = Assets.getFont("inter.ttf", Assets.FontSize.MEDIUM);
    seedInputStyle.fontColor = Color.WHITE;
    seedInputStyle.background =
        new TextureRegionDrawable(Assets.getTexture("element/text-input.png"));

    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = testFont;

    TextureRegion[][] devButtonSpriteSheet =
        TextureRegion.split(Assets.getTexture("element/button.png"), 64, 64);
    Button.ButtonStyle devButtonStyle = new Button.ButtonStyle();
    devButtonStyle.up = new TextureRegionDrawable(devButtonSpriteSheet[0][0]);
    devButtonStyle.down = new TextureRegionDrawable(devButtonSpriteSheet[0][1]);
    devButtonStyle.checked = new TextureRegionDrawable(devButtonSpriteSheet[1][0]);
    devButtonStyle.checkedDown = new TextureRegionDrawable(devButtonSpriteSheet[1][1]);

    Button.ButtonStyle startButtonStyle = new Button.ButtonStyle();
    startButtonStyle.up = new TextureRegionDrawable(Assets.getTexture("element/start-button.png"));

    Button devButton = new Button(devButtonStyle);
    devButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            changeDebug();
          }
        });

    Button startButton = new Button(startButtonStyle);
    startButton.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            startGame();
          }
        });

    TextField seedInputField = createSeedInputField(seedInputStyle);

    Label logoLabel = new Label("Welcome to Rogueyard!", labelStyle);
    Label infoLabel = new Label("Set debug mode: ", labelStyle);
    Label seedInputLabel = new Label("Set seed: ", labelStyle);

    menuTable.add(logoLabel).expand().top();

    menuTable.row();

    Table seedInputElement = new Table();
    seedInputElement.add(seedInputLabel);
    seedInputElement.add(seedInputField).minHeight(50);
    menuTable.add(seedInputElement);

    menuTable.row();

    Table devButtonElement = new Table();
    devButtonElement.add(infoLabel).top();
    devButtonElement.add(devButton).left();
    menuTable.add(devButtonElement);

    menuTable.row();

    menuTable.add(startButton).minSize(150);
  }

  @Override
  public void hide() {
    // TODO: Add back
    // batch.dispose();
  }

  private void startGame() {
    if (devMode) {
      game.setScreen(new GameControllerScreen(game, seed, true));
    } else {
      game.setScreen(new GameControllerScreen(game, seed));
    }
  }

  public void changeDebug() {
    devMode = !devMode;
    menuTable.setDebug(devMode);
  }

  public void setSeed(int newSeed) {
    seed = newSeed;
  }

  private TextField createSeedInputField(TextField.TextFieldStyle seedInputStyle) {
    TextField seedInputField = new TextField("", seedInputStyle);
    seedInputField.setAlignment(Align.center);
    seedInputField.setTextFieldListener((textField, c) -> {
      if (!Objects.equals(textField.getText(), "")) {
        try {
          setSeed(Integer.parseInt(textField.getText()));
        } catch (NumberFormatException e) {
          if (seed > 1) {
            int pos = textField.getCursorPosition();
            textField.setText(String.valueOf(seed));
            textField.setCursorPosition(pos - 1);
          } else {
            textField.setText("");
          }
        }
      } else {
        setSeed(0);
      }
    });
    return seedInputField;
  }
}
