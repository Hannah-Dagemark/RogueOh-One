package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.engine.ecs.Entity;

public interface Equippable {
    boolean equip(Entity entity);
    boolean unequip(Entity entity);
    boolean canBeEquippedBy(Entity entity);
}
