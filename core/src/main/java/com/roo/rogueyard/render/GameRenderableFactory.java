/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Creates GameRenderable objects. */
public final class GameRenderableFactory {

  public GameRenderableFactory() {
  }

  /**
   * Create a GameRenderable to represent a given VisualComponent belonging to the
   * given entity.
   */
  public GameRenderable fromVisualComponent(VisualComponent visual, Entity entity) {
    return switch (visual.visualType) {
      case VisualType.PLAYER -> createPlayer(visual, entity);
      case VisualType.ENEMY -> createEnemy(visual, entity);
      case VisualType.DESCENDPOINT -> createDescendPoint(visual, entity);
      case VisualType.BULLET -> createBullet(visual, entity);
      case VisualType.BOSS -> createBoss(visual, entity);
      case VisualType.GOOBER -> createGoober(visual, entity);
      default -> throw new RuntimeException("Unimplemented visual type.");
    };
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

  private GameRenderable createBoss(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("boss.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  private GameRenderable createGoober(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("tinygoober.png"));
    return new GameRenderableEntity(sprite, entity);
  }

  // NOTE: Placeholder
  private GameRenderable createBullet(VisualComponent visual, Entity entity) {
    var sprite = new Sprite(Assets.getTexture("placeholder-bullet.png"));
    return new GameRenderableEntity(sprite, entity);
  }
}
