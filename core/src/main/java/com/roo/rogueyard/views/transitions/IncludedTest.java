package com.roo.rogueyard.views.transitions;

/** Used to select pixels based on coordinates. */
@FunctionalInterface
public interface IncludedTest {
  /** If the pixel at the given coordinates is included. */
  boolean included(int x, int y);
}
