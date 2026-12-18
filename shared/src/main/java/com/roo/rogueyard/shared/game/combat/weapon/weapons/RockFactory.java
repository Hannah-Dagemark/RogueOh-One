/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileFactory;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectilePositionGiver;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileVelocityGiver;
import com.roo.rogueyard.shared.game.combat.weapon.ProjectileSize;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** A factory for the rock weapon. */
class RockFactory extends SimpleRangedWeaponFactory {
  private static final float cooldownTime = 0.5f;
  private static final int projectileCount = 1;
  private static final float projectileDamage = 120f;
  private static final float positionOffset = 2f;
  private static final float speed = 100f;
  private static final boolean singleUse = true;
  private static final float useVolume = 0.5f;

  /** Creates a {@link RockFactory} */
  public RockFactory() {
    super(
        AssetSource.ROCK,
        cooldownTime,
        projectileCount,
        ProjectileFactory.simple(
            ProjectileSize.MEDIUM, new DamageTypes(0, 0, projectileDamage, 0, 0), VisualType.ROCK),
        ProjectilePositionGiver.simple(positionOffset),
        ProjectileVelocityGiver.simple(speed),
        singleUse,
        useVolume);
  }
}
