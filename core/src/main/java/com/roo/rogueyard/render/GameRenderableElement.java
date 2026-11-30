package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

/**
 * Holds a sprite or sprite sheet that represents a non-game-world element, typically UI. It keeps the sprite up to date
 * according to the element position, scale and so on.
 */
public class GameRenderableElement implements GameRenderable {
    private Sprite sprite;
    private TextureRegion[][] spriteSheet;
    private boolean hasSpriteSheet;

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

    /**
     * Update the sprite to conform to the given position.
     */
    public void updatePosition(Vector2 position) {
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    }

    /**
     * For elements which use sprite sheets, this can be used to update which sprite in the sprite sheet they use.
     * @param spritePosition the sprites position in the sprite matrix which should be used to represent the element
     */
    public void selectSpriteOnSheet(Vector2 spritePosition) {
        if (hasSpriteSheet) {
            float spriteX = sprite.getX();
            float spriteY = sprite.getY();
            float spriteScaleX = sprite.getScaleX();
            float spriteScaleY = sprite.getScaleY();
            this.sprite = new Sprite(spriteSheet[(int) spritePosition.x][(int) spritePosition.y]);
            sprite.setPosition(spriteX, spriteY);
            sprite.setScale(spriteScaleX, spriteScaleY);
        } else {
            throw new RuntimeException("Attempted to slect Sprite on Spritesheet, but element has no sprite sheet");
        }
    }
}
