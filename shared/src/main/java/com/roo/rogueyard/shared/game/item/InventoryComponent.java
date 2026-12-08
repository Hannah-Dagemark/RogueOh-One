/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import java.util.ArrayList;
import java.util.List;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import java.util.List;

// TODO: Actually implement this
public class InventoryComponent implements Component {
    public List<Item> stored;
    public List<Usable> held;
    public List<Class<? extends Equippable>> equipped;
  public List<WeaponComponent> weapons;

    public InventoryComponent() {
        this.held = new ArrayList<>();
        this.equipped = new ArrayList<>();
        this.stored = new ArrayList<>();
    }
  public InventoryComponent(List<WeaponComponent> weapons) {
    this.weapons = weapons;
  }
}
