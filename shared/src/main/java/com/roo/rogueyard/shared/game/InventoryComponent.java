package com.roo.rogueyard.shared.game;

import java.util.List;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.game.combat.WeaponComponent;

// TODO: Actually implement this
public class InventoryComponent implements Component {
    public List<WeaponComponent> weapons;

    public InventoryComponent(List<WeaponComponent> weapons) {
        this.weapons = weapons;
    }
}
