/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.event.events.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import java.util.function.Consumer;

/**
 * LibGDX Graphics2d.ui 'Table' based Health Bar element which displays a player health bar. Health
 * bar adjusts according to health from Update Health Events, where it specifically looks for
 * updates relating to a 'PlayerEntity' entity class.
 */
public class HealthBarTable extends BarTable {
  private static int textureSheetWidth = 3;
  private static int textureCount = 10;
  private static float startingFilled = 1f;

  private final Consumer<UpdateHealthEvent> updateHealthListener = this::onUpdateHealthEvent;

  public HealthBarTable() {
    super(
        TextureRegion.split(Assets.getTexture("player/healthbar-spritesheet.png"), 32, 32),
        textureSheetWidth,
        textureCount,
        startingFilled);
  }

  public void addSubscribers(GameControllerScreen gameControllerScreen) {
    gameControllerScreen.subscribeToModelEvent(UpdateHealthEvent.class, updateHealthListener);
  }

  private void onUpdateHealthEvent(UpdateHealthEvent event) {
    if (event.entity().getClass() != PlayerEntity.class) {
      return;
    }

    HealthComponent healthComponent = event.healthComponent();
    float health = healthComponent.health;
    float maxHealth = healthComponent.maxHealth;
    setLabelText("%.1f / %.1f".formatted(health, maxHealth));

    float filled = health / maxHealth;
    reselectSprite(filled);
  }
}
