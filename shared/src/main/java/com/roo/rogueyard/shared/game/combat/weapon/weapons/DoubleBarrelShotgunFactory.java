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
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleBuilder;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleRef;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;
import java.util.Random;

class DoubleBarrelShotgunFactory {
  private static final GraphBundleRef<WeaponContext> graphBundleRef = createGraphBundle();
  private static final AssetSource assetSource = AssetSource.DOUBLE_BARREL_SHOTGUN;
  private static final Random random = new Random();
  private static final int bulletCount = 12;
  private static final float velocitySpread = 10f;
  private static final float cooldownTime = 0.5f;
  private static final float reloadTime = 1f;

  public static Entity create() {
    Entity entity = EntityManager.getInstance().createEntity();

    entity.addComponent(new TransformComponent(new Vector2()));
    entity.addComponent(new WeaponComponent(new WeaponContext(graphBundleRef, cooldownTime, true)));

    return entity;
  }

  private static GraphBundleRef<WeaponContext> createGraphBundle() {
    var builder = new GraphBundleBuilder<WeaponContext>();

    var main = builder.newGraph();

    var readyFirst = main.newState();
    var useFirst = main.newState();
    var readySecond = main.newState();
    var useSecond = main.newState();
    var reload = main.newState();

    readyFirst.transition(WeaponConditions.used(), useFirst, DoubleBarrelShotgunFactory::useAction);

    useFirst.transition(WeaponConditions.cooldown(), readySecond);

    readySecond.transition(
        WeaponConditions.used(), useSecond, DoubleBarrelShotgunFactory::useAction);

    useSecond.transition(WeaponConditions.cooldown(), reload);

    reload
        .transition(WeaponConditions.timeInState(reloadTime), readyFirst)
        .onEnter(DoubleBarrelShotgunFactory::reloadAction);

    main.initial(reload);

    return builder.initial(main).build();
  }

  private static void reloadAction(WeaponContext ctx) {
    GameModel.getEventBus().external.publish(new PlaySoundEvent(assetSource, SoundCue.RELOAD));
  }

  private static void useAction(WeaponContext ctx) {
    Vector2 position = ctx.useInput.usedByEntity().getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(ctx.useInput.direction()).sub(position).nor();

    short categoryMask =
        CollisionMask.builder().only(CollisionMask.CategoryBits.PLAYER).build().getMask();

    short collideMask =
        CollisionMask.builder().allExcept(CollisionMask.CategoryBits.PLAYER).build().getMask();

    for (int i = 0; i < bulletCount; i++) {
      var velocity =
          new Vector2(direction)
              .scl(100f)
              .add(
                  new Vector2(
                      random.nextFloat(-velocitySpread, velocitySpread),
                      random.nextFloat(-velocitySpread, velocitySpread)));

      Entity bullet = EntityManager.getInstance().createEntity();
      bullet.addComponent(
          new TransformComponent(
              new Vector2(position).add(new Vector2(direction).scl(2f)),
              new Vector2(1f, 1f),
              direction.angleDeg()));
      bullet.addComponent(
          new PhysicsBodyComponent(
              BodyBlueprint.builderFromCircle(0.3f)
                  .bullet()
                  .initialVelocity(velocity)
                  .categoryBits(categoryMask)
                  .maskBits(collideMask)
                  .build()));
      bullet.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 5f, 0, 0)));
      bullet.addComponent(new VisualComponent(VisualType.BULLET));
      bullet.addComponent(new BulletComponent());
    }

    GameModel.getEventBus().external.publish(new PlaySoundEvent(assetSource, SoundCue.USE));

    ctx.useInput = null;
  }
}
