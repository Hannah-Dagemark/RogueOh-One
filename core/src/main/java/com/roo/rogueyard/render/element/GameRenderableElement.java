package com.roo.rogueyard.render.element;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.render.GameRenderable;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.GameEvent;

import java.util.function.Consumer;

/**
 * Holds a sprite or sprite sheet that represents a non-game-world element, typically UI. It keeps the sprite up to date
 * according to the element position, scale and so on.
 */
public class GameRenderableElement implements GameRenderable {
    private Sprite sprite;
    private TextureRegion[][] spriteSheet;
    private boolean hasSpriteSheet;

    public <T extends GameEvent> GameRenderableElement(GameControllerScreen gameControllerScreen, Class<T> eventType, Consumer<T> listener) {
        gameControllerScreen.subscribeToModelEvent(eventType, listener);
    }

    public GameRenderableElement(Sprite sprite, Vector2 position) {
        this.sprite = sprite;
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    }

    public GameRenderableElement(TextureRegion[][] spriteSheet, Vector2 position, Vector2 defaultSprite) {
        this.spriteSheet = spriteSheet;
        this.sprite = new Sprite(spriteSheet[(int)defaultSprite.x][(int)defaultSprite.y]);
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
        this.hasSpriteSheet = true;
    }

    public GameRenderableElement(TextureRegion[][] spriteSheet, Vector2 position, Vector2 scale, Vector2 defaultSprite) {
        this.spriteSheet = spriteSheet;
        this.sprite = new Sprite(spriteSheet[(int)defaultSprite.x][(int)defaultSprite.y]);
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
        sprite.setScale(scale.x, scale.y);
        this.hasSpriteSheet = true;
    }

    @Override
    public void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }

    public void drawHover(SpriteBatch batch) {}

    /**
     * Update the sprite to conform to the given position.
     */
    public void updatePosition(Vector2 position) {
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    }

    public Vector2 getPosition() {
        return new Vector2(sprite.getX(), sprite.getY());
    }

    public Vector2 getSize() {
        return new Vector2(sprite.getHeight()*sprite.getScaleX(), sprite.getWidth()*sprite.getScaleY());
    }
}
