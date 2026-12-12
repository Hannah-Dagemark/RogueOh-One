/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.GameEvent;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Abstract class for handling a sprite or sprite sheet that represents a non-game-world element,
 * typically UI. It keeps the sprite up to date according to the element position, scale and so on.
 */
public abstract class GameRenderableElement implements GameRenderable {

  /**
   * Game renderable constructor used to subscribe to events from the GameModel. Call this using
   * super() when creating an element subclass to register subscriptions for events.
   *
   * @param gameControllerScreen The main game controller which should handle the event calls
   * @param eventType The type of event the element wishes to subscribe to
   * @param listener The listener function which is triggered when an event of type 'eventType' is
   *     registered
   * @param <T> The event type's class
   */
  public <T extends GameEvent> GameRenderableElement(
      GameControllerScreen gameControllerScreen, Class<T> eventType, Consumer<T> listener) {
    gameControllerScreen.subscribeToModelEvent(eventType, listener);
  }

  public <T extends GameEvent> void subscribeToModelEvent(GameControllerScreen gameControllerScreen, Class<T> eventType, Consumer<T> listener) {
    gameControllerScreen.subscribeToModelEvent(eventType,listener);
  }

  /**
   * Optional render which is called when the current element is hovered over
   *
   * @param batch batch which can be used to draw sprites or text
   */
  public void drawHover(SpriteBatch batch) {}

  /**
   * Called when the relative view is updated, use for UI attributes which rely on the screen width
   * and height, such as those with a position relative to the outer or upper edges.
   *
   * @param width width change of the new window width relative to old window width
   * @param height height change of the new window height relative to old window height
   */
  // TODO: Add relative scaling here at some point as well, or hell, maybe completely overhaul from
  // flat changes to factor only. But for now this will do for MVP, and is easier for math.
  public void updateRelativeSize(int width, int height) {}

  /** Update the sprite to conform to the given position. */
  public void updatePosition(Vector2 position) {}

  /**
   * Get the position of the element
   *
   * @return Vector2 representing position
   */
  public abstract Vector2 getPosition();

  /**
   * Get the size of the element
   *
   * @return Vector2 where x is width and y is height of element
   */
  public abstract Vector2 getSize();

  public abstract Shape2D getHitbox();
}
