/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

/**
 * The type of mask Category an entity has. This determines how the collision
 * system handles the entity.
 */
public enum CollisionCategoryBits {
  STATIC(0b1),
  PLAYER(0b10),
  HOSTILES(0b100);

  public short mask;
  private CollisionCategoryBits(int mask) {
    this.mask = (short)mask;
  }
}
