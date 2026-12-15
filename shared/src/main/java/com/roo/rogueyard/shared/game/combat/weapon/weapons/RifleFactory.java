package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponContext;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleBuilder;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleRef;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

class RifleFactory {
  private static GraphBundleRef<WeaponContext> graphBundleRef = createGraphBundle();

  public static Entity create() {
    Entity gun = EntityManager.getInstance().createEntity();

    gun.addComponent(new TransformComponent(new Vector2()));
    gun.addComponent(new WeaponComponent(new WeaponContext(graphBundleRef, 0.5f, true)));

    return gun;
  }

  private static GraphBundleRef<WeaponContext> createGraphBundle() {
    var builder = new GraphBundleBuilder<WeaponContext>();

    var main = builder.newGraph();

    var idle = main.newState();
    var used = main.newState();

    idle.transition(WeaponConditions.used(), used, RifleFactory::action);

    used.transition(WeaponConditions.cooldown(), idle, ctx -> ctx.useInput = null);

    main.initial(used);

    return builder.initial(main).build();
  }

  private static void action(WeaponContext ctx) {
    Vector2 position = ctx.useInput.usedByEntity().getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(ctx.useInput.direction()).sub(position).nor();

    Entity bullet = EntityManager.getInstance().createEntity();
    bullet.addComponent(
        new TransformComponent(
            new Vector2(position).add(direction.scl(2f)),
            new Vector2(1f, 1f),
            direction.angleDeg()));

    short categoryMask =
        CollisionMask.builder().only(CollisionMask.CategoryBits.PLAYER).build().getMask();

    short collideMask =
        CollisionMask.builder().allExcept(CollisionMask.CategoryBits.PLAYER).build().getMask();

    bullet.addComponent(
        new PhysicsBodyComponent(
            BodyBlueprint.builderFromCircle(0.3f)
                .bullet()
                .initialVelocity(new Vector2(direction).scl(100f))
                .categoryBits(categoryMask)
                .maskBits(collideMask)
                .build()));

    bullet.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 20f, 0, 0)));
    bullet.addComponent(new VisualComponent(VisualType.BULLET));
    bullet.addComponent(new BulletComponent());
  }
}
