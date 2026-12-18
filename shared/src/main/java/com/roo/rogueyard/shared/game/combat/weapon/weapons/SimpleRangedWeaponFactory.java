/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.CreatedByComponent;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileFactory;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectilePositionGiver;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileVelocityGiver;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponContext;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleBuilder;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleRef;

/** A factory to create a weapon that shoots projectiles at a regular interval. */
class SimpleRangedWeaponFactory {
  private static final float DEFAULT_USE_VOLUME = 0.2f;

  private final GraphBundleRef<WeaponContext> graphBundleRef = createGraphBundle();

  protected final AssetSource assetSource;
  protected final float cooldownTime;
  protected final int projectileCount;
  protected final ProjectileFactory projectileFactory;
  protected final ProjectilePositionGiver projectilePositionGiver;
  protected final ProjectileVelocityGiver projectileVelocityGiver;
  protected final boolean singleUse;
  protected final float useVolume;

  /**
   * Creates a simple ranged weapon factory.
   *
   * @param assetSource The asset source of the weapon.
   * @param cooldownTime The cooldown time between each use of the weapon.
   * @param projectileCount How many projectiles to fire.
   * @param projectilePositionGiver How to position the projectile.
   * @param projectileVelocityGiver How to give velocity to the projectile.
   * @param useVolume The volume of the use sound.
   */
  public SimpleRangedWeaponFactory(
      AssetSource assetSource,
      float cooldownTime,
      int projectileCount,
      ProjectileFactory projectileFactory,
      ProjectilePositionGiver projectilePositionGiver,
      ProjectileVelocityGiver projectileVelocityGiver,
      float useVolume) {
    this(
        assetSource,
        cooldownTime,
        projectileCount,
        projectileFactory,
        projectilePositionGiver,
        projectileVelocityGiver,
        false,
        useVolume);
  }

  /**
   * Creates a simple ranged weapon factory.
   *
   * @param assetSource The asset source of the weapon.
   * @param cooldownTime The cooldown time between each use of the weapon.
   * @param projectileCount How many projectiles to fire.
   * @param projectilePositionGiver How to position the projectile.
   * @param projectileVelocityGiver How to give velocity to the projectile.
   */
  public SimpleRangedWeaponFactory(
      AssetSource assetSource,
      float cooldownTime,
      int projectileCount,
      ProjectileFactory projectileFactory,
      ProjectilePositionGiver projectilePositionGiver,
      ProjectileVelocityGiver projectileVelocityGiver) {
    this(
        assetSource,
        cooldownTime,
        projectileCount,
        projectileFactory,
        projectilePositionGiver,
        projectileVelocityGiver,
        false,
        DEFAULT_USE_VOLUME);
  }

  /**
   * Creates a simple ranged weapon factory.
   *
   * @param assetSource The asset source of the weapon.
   * @param cooldownTime The cooldown time between each use of the weapon.
   * @param projectileCount How many projectiles to fire.
   * @param projectilePositionGiver How to position the projectile.
   * @param projectileVelocityGiver How to give velocity to the projectile.
   * @param singleUse If this weapon is single use.
   */
  public SimpleRangedWeaponFactory(
      AssetSource assetSource,
      float cooldownTime,
      int projectileCount,
      ProjectileFactory projectileFactory,
      ProjectilePositionGiver projectilePositionGiver,
      ProjectileVelocityGiver projectileVelocityGiver,
      boolean singleUse) {
    this(
        assetSource,
        cooldownTime,
        projectileCount,
        projectileFactory,
        projectilePositionGiver,
        projectileVelocityGiver,
        singleUse,
        DEFAULT_USE_VOLUME);
  }

  /**
   * Creates a simple ranged weapon factory.
   *
   * @param assetSource The asset source of the weapon.
   * @param cooldownTime The cooldown time between each use of the weapon.
   * @param projectileCount How many projectiles to fire.
   * @param projectilePositionGiver How to position the projectile.
   * @param projectileVelocityGiver How to give velocity to the projectile.
   * @param singleUse If this weapon is single use.
   * @param useVolume The volume of the use sound.
   */
  public SimpleRangedWeaponFactory(
      AssetSource assetSource,
      float cooldownTime,
      int projectileCount,
      ProjectileFactory projectileFactory,
      ProjectilePositionGiver projectilePositionGiver,
      ProjectileVelocityGiver projectileVelocityGiver,
      boolean singleUse,
      float useVolume) {
    this.assetSource = assetSource;
    this.cooldownTime = cooldownTime;
    this.projectileCount = projectileCount;
    this.projectileFactory = projectileFactory;
    this.projectilePositionGiver = projectilePositionGiver;
    this.projectileVelocityGiver = projectileVelocityGiver;
    this.singleUse = singleUse;
    this.useVolume = useVolume;
  }

  public Entity create() {
    Entity entity = EntityManager.getInstance().createEntity();

    entity.addComponent(new TransformComponent(new Vector2()));
    entity.addComponent(new WeaponComponent(new WeaponContext(graphBundleRef, cooldownTime, true)));

    return entity;
  }

  protected GraphBundleRef<WeaponContext> createGraphBundle() {
    var builder = new GraphBundleBuilder<WeaponContext>();

    var main = builder.newGraph();

    var idle = main.newState();
    var used = main.newState();

    idle.transition(WeaponConditions.used(), used, this::action)
        .onEnter(ctx -> ctx.useInput = null);

    used.transition(WeaponConditions.cooldown(), idle);

    main.initial(used);

    return builder.initial(main).build();
  }

  protected void action(WeaponContext ctx) {
    Entity usedByEntity = ctx.useInput.usedByEntity();

    Vector2 initialPosition = usedByEntity.getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(ctx.useInput.direction()).sub(initialPosition).nor();

    createProjectiles(initialPosition, direction, usedByEntity);

    if (singleUse) {
      ctx.useInput
          .usedByEntity()
          .getComponent(InventoryComponent.class)
          .expendPrimary(ctx.useInput.usedByEntity());
    }

    GameModel.getEventBus()
        .external
        .publish(new PlaySoundEvent(assetSource, SoundCue.USE, useVolume));

    ctx.useInput = null;
  }

  protected void createProjectiles(
      Vector2 initialPosition, Vector2 direction, Entity usedByEntity) {
    for (int i = 0; i < projectileCount; i++) {
      Vector2 position = projectilePositionGiver.position(initialPosition, direction);
      Vector2 velocity = projectileVelocityGiver.velocity(direction);

      Entity projectile = projectileFactory.create(position, velocity);
      projectile.addComponent(new CreatedByComponent(usedByEntity));
    }
  }
}
