/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views.transitions;

/** Used to select pixels based on coordinates. */
@FunctionalInterface
public interface IncludedTest {
  /** If the pixel at the given coordinates is included. */
  boolean included(int x, int y);
}
