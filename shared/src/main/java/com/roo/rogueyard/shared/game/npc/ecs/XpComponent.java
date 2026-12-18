/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc.ecs;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** Entites with this component give the specified amount of xp on death. */
public class XpComponent implements Component {
  /** The xp this entity gives on death. */
  public int xp;

  /**
   * Creates a {@link XpComponent} with the given xp.
   *
   * @param xp The xp this entity gives on death.
   */
  public XpComponent(int xp) {
    this.xp = xp;
  }

  /** Creates a {@link XpComponent} with no xp. */
  public XpComponent() {
    this.xp = 0;
  }
}
