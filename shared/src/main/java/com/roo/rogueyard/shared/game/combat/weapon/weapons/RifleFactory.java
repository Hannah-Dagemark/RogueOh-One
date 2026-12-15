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

class RifleFactory extends SimpleRangedWeaponFactory {
  /**
   * Creates a rifle factory.
   *
   * @param projectileCount The amount of projectiles to fire.
   * @param projectileDamage The damage projectiles do.
   */
  public RifleFactory(int projectileCount, float projectileDamage) {
    super(
        AssetSource.RIFLE,
        0.05f,
        projectileCount,
        ProjectileFactory.simple(
            ProjectileSize.MEDIUM, new DamageTypes(0, 0, projectileDamage, 0, 0), VisualType.BULLET),
        ProjectilePositionGiver.simple(2f),
        ProjectileVelocityGiver.withSpread(100f, 0.02f, new Random()));
  }
}
