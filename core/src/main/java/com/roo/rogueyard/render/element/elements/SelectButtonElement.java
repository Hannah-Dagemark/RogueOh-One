/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.input.ButtonInputProcessor;
import com.roo.rogueyard.render.element.ButtonElement;
import com.roo.rogueyard.render.element.GameRenderableElement;

/**
 * Element on the HUD which displays the player's health. Listens to health update events, updating
 * itself based on the health change if the event belongs to the player entity.
 */
public class SelectButtonElement extends GameRenderableElement implements ButtonElement {
  private final Sprite sprite;
  private boolean selected;
  private final TextureRegion unselectedTexture;
  private final TextureRegion selectedTexture;

  public SelectButtonElement(
      TextureRegion unselectedTexture,
      TextureRegion selectedTexture,
      Vector2 position,
      Camera elementProjectionCamera) {
    this.unselectedTexture = unselectedTexture;
    this.selectedTexture = selectedTexture;
    sprite = new Sprite(unselectedTexture);

    sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    InputMultiplexer multiplexer = (InputMultiplexer) Gdx.input.getInputProcessor();
    multiplexer.addProcessor(new ButtonInputProcessor(this, elementProjectionCamera));
    Gdx.input.setInputProcessor(multiplexer);
  }

  @Override
  public void draw(SpriteBatch batch) {
    sprite.draw(batch);
  }

  public boolean pressed() {
    // TODO: Implement 'can be selected' input functionality to limit if the button can be selected
    // or not at any one point
    selected = !selected;
    if (selected) {
      sprite.setRegion(selectedTexture);
    } else {
      sprite.setRegion(unselectedTexture);
    }
    return true;
  }

  public boolean isSelected() {
    return selected;
  }

  @Override
  public Vector2 getPosition() {
    return new Vector2(sprite.getX(), sprite.getY());
  }

  @Override
  public Vector2 getSize() {
    return new Vector2(sprite.getWidth(), sprite.getHeight());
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
