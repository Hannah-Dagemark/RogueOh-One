/* (C)2026 */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.input.ActionButtonInputProcessor;
import com.roo.rogueyard.render.element.GameRenderableElement;

import java.util.function.Supplier;

/**
 * Element on the HUD which displays the player's health. Listens to health update events, updating
 * itself based on the health change if the event belongs to the player entity.
 */
public class ActionButtonElement extends GameRenderableElement {
  private final Supplier<Boolean> runWhenPressed;
  private final Sprite sprite;

  public ActionButtonElement(Texture texture, Vector2 position, Supplier<Boolean> supplier, Camera elementProjectionCamera) {
    sprite = new Sprite(texture);
    sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    sprite.setScale(10);
    runWhenPressed = supplier;
    InputMultiplexer multiplexer = (InputMultiplexer) Gdx.input.getInputProcessor();
    multiplexer.addProcessor(new ActionButtonInputProcessor(this, elementProjectionCamera));
    Gdx.input.setInputProcessor(multiplexer);
  }

  @Override
  public void draw(SpriteBatch batch) {
    sprite.draw(batch);
  }

  public boolean pressed() {
    return runWhenPressed.get();
  }

  @Override
  public Vector2 getPosition() {
    return new Vector2(sprite.getX(), sprite.getY());
  }

  @Override
  public Vector2 getSize() {
    return new Vector2(
        sprite.getHeight() * sprite.getScaleX(), sprite.getWidth() * sprite.getScaleY());
  }

  @Override
  public Shape2D getHitbox() {
    return new Rectangle(
        sprite.getX() - sprite.getWidth() / 2,
        sprite.getY() - sprite.getWidth(),
        getSize().x / 2,
        getSize().y);
  }
}
