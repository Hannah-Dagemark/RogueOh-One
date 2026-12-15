/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.events.UpdateXpEvent;
import com.roo.rogueyard.shared.game.player.LevelComponent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import java.util.function.Consumer;

/**
 * LibGDX Graphics2d.ui 'Table' based Level Bar element which displays a the player level. The bar
 * adjusts according to xp update events and level update events coming from the player.
 */
public class LevelBarTable extends BarTable {
  private static int textureSheetWidth = 3;
  private static int textureCount = 10;
  private static float startingFilled = 0f;

  private final Consumer<UpdateXpEvent> updateXpListener = this::onUpdateXpEvent;

  public LevelBarTable() {
    super(
        TextureRegion.split(Assets.getTexture("player/levelbar-spritesheet.png"), 32, 32),
        textureSheetWidth,
        textureCount,
        startingFilled);
    setLabelText(labelText(1));
  }

  public void addSubscribers(GameControllerScreen gameControllerScreen) {
    gameControllerScreen.subscribeToModelEvent(UpdateXpEvent.class, updateXpListener);
  }

  private void onUpdateXpEvent(UpdateXpEvent event) {
    if (event.entity().getClass() != PlayerEntity.class) {
      return;
    }

    LevelComponent levelComponent = event.levelComponent();

    int level = levelComponent.level;
    setLabelText(labelText(level + 1));

    int xp = levelComponent.xp;
    float maxXp = event.levelComponent().xpRequiredToLevelUp;
    float filled = xp / maxXp;
    reselectSprite(filled);
  }

  private String labelText(int level) {
    return "Level %d".formatted(level);
  }
}
