/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine;

/**
 * Every object with static state, for example a singleton, should implement this interface to allow
 * themselvs to be reset. This is used for example for testing to make tests separate of each other.
 */
public interface HasStaticState {
  /** Reset all static state of this object. */
  void reset();
}
