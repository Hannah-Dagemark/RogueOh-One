/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.damage;

import com.roo.rogueyard.shared.engine.ecs.Component;

/**
 * Hold factors for each damage type the multiplies the damage given by the entity with this
 * component.
 */
public class DamageFactorsComponent implements Component {
  public final DamageTypes damageFactors;

  public DamageFactorsComponent() {
    damageFactors = DamageTypes.one();
  }
}
