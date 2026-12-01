package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.engine.ecs.Entity;

public interface Usable {
    boolean hold(Entity entity);
    boolean sheathe(Entity entity);
    boolean canBeHeldBy(Entity entity);

}
