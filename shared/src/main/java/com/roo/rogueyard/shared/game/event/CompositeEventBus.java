/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event;

/** Holds two separate event busses to separate events inside and outside the game model. */
public class CompositeEventBus {
  /** Strictly used for events subscribed to inside the model. */
  public final GameEventBus internal;

  /** Strictly used for events subscribed to outside the model. */
  public final GameEventBus external;

  /**
   * Strictly used for events which handle system calls. These are dispatched with no regards to the
   * current game state, such as if the game is paused or buffering
   */
  public final GameEventBus system;

  public CompositeEventBus() {
    internal = new GameEventBus();
    external = new GameEventBus();
    system = new GameEventBus();
  }
}
