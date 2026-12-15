package com.roo.rogueyard.shared.game.combat.weapon.weapons;

import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileFactory;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectilePositionGiver;
import com.roo.rogueyard.shared.game.combat.projectile.ProjectileVelocityGiver;
import com.roo.rogueyard.shared.game.combat.weapon.ProjectileSize;
import com.roo.rogueyard.shared.game.visual.VisualType;

class RockFactory extends SimpleRangedWeaponFactory {
  public RockFactory() {
    super(
        AssetSource.ROCK,
        0.5f,
        1,
        ProjectileFactory.simple(ProjectileSize.MEDIUM, new DamageTypes(0, 0, 50f, 0, 0), VisualType.ROCK),
        ProjectilePositionGiver.simple(2f),
        ProjectileVelocityGiver.simple(100f),
        true);
  }
}
