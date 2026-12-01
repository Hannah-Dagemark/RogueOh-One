package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualComponent;
import com.roo.rogueyard.shared.game.VisualType;

/**
 * Creates GameRenderable objects.
 */
public final class GameRenderableFactory {

    public GameRenderableFactory() {
    }

    /**
     * Create a GameRenderable to represent a given VisualComponent belonging
     * to the given entity.
     */
    public GameRenderable fromVisualComponent(VisualComponent visual, Entity entity) {
<<<<<<< HEAD
        return switch (visual.visualType) {
            case VisualType.PLAYER -> createPlayer(visual, entity);
            case VisualType.ENEMY -> createEnemy(visual, entity);
            default -> throw new RuntimeException("Unimplemented visual type.");
        };
    }

    /**
     * Create a GameRenderableElement to represent a given UI element graphically at a set position
     * @param element The element type which should be rendered
     * @param position The position it should be rendered at
     * @return the renderable instance of the element
     */
    public GameRenderableElement fromElement(RenderableElementTypes element, Vector2 position) {
        return switch (element) {
            case RenderableElementTypes.HEALTHBAR -> createHealthBar(position);
            case RenderableElementTypes.INVENTORY -> createInventory(position);
            default -> throw new RuntimeException("Element %s is not yet implemented".formatted(element));
        };
    }

    private GameRenderableElement createHealthBar(Vector2 position){
        Texture itemSheet = Assets.getTexture("player/healthbar-spritesheet.png");
        TextureRegion[][] itemGrid = TextureRegion.split(itemSheet, 32, 32);
        return new GameRenderableElement(itemGrid, position,new Vector2(4,4), new Vector2(0,0));
    }

    private GameRenderableElement createInventory(Vector2 position) {
        return null;
=======
        switch (visual.visualType) {
            case VisualType.PLAYER:
                return createPlayer(visual, entity);
            case VisualType.ENEMY:
                return createEnemy(visual, entity);
            case VisualType.DESCENDPOINT:
                return createDescendPoint(visual, entity);
            default:
                throw new RuntimeException("Unimplemented visual type.");
        }
>>>>>>> main
    }

    private GameRenderable createPlayer(VisualComponent visual, Entity entity) {
        var sprite = new Sprite(Assets.getTexture("player/robo-guy.png"));
        sprite.setAlpha(visual.visible ? 1 : 0);
        return new GameRenderableEntity(sprite, entity);
    }

    private GameRenderable createEnemy(VisualComponent visual, Entity entity) {
        var sprite = new Sprite(Assets.getTexture("bulker.png"));
        return new GameRenderableEntity(sprite, entity);
    }

    private GameRenderable createDescendPoint(VisualComponent visual, Entity entity) {
        var sprite = new Sprite(Assets.getTexture("descend-point.png"));
        return new GameRenderableEntity(sprite, entity);
    }
}
