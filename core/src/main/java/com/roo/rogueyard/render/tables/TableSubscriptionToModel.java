/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.roo.rogueyard.shared.game.event.GameEventBus;

public interface TableSubscriptionToModel {
  void addSubscribers(GameEventBus gameEventBus);
}
