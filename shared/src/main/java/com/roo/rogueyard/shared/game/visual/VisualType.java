/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.visual;

/**
 * The type of visual object. Should be enough to select a specific sprite to represent this object
 * together with the additional data in VisualComponent.
 */
public enum VisualType {
  PLAYER,
  ENEMY,
  DESCENDPOINT,
  BULLET, // NOTE: Placeholder
  ROCK,
  THE_FIRST_ROCK,
  SCRAPPY_REVOLVER,
  SACRED_REVOLVER,
  RIFLE,
  ULTRA_RIFLE,
  DOUBLE_BARREL_SHOTGUN,
  SAWED_OFF_DOUBLE_BARREL_SHOTGUN,
  SHOTGUN_SHELL,
}
