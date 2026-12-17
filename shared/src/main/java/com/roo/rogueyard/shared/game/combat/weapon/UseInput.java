/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;

/**
 * The data provided when using a weapon.
 *
 * @param usedByEntity The entity who used this.
 * @param direction The facing direction to use this in.
 */
public record UseInput(Entity usedByEntity, Vector2 direction) {}
