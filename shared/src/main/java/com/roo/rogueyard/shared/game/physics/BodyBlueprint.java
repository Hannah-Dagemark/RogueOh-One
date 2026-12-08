/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;

/** Holds all the needed data to create a Box2D body. */
public record BodyBlueprint(
    BodyDef bodyDef,
    FixtureDef fixtureDef,
    BodyType bodyType,
    boolean isBullet,
    Vector2 initialVelocity) {

  public static Builder builderFromCircle(float radius) {
    var shape = new CircleShape();
    shape.setRadius(radius);
    return builderFromShape(shape);
  }

  public static Builder builderFromShape(Shape shape) {
    return new Builder(shape);
  }

  public static class Builder {
    private final Shape shape;

    private boolean isStatic;
    private boolean bullet;
    private boolean freeRotation;
    private boolean disableSleep;

    private Vector2 initialVelocity = new Vector2();

    private float linearDamping = 0;
    private float friction = 0;
    private float density = 1f;
    private short categoryBits = 0b000000000000001;
    private short maskBits = 0b111111111111111;

    private Builder(Shape shape) {
      this.shape = shape;
    }

    /**
     * Makes the body static. It is dynamic by default.
     *
     * @return The modified builder.
     */
    public Builder makeStatic() {
      isStatic = true;
      return this;
    }

    /**
     * Makes the body a bullet. It is not by default. Being a bullet makes the body do more checks
     * to not miss any collisions at high speed.
     *
     * @return The modified builder.
     */
    public Builder bullet() {
      bullet = true;
      return this;
    }

    /**
     * Makes the body free to rotate. The rotation is fixed by default.
     *
     * @return The modified builder.
     */
    public Builder freeRotation() {
      freeRotation = true;
      return this;
    }

    /**
     * Makes the body unable to sleep. It can by default.
     *
     * @return The modified builder.
     */
    public Builder disableSleep() {
      disableSleep = true;
      return this;
    }

    /**
     * Sets the initial velocity of the body. It is 0 by default.
     *
     * @return The modified builder.
     */
    public Builder initialVelocity(Vector2 initialVelocity) {
      this.initialVelocity = initialVelocity;
      return this;
    }

    /**
     * Sets the linear dampening of the body. It is 0 by default.
     *
     * @param linearDamping The dampening factor.
     * @return The modified builder.
     */
    public Builder linearDamping(float linearDamping) {
      this.linearDamping = linearDamping;
      return this;
    }

    /**
     * Sets the friction of the body. It is 0 by default.
     *
     * @param friction The friction factor.
     * @return The modified builder.
     */
    public Builder friction(float friction) {
      this.friction = friction;
      return this;
    }

    /**
     * Sets the density of the body. Default 1f.
     *
     * @param density The density of the body.
     * @return The modified builder.
     */
    public Builder density(float density) {
      this.density = density;
      return this;
    }

    /**
     * Sets the category bits of the body. Default 0b000000000000001.
     *
     * @param categoryBits The bits.
     * @return The modified builder.
     */
    public Builder categoryBits(short categoryBits) {
      this.categoryBits = categoryBits;
      return this;
    }

    /**
     * Sets the mask bits of the body. Default 0b111111111111111.
     *
     * @param maskBits The bits.
     * @return The modified builder.
     */
    public Builder maskBits(short maskBits) {
      this.maskBits = maskBits;
      return this;
    }

    /** Build the body blueprint from the current builder. */
    public BodyBlueprint build() {
      var bodyDef = new BodyDef();
      bodyDef.fixedRotation = !freeRotation;
      bodyDef.allowSleep = !disableSleep;
      bodyDef.bullet = bullet;
      bodyDef.linearDamping = linearDamping;

      var fixtureDef = buildFixture(shape);
      fixtureDef.filter.categoryBits = categoryBits;
      fixtureDef.filter.maskBits = maskBits;

      var bodyType = isStatic ? BodyType.StaticBody : BodyType.DynamicBody;

      return new BodyBlueprint(bodyDef, fixtureDef, bodyType, bullet, initialVelocity);
    }

    private FixtureDef buildFixture(Shape shape) {
      FixtureDef fixtureDef = new FixtureDef();
      fixtureDef.shape = shape;
      fixtureDef.density = density;
      fixtureDef.friction = friction;
      fixtureDef.restitution = 0f;
      return fixtureDef;
    }
  }
}
