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

/** A factory for the first rock weapon. */
class TheFirstRockFactory extends SimpleRangedWeaponFactory {
  private static final float cooldownTime = 0.05f;
  private static final int projectileCount = 48;
  private static final float projectileDamage = 25f;
  private static final float positionOffset = 2f;
  private static final float speed = 100f;
  private static final float spread = 0.5f;

  /** Creates a {@link TheFirstRockFactory} */
  public TheFirstRockFactory() {
    super(
        AssetSource.THE_FIRST_ROCK,
        cooldownTime,
        projectileCount,
        ProjectileFactory.simple(
            ProjectileSize.MEDIUM, new DamageTypes(0, 0, projectileDamage, 0, 0), VisualType.ROCK),
        ProjectilePositionGiver.simple(positionOffset),
        ProjectileVelocityGiver.withSpread(speed, spread, new Random()));
  }
}
