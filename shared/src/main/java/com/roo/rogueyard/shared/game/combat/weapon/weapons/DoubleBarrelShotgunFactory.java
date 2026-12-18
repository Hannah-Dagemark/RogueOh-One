/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileFactory;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectilePositionGiver;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileVelocityGiver;
import com.roo.rogueyard.shared.game.combat.weapon.ProjectileSize;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponContext;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import com.roo.rogueyard.shared.game.sound.SoundCue;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleBuilder;
import com.roo.rogueyard.shared.game.statemachine.GraphBundleRef;
import com.roo.rogueyard.shared.game.visual.VisualType;
import java.util.Random;

/** A factory for the double barrel shotgun weapon. */
class DoubleBarrelShotgunFactory extends SimpleRangedWeaponFactory {
  private static final float cooldownTime = 0.35f;
  private static final float positionOffset = 2f;
  private static final float speed = 100f;
  private static final float reloadVolume = 0.5f;

  protected final float reloadTime = 1f;

  /**
   * Creates a {@link DoubleBarrelShotgunFactory}
   *
   * @param projectileCount The amount of projectiles to fire.
   * @param projectileDamage The damage projectiles do.
   * @param spread The amount of spread. A value of 0 is no spread.
   */
  public DoubleBarrelShotgunFactory(int projectileCount, float projectileDamage, float spread) {
    super(
        AssetSource.DOUBLE_BARREL_SHOTGUN,
        cooldownTime,
        projectileCount,
        ProjectileFactory.simple(
            ProjectileSize.MEDIUM,
            new DamageTypes(0, 0, projectileDamage, 0, 0),
            VisualType.BULLET),
        ProjectilePositionGiver.simple(positionOffset),
        ProjectileVelocityGiver.withSpread(speed, spread, new Random()));
  }

  @Override
  protected GraphBundleRef<WeaponContext> createGraphBundle() {
    var builder = new GraphBundleBuilder<WeaponContext>();

    var main = builder.newGraph();

    var readyFirst = main.newState();
    var useFirst = main.newState();
    var readySecond = main.newState();
    var useSecond = main.newState();
    var reload = main.newState();

    readyFirst
        .transition(WeaponConditions.used(), useFirst, this::action)
        .onEnter(ctx -> ctx.useInput = null);

    useFirst.transition(WeaponConditions.cooldown(), readySecond);

    readySecond
        .transition(WeaponConditions.used(), useSecond, this::action)
        .onEnter(ctx -> ctx.useInput = null);

    useSecond.transition(WeaponConditions.cooldown(), reload);

    reload
        .transition(WeaponConditions.timeInState(reloadTime), readyFirst)
        .onEnter(this::reloadAction);

    main.initial(reload);

    return builder.initial(main).build();
  }

  protected void reloadAction(WeaponContext ctx) {
    GameModel.getEventBus()
        .external
        .publish(new PlaySoundEvent(assetSource, SoundCue.RELOAD, reloadVolume));
  }
}
