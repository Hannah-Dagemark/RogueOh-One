/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** Entites with this component give the specified amount of xp on death. */
public class XpComponent implements Component {
  public int xp;

  public XpComponent(int xp) {
    this.xp = xp;
  }

  public XpComponent() {
    this.xp = 0;
  }
}
