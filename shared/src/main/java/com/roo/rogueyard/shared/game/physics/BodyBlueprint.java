package com.roo.rogueyard.shared.game.physics;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;

/**
 * Holds all the needed data to create a Box2D body.
 */
public record BodyBlueprint(
        BodyDef bodyDef,
        FixtureDef fixtureDef,
        BodyType bodyType,
        boolean isBullet) {

    public static Builder builderFromCircle(float radius) {
        var shape = new CircleShape();
        shape.setRadius(radius);
        return builderFromShape(shape);
    };

    public static Builder builderFromShape(Shape shape) {
        return new Builder(shape);
    };

    public static class Builder {
        private final Shape shape;

        private boolean isStatic;
        private boolean bullet;
        private boolean freeRotation;
        private boolean disableSleep;

        private float linearDamping = 0;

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
         * Makes the body a bullet. It is not by default. Being a bullet
         * makes the body do more checks to not miss any collisions at high
         * speed.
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
         * Sets the linear dampening of the body. It is 0 by default.
         *
         * @param linearDamping The dampening factor.
         * @return The modified builder.
         */
        public Builder linearDamping(float linearDamping) {
            this.linearDamping = linearDamping;
            return this;
        }

        /** Build the body blueprint from the current builder. */
        public BodyBlueprint build() {
            var bodyDef = new BodyDef();
            bodyDef.fixedRotation = !freeRotation;
            bodyDef.allowSleep = !disableSleep;
            bodyDef.bullet = bullet;
            bodyDef.linearDamping = linearDamping;

            var fixtureDef = defaultFixture(shape);

            var bodyType = isStatic ? BodyType.StaticBody : BodyType.DynamicBody;

            return new BodyBlueprint(bodyDef, fixtureDef, bodyType, bullet);
        }

        private static FixtureDef defaultFixture(Shape shape) {
            FixtureDef fixtureDef = new FixtureDef();
            fixtureDef.shape = shape;
            fixtureDef.density = 1.0f;
            fixtureDef.friction = 0.1f;
            fixtureDef.restitution = 0f;
            return fixtureDef;
        }
    }
}
