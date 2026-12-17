/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views.transitions;

/** Used for created scene transitions. */
public class SceneTransitionFactory {
  /** Arrow scene transition. */
  public static SceneTransition arrow() {
    return new ArrowTransition();
  }
}
