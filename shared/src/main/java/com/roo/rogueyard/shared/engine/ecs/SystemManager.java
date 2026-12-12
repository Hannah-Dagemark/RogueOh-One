/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.ecs;

import com.roo.rogueyard.shared.engine.HasStaticState;
import java.util.ArrayList;
import java.util.List;

/** Handles actions that affect all systems. */
public final class SystemManager implements HasStaticState {
  private static SystemManager instance = new SystemManager();

  private final List<ECSSystem> systems = new ArrayList<>();

  private SystemManager() {}

  /** Returns the singleton instance of this class. */
  public static SystemManager getInstance() {
    return instance;
  }

  @Override
  public void reset() {
    instance = new SystemManager();
  }

  /** Registers a system to this manager. */
  public void register(ECSSystem system) {
    systems.add(system);
  }

  /** Runs `update` on all systems. */
  public void update() {
    for (var system : systems) {
      system.update();
    }
  }
}
