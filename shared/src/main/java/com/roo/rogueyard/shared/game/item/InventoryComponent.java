package com.roo.rogueyard.shared.game.item;

import java.util.ArrayList;
import java.util.List;

import com.roo.rogueyard.shared.engine.ecs.Component;

// TODO: Actually implement this
public class InventoryComponent implements Component {
    public List<Item> stored;
    public List<Usable> held;
    public List<Class<? extends Equippable>> equipped;

    public InventoryComponent() {
        this.held = new ArrayList<>();
        this.equipped = new ArrayList<>();
        this.stored = new ArrayList<>();
    }
}
