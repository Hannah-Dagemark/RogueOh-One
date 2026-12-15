/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** Hold which allegiance an entity belongs to */
public class AllegianceComponent implements Component {
  public AllegianceType allegiance;

  /** default allegiance is neutral */
  public AllegianceComponent() {
    this.allegiance = AllegianceType.NEUTRAL;
  }

  /** An allegianceComponent with given allegiance */
  public AllegianceComponent(AllegianceType allegiance) {
    this.allegiance = allegiance;
  }
}
