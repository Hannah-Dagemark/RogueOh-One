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
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.Assets.FontSize;
import java.util.OptionalInt;

/** The main menu screen. */
public class MainMenuScreen extends BaseScreen {
  private static final int DEFAULT_VIEWPORT_WIDTH = 256;
  private static final int DEFAULT_VIEWPORT_HEIGHT = 256;

  private final Viewport backgroundViewport;
  private final Stage menuStage;
  private final Table menuTable;
  private final TextureRegion title;
  private final SpriteBatch batch;
  private final BitmapFont defaultFont;

  private boolean devMode = false;
  private OptionalInt seed = OptionalInt.empty();

  public MainMenuScreen(Game game) {
    super(game);
    menuStage = new Stage();
    InputMultiplexer multiplexer = new InputMultiplexer();
    multiplexer.addProcessor(menuStage);
    Gdx.input.setInputProcessor(multiplexer);

    menuTable = new Table();
    menuTable.setFillParent(true);
    menuStage.addActor(menuTable);

    defaultFont = Assets.getDefaultFont(Assets.FontSize.BIG);

    title = new Sprite(Assets.getTexture("logo.png"));

    batch = new SpriteBatch();

    menuStage.setViewport(new FitViewport(DEFAULT_VIEWPORT_WIDTH, DEFAULT_VIEWPORT_HEIGHT));

    backgroundViewport = new FillViewport(DEFAULT_VIEWPORT_WIDTH, DEFAULT_VIEWPORT_HEIGHT);

    addUiElements();
  }

  @Override
  public void show() {}

  public void resize(int width, int height) {
    menuStage.getViewport().update(width, height, true);
    backgroundViewport.update(width, height, true);
  }

  @Override
  public void render(float deltaTime) {
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    backgroundViewport.apply();

    batch.begin();
    batch.setProjectionMatrix(backgroundViewport.getCamera().combined);
    batch.draw(title, 0, 0);
    batch.end();

    menuStage.getViewport().apply();
    menuStage.act(deltaTime);
    menuStage.draw();
  }

  private void addUiElements() {
    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = defaultFont;

    TextureRegion[][] devButtonSpriteSheet =
        TextureRegion.split(Assets.getTexture("element/round-button.png"), 64, 64);
    Button.ButtonStyle devButtonStyle = new Button.ButtonStyle();
    devButtonStyle.up = new TextureRegionDrawable(devButtonSpriteSheet[0][0]);
    devButtonStyle.over = new TextureRegionDrawable(devButtonSpriteSheet[0][1]);
    devButtonStyle.down = new TextureRegionDrawable(devButtonSpriteSheet[0][2]);
    devButtonStyle.checked = new TextureRegionDrawable(devButtonSpriteSheet[1][0]);
    devButtonStyle.checkedOver = new TextureRegionDrawable(devButtonSpriteSheet[1][1]);
    devButtonStyle.checkedDown = new TextureRegionDrawable(devButtonSpriteSheet[1][2]);

    TextureRegion[][] startButtonSpriteSheet =
        TextureRegion.split(Assets.getTexture("element/start-button.png"), 32, 16);
    Button.ButtonStyle startButtonStyle = new Button.ButtonStyle();
    startButtonStyle.up = new TextureRegionDrawable(startButtonSpriteSheet[0][0]);
    startButtonStyle.over = new TextureRegionDrawable(startButtonSpriteSheet[0][1]);
    startButtonStyle.down = new TextureRegionDrawable(startButtonSpriteSheet[0][2]);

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

    TextField.TextFieldStyle seedInputStyle = new TextField.TextFieldStyle();
    seedInputStyle.font = defaultFont;
    seedInputStyle.fontColor = Color.WHITE;
    seedInputStyle.background =
        new TextureRegionDrawable(Assets.getTexture("element/text-input.png"));
    seedInputStyle.cursor = new TextureRegionDrawable(Assets.getTexture("element/cursor.png"));

    TextField seedInputField = createSeedInputField(seedInputStyle);

    Label infoLabel = new Label("Set debug mode: ", labelStyle);
    infoLabel.setAlignment(Align.center);
    Label seedInputLabel = new Label("Set seed: ", labelStyle);
    seedInputLabel.setAlignment(Align.center);

    menuTable.add(new Table()).expand();

    menuTable.row();

    Table seedInputElement = new Table();
    seedInputElement.add(seedInputLabel);
    seedInputElement
        .add(seedInputField)
        .size(
            Value.percentHeight(1.9f, seedInputElement),
            Value.percentHeight(0.95f, seedInputElement))
        .bottom();
    menuTable.add(seedInputElement).height(Value.percentHeight(0.15f, menuTable));

    menuTable.row();

    Table debugButtonElement = new Table();
    debugButtonElement.add(infoLabel).center();
    debugButtonElement.add(devButton).size(Value.percentHeight(0.95f, debugButtonElement)).left();
    menuTable.add(debugButtonElement).height(Value.percentHeight(0.15f, menuTable));

    menuTable.row();

    menuTable
        .add(startButton)
        .size(Value.percentHeight(0.4f, menuTable), Value.percentHeight(0.2f, menuTable));

    menuTable.row();

    LabelStyle controlsLabelStyle =
        new LabelStyle(Assets.getDefaultFont(FontSize.MEDIUM), Color.WHITE);
    Label controlsLabel =
        new Label(
            "WASD: Move, Left-click: Shoot, Shift: Dash,\nTab: Swap held weapon, "
                + "E: Interact (pick up things\nor descend down holes), Esc: Pause.",
            controlsLabelStyle);
    menuTable.add(controlsLabel).padBottom(Value.percentHeight(0.05f, menuTable));
  }

  @Override
  public void hide() {
    // TODO: Add back
    // batch.dispose();
  }

  private void startGame() {
    game.setScreen(new GameCoordinatorScreen(game, seed, devMode));
  }

  public void changeDebug() {
    devMode = !devMode;
    menuTable.setDebug(devMode);
  }

  private void setSeed(int newSeed) {
    seed = OptionalInt.of(newSeed);
  }

  private void clearSeed() {
    seed = OptionalInt.empty();
  }

  private TextField createSeedInputField(TextField.TextFieldStyle seedInputStyle) {
    TextField seedInputField = new TextField("", seedInputStyle);
    seedInputField.setAlignment(Align.center);
    seedInputField.setTextFieldListener((textField, c) -> {
      clearSeed();

      if (textField.getText().isEmpty()) {
        return;
      }

      try {
        setSeed(Integer.parseInt(textField.getText()));
      } catch (NumberFormatException e) {
        StringBuilder textBuilder = new StringBuilder(textField.getText());
        textBuilder.deleteCharAt(textField.getCursorPosition() - 1);
        textField.setText(textBuilder.toString());
      }
    });
    return seedInputField;
  }
}
