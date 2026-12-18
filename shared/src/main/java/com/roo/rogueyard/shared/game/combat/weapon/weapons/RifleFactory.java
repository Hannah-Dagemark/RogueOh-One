/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileFactory;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectilePositionGiver;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileVelocityGiver;
import com.roo.rogueyard.shared.game.combat.weapon.ProjectileSize;
import com.roo.rogueyard.shared.game.visual.VisualType;
import java.util.Random;

/** A factory for the rifle weapon. */
class RifleFactory extends SimpleRangedWeaponFactory {
  private static final float cooldownTime = 0.05f;
  private static final float positionOffset = 2f;
  private static final float speed = 100f;
  private static final float spread = 0.02f;
  private static final float useVolume = 0.05f;

  /**
   * Creates a {@link RifleFactory}
   *
   * @param projectileCount The amount of projectiles to fire.
   * @param projectileDamage The damage projectiles do.
   */
  public RifleFactory(int projectileCount, float projectileDamage) {
    super(
        AssetSource.RIFLE,
        cooldownTime,
        projectileCount,
        ProjectileFactory.simple(
            ProjectileSize.MEDIUM,
            new DamageTypes(0, 0, projectileDamage, 0, 0),
            VisualType.BULLET),
        ProjectilePositionGiver.simple(positionOffset),
        ProjectileVelocityGiver.withSpread(speed, spread, new Random()),
        useVolume);
  }
}
