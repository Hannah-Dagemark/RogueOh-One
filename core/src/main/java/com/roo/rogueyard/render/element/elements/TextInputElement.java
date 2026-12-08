/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.render.element.GameRenderableElement;
import java.util.Objects;

/**
 * Element on the HUD which displays the player's health. Listens to health update events, updating
 * itself based on the health change if the event belongs to the player entity.
 */
public class TextInputElement extends GameRenderableElement {
  private final Sprite sprite = new Sprite(Assets.getTexture("element/text-input.png"));
  private String text = "";
  private String placeholderText = "";

  public TextInputElement(Vector2 position) {
    sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
  }

  public TextInputElement(Vector2 position, String placeholderText) {
    this.placeholderText = placeholderText;
    sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
  }

  @Override
  public void draw(SpriteBatch batch) {
    sprite.draw(batch);
    BitmapFont testFont = Assets.getFont("inter.ttf", Assets.FontSize.SMALL);

    testFont.setColor(0, 0, 0, 1);
    testFont.getData().setScale(1, 1);
    Rectangle boundingRect = sprite.getBoundingRectangle();
    testFont.draw(
        batch,
        Objects.equals(text, "") ? placeholderText : text,
        boundingRect.x + boundingRect.width / 10,
        boundingRect.y + boundingRect.height / 2);
  }

  public void addToString(char keyTyped) {
    if (keyTyped == '\b') {
      removeFromString(1);
    } else {
      text = text.concat(String.valueOf(keyTyped));
    }
  }

  public void removeFromString(int chars) {
    if (text.length() >= chars) {
      text = text.substring(0, text.length() - chars);
    }
  }

  public String getString() {
    return text;
  }

  @Override
  public Vector2 getPosition() {
    return new Vector2(sprite.getX(), sprite.getY());
  }

  @Override
  public Vector2 getSize() {
    return new Vector2(
        sprite.getWidth() * sprite.getScaleX(), sprite.getHeight() * sprite.getScaleY());
  }

  @Override
  public Shape2D getHitbox() {
    return sprite.getBoundingRectangle();
  }

  @Override
  public void setScale(float scale) {
    sprite.setScale(scale);
  }
}
