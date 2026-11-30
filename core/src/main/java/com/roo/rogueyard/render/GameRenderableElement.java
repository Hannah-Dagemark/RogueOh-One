package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;

/**
 * Holds a sprite that represents an entity. It keeps the sprite up to date
 * according to the entity position, scale and so on.
 */
class GameRenderableElement implements GameRenderable {
    private final Sprite sprite;

    public GameRenderableElement(Sprite sprite, Vector2 position) {
        this.sprite = sprite;
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    }

    @Override
    public void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }

    /**
     * Update the sprite to conform to the given position.
     */
    protected void updatePosition(Vector2 position) {
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
    }
}
