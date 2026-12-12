package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.CreateAmmoEvent;

public class AmmoShotgunShell implements Ammo {
  public AmmoShotgunShell(CompositeEventBus eventBus) {
    eventBus.external.publish(new CreateAmmoEvent(AmmoShotgunShell.class, "items/shotgun-shell.png"));
  }
}
