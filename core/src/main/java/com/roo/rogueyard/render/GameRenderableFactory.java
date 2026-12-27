/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Creates GameRenderable objects. */
public final class GameRenderableFactory {

  public GameRenderableFactory() {}

  /** Create a GameRenderable to represent a given VisualComponent belonging to the given entity. */
  public GameRenderable fromVisualComponent(VisualComponent visual, Entity entity) {
    return switch (visual.visualType) {
      case VisualType.PLAYER -> createPlayer(visual, entity);
      case VisualType.BULKER -> createBulker(visual, entity);
      case VisualType.PEEPER -> createPeeper(visual, entity);
      case VisualType.DESCENDPOINT -> createDescendPoint(visual, entity);
      case VisualType.BULLET -> createBullet(visual, entity);
      case VisualType.ROCK -> createRock(visual, entity);
      case VisualType.THE_FIRST_ROCK -> createTheFirstRock(visual, entity);
      case VisualType.SCRAPPY_REVOLVER -> createScrappyRevolver(visual, entity);
      case VisualType.SACRED_REVOLVER -> createSacredRevolver(visual, entity);
      case VisualType.RIFLE -> createRifle(visual, entity);
      case VisualType.ULTRA_RIFLE -> createUltraRifle(visual, entity);
      case VisualType.DOUBLE_BARREL_SHOTGUN -> createDoubleBarrelShotgun(visual, entity);
      case VisualType.SAWED_OFF_DOUBLE_BARREL_SHOTGUN ->
          createSawedOffDoubleBarrelShotgun(visual, entity);
      default -> throw new RuntimeException("Unimplemented visual type.");
    };
  }

  private GameRenderable createPlayer(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("player/robo-guy.png"));
    sprite.setAlpha(visual.visible ? 1 : 0);
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createBulker(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("bulker.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createPeeper(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("peeper.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createDescendPoint(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("descend-point.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createRock(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/rock.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createTheFirstRock(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/the-first-rock.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createScrappyRevolver(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/scrappy-revolver.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createSacredRevolver(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/sacred-revolver.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createRifle(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/rifle.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createUltraRifle(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/ultra-rifle.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createDoubleBarrelShotgun(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/double-barrel-shotgun.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createSawedOffDoubleBarrelShotgun(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("items/sawed-off-double-barrel-shotgun.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createBullet(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("bullet.png"));
    return new GameRenderableEntity(sprite, entity);
  }
}
