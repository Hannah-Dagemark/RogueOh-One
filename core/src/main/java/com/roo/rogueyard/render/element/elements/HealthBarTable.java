/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.events.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import java.util.function.Consumer;

/**
 * LibGDX Graphics2d.ui 'Table' based Health Bar element which displays a player health bar. Health
 * bar adjusts according to health from Update Health Events, where it specifically looks for
 * updates relating to a 'PlayerEntity' entity class.
 */
public class HealthBarTable extends Table {
  private static final TextureRegion[][] textureSheet =
      TextureRegion.split(Assets.getTexture("player/healthbar-spritesheet.png"), 32, 32);
  private static Image healthBarImage;
  private static Label hitpointLabel;
  private static float health;
  private static float maxHealth;

  private static final Consumer<UpdateHealthEvent> updateHealthListener =
      HealthBarTable::onUpdateHealthEvent;

  public HealthBarTable() {
    healthBarImage = new Image(new TextureRegionDrawable(textureSheet[0][0]));
    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = Assets.getFont("inter.ttf", Assets.FontSize.MEDIUM);
    labelStyle.fontColor = Color.BLACK;

    hitpointLabel = new Label("%s / %s".formatted(health, maxHealth), labelStyle);

    this.add(healthBarImage).size(Value.percentWidth(1f, this), Value.percentHeight(0.5f, this));
    this.row();
    this.add(hitpointLabel).width(Value.percentWidth(1f, this)).center();
  }

  public void addSubscribers(GameControllerScreen gameControllerScreen) {
    gameControllerScreen.subscribeToModelEvent(UpdateHealthEvent.class, updateHealthListener);
  }

  private static void onUpdateHealthEvent(UpdateHealthEvent event) {
    if (event.entity().getClass() == PlayerEntity.class) {
      health = event.healthComponent().health;
      maxHealth = event.healthComponent().maxHealth;
      hitpointLabel.setText("%s / %s".formatted(health, maxHealth));
      float healthFactor = health / maxHealth;
      Vector2 spriteRegion;
      if (healthFactor > 0.9) {
        spriteRegion = new Vector2(0, 0);
      } else if (healthFactor > 0.8) {
        spriteRegion = new Vector2(0, 1);
      } else if (healthFactor > 0.7) {
        spriteRegion = new Vector2(0, 2);
      } else if (healthFactor > 0.6) {
        spriteRegion = new Vector2(1, 0);
      } else if (healthFactor > 0.5) {
        spriteRegion = new Vector2(1, 1);
      } else if (healthFactor > 0.4) {
        spriteRegion = new Vector2(1, 2);
      } else if (healthFactor > 0.3) {
        spriteRegion = new Vector2(2, 0);
      } else if (healthFactor > 0.2) {
        spriteRegion = new Vector2(2, 1);
      } else if (healthFactor > 0.1) {
        spriteRegion = new Vector2(2, 2);
      } else {
        spriteRegion = new Vector2(3, 0);
      }
      selectHealthBarTextureRegion(spriteRegion);
    }
  }

  /**
   * For elements which use sprite sheets, this can be used to update which sprite in the sprite
   * sheet they use.
   *
   * @param spriteRegion the sprites position in the sprite matrix which should be used to represent
   *     the element
   */
  private static void selectHealthBarTextureRegion(Vector2 spriteRegion) {
    healthBarImage.setDrawable(
        new TextureRegionDrawable(textureSheet[(int) spriteRegion.x][(int) spriteRegion.y]));
  }
}
