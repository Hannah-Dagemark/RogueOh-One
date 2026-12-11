package com.roo.rogueyard.shared.game.npc.ecs;


import com.roo.rogueyard.shared.engine.ecs.Component;

public class XpComponent implements Component {
  int xp;

  public XpComponent(int xp) {
    this.xp = xp;
  }

  public XpComponent() {
    this.xp = 0;
  }
}
