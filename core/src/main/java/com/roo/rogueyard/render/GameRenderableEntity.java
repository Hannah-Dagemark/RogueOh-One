/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.views.GameView;

/**
 * Holds a sprite thats represents an entity. It keeps the sprite up to date
 * according to the entity
 * position, scale and so on.
 */
class GameRenderableEntity implements GameRenderable {
  private Sprite sprite;
  private Entity entity;
  private TransformComponent transform;
  private VisualComponent visual;
  private PhysicsBodyComponent physicsBody;

  public GameRenderableEntity(Sprite sprite, Entity entity) {
    this.sprite = sprite;
    this.entity = entity;
    this.transform = entity.getComponent(TransformComponent.class);
    this.visual = entity.getComponent(VisualComponent.class);
    this.physicsBody = entity.getComponent(PhysicsBodyComponent.class);
  }

  @Override
  public void draw(SpriteBatch batch) {
    if (!visual.visible) {
      return;
    }
    update();

    if (physicsBody != null) {
      float vx = physicsBody.body.getLinearVelocity().x;
      if (vx > 0) {
        sprite.setFlip(true, false);
      } else if (vx < 0) {
        sprite.setFlip(false, false);
      }
    }
    sprite.draw(batch);
  }

  /** Update the sprite to conform to the entity. */
  protected void update() {
    sprite.setScale(GameView.modelSpriteScaleFactor);
    sprite.setPosition(
        transform.position.x - sprite.getWidth() / 2,
        transform.position.y - sprite.getHeight() / 2);
    sprite.setRotation(transform.rotation);
  }
}
