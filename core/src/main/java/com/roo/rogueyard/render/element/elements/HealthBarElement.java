/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import java.util.function.Consumer;

/**
 * Element on the HUD which displays the player's health. Listens to health update events, updating
 * itself based on the health change if the event belongs to the player entity.
 */
public class HealthBarElement  {

  //public void drawHover(SpriteBatch batch) {
  //  BitmapFont testFont = Assets.getFont("inter.ttf", Assets.FontSize.SMALL);
//
//    testFont.setColor(1 - (health / maxHealth), health / maxHealth, 0, 1);
//    testFont.getData().setScale(1, 1);
 //   testFont.draw(
  //      batch,
  //      "Health currently at %s out of %s".formatted(health, maxHealth),
  //     sprite.getX() - sprite.getWidth(),
   //     sprite.getY() - getSize().y / 2 + 10);
 // }
}
