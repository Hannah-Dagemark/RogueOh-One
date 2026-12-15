/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponContext;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleBuilder;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleRef;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

class RockFactory {
  private static final GraphBundleRef<WeaponContext> graphBundleRef = createGraphBundle();
  private static final AssetSource assetSource = AssetSource.ROCK;
  private static final float cooldownTime = 0.5f;

  public static Entity create() {
    Entity entity = EntityManager.getInstance().createEntity();

    entity.addComponent(new TransformComponent(new Vector2()));
    entity.addComponent(new WeaponComponent(new WeaponContext(graphBundleRef, cooldownTime, true)));

    return entity;
  }

  private static GraphBundleRef<WeaponContext> createGraphBundle() {
    var builder = new GraphBundleBuilder<WeaponContext>();

    var main = builder.newGraph();

    var idle = main.newState();
    var used = main.newState();

    idle.transition(WeaponConditions.used(), used, RockFactory::action);

    used.transition(WeaponConditions.cooldown(), idle);

    main.initial(used);

    return builder.initial(main).build();
  }

  private static void action(WeaponContext ctx) {
    Vector2 position = ctx.useInput.usedByEntity().getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(ctx.useInput.direction()).sub(position).nor();

    short categoryMask =
        CollisionMask.builder().only(CollisionMask.CategoryBits.PLAYER).build().getMask();

    short collideMask =
        CollisionMask.builder().allExcept(CollisionMask.CategoryBits.PLAYER).build().getMask();

    Entity rockProjectile = EntityManager.getInstance().createEntity();
    rockProjectile.addComponent(
        new TransformComponent(
            new Vector2(position).add(new Vector2(direction).scl(2f)),
            new Vector2(1f, 1f),
            direction.angleDeg()));
    rockProjectile.addComponent(
        new PhysicsBodyComponent(
            BodyBlueprint.builderFromCircle(0.5f)
                .bullet()
                .initialVelocity(new Vector2(direction).scl(100f))
                .categoryBits(categoryMask)
                .maskBits(collideMask)
                .build()));
    rockProjectile.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 50f, 0, 0)));
    rockProjectile.addComponent(new VisualComponent(VisualType.ROCK));
    rockProjectile.addComponent(new BulletComponent());

    ctx.useInput
        .usedByEntity()
        .getComponent(InventoryComponent.class)
        .expendPrimary(ctx.useInput.usedByEntity());

    GameModel.getEventBus().external.publish(new PlaySoundEvent(assetSource, SoundCue.USE));

    ctx.useInput = null;
  }
}
