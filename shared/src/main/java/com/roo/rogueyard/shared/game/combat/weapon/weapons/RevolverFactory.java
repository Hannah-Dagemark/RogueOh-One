/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileFactory;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectilePositionGiver;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileVelocityGiver;
import com.roo.rogueyard.shared.game.combat.weapon.ProjectileSize;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** A factory for the revolver weapon. */
class RevolverFactory extends SimpleRangedWeaponFactory {
  private static final float cooldownTime = 0.5f;
  private static final int projectileCount = 1;
  private static final float positionOffset = 2f;
  private static final float speed = 100f;
  private static final float useVolume = 0.1f;

  /**
   * Creates a {@link RevolverFactory}
   *
   * @param projectileDamage The damage projectiles do.
   */
  public RevolverFactory(float projectileDamage) {
    super(
        AssetSource.REVOLVER,
        cooldownTime,
        projectileCount,
        ProjectileFactory.simple(
            ProjectileSize.MEDIUM,
            new DamageTypes(0, 0, projectileDamage, 0, 0),
            VisualType.BULLET),
        ProjectilePositionGiver.simple(positionOffset),
        ProjectileVelocityGiver.simple(speed),
        useVolume);
  }
}
