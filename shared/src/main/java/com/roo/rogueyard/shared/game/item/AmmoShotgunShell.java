/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item;

import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.CreateAmmoEvent;

public class AmmoShotgunShell implements Ammo {
  public AmmoShotgunShell(CompositeEventBus eventBus) {
    eventBus.external.publish(
        new CreateAmmoEvent(AmmoShotgunShell.class, "items/shotgun-shell.png"));
  }
}
