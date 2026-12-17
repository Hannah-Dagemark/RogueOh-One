/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.item.Ammo;

/**
 * Represents when the ammo amount of an entity has been changed.
 *
 * @param entity The entity.
 * @param ammoType The type of ammo that was changed.
 * @param ammoCount The new amount of ammo.
 */
public record UpdateAmmoEvent(Entity entity, Class<? extends Ammo> ammoType, int ammoCount)
    implements GameEvent {}
