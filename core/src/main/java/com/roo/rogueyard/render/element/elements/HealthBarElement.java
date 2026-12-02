package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.render.element.GameRenderableElement;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.player.PlayerEntity;

import java.util.function.Consumer;

/**
 * Element on the HUD which displays the player's health. Listens to health update events, updating itself based on the health change if the event belongs to the player entity.
 */
public class HealthBarElement extends GameRenderableElement {
    private static final TextureRegion[][] spriteSheet = TextureRegion.split(Assets.getTexture("player/healthbar-spritesheet.png"), 32, 32);
    private static final Vector2 scale = new Vector2(4,4);
    private static Sprite sprite =  new Sprite(spriteSheet[0][0]);
    private static float health;
    private static float maxHealth;

    private static final Consumer<UpdateHealthEvent> updateHealthListener = HealthBarElement::onUpdateHealthEvent;

    public HealthBarElement(GameControllerScreen gameControllerScreen, Vector2 position) {
        super(gameControllerScreen, UpdateHealthEvent.class, updateHealthListener);
        sprite.setPosition(position.x - sprite.getWidth() / 2, position.y - sprite.getHeight() / 2);
        sprite.setScale(scale.x, scale.y);
    }

    @Override
    public void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }

    @Override
    public void drawHover(SpriteBatch batch) {
        BitmapFont testFont = Assets.getFont("inter.ttf", Assets.FontSize.SMALL);

        testFont.setColor(1-(health/maxHealth), health/maxHealth, 0, 1);
        testFont.getData().setScale(1,1);
        testFont.draw(batch, "Health currently at %s out of %s".formatted(health, maxHealth), sprite.getX() - sprite.getWidth() , sprite.getY()-getSize().y/2+10);
    }

    @Override
    public void updateRelativeSize(int width, int height) {
        float spriteY = sprite.getY();
        sprite.setY(spriteY+height);
    }

    @Override
    public Vector2 getPosition() {
        return new Vector2(sprite.getX(), sprite.getY());
    }

    @Override
    public Vector2 getSize() {
        return new Vector2(sprite.getHeight()*sprite.getScaleX(), sprite.getWidth()*sprite.getScaleY());
    }

    @Override
    public Shape2D getHitbox() {
        return new Rectangle(sprite.getX()-sprite.getWidth()/2, sprite.getY()- sprite.getWidth(), getSize().x/2, getSize().y);
    }

    /**
     * handles UpdateHealthEvent events, which notify that an entity has had their
     * health impacted in some way
     *
     * @param event target UpdateHealthEvent
     */
    private static void onUpdateHealthEvent(UpdateHealthEvent event) {
        if (event.entity().getClass() == PlayerEntity.class) {
            health = event.healthComponent().health;
            maxHealth = event.healthComponent().maxHealth;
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
            selectSpriteOnSheet(spriteRegion);
        }
    }

    /**
     * For elements which use sprite sheets, this can be used to update which sprite in the sprite sheet they use.
     * @param spriteRegion the sprites position in the sprite matrix which should be used to represent the element
     */
    private static void selectSpriteOnSheet(Vector2 spriteRegion) {
        float spriteX = sprite.getX();
        float spriteY = sprite.getY();
        float spriteScaleX = sprite.getScaleX();
        float spriteScaleY = sprite.getScaleY();
        sprite = new Sprite(spriteSheet[(int) spriteRegion.x][(int) spriteRegion.y]);
        sprite.setPosition(spriteX, spriteY);
        sprite.setScale(spriteScaleX, spriteScaleY);
    }
}
