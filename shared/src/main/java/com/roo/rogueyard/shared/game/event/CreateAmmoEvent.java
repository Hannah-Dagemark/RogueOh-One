/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.game.item.Ammo;

/**
 * Represents the event that a new visual element needs to be created for an entity in the
 * GameModel.
 */
public record CreateAmmoEvent(Class<? extends Ammo> ammoType, String file) implements GameEvent {}
