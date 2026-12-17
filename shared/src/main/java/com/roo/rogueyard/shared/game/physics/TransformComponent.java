/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Component;

/** Represents the position, scale and rotation of an entity. */
public class TransformComponent implements Component {
  /** The position of the entity. */
  public Vector2 position;

  /** The scale of the entity. */
  public Vector2 scale;

  /** The rotation of the entity. */
  public float rotation;

  /**
   * Create a transform with the given position and default scale and rotation.
   *
   * @param position The position of the entity.
   */
  public TransformComponent(Vector2 position) {
    this.position = position;
    this.scale = new Vector2(1, 1);
    this.rotation = 0;
  }

  /**
   * Create a transform component.
   *
   * @param position The position of the entity.
   * @param position The scale of the entity.
   * @param rotation The rotation of the entity.
   */
  public TransformComponent(Vector2 position, Vector2 scale, float rotation) {
    this.position = position;
    this.scale = scale;
    this.rotation = rotation;
  }
}
