package com.roo.rogueyard.shared.game.item.items;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.VisualType;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.Usable;
import com.roo.rogueyard.shared.game.player.PlayerEntity;

public class Rock extends Item implements Usable {
    public Rock() {
        super(VisualType.ROCK);
    }
    @Override
    public boolean hold(Entity entity) {
        if (canBeHeldBy(entity)) {
            entity.getComponent(InventoryComponent.class).held.add(new Rock());
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean sheathe(Entity entity) {
        if (!entity.getComponent(InventoryComponent.class).held.isEmpty()) {
            entity.getComponent(InventoryComponent.class).held.removeLast();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean canBeHeldBy(Entity entity) {
        return entity.getClass() == PlayerEntity.class && entity.getComponent(InventoryComponent.class) != null;
    }
}
