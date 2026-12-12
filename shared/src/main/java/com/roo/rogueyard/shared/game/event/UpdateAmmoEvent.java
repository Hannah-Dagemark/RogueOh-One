package com.roo.rogueyard.shared.game.event;

import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.item.Ammo;

public record UpdateAmmoEvent(Entity entity, Class<? extends Ammo> ammoType, int ammoCount) implements GameEvent{
}
