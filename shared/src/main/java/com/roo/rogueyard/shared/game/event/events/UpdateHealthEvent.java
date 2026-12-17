/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.event.GameEvent;

/**
 * Represents that the health of an entity has changed.
 *
 * @param entity The entity whose health was changed.
 * @param healthComponent The health component of that entity.
 */
public record UpdateHealthEvent(Entity entity, HealthComponent healthComponent)
    implements GameEvent {}
