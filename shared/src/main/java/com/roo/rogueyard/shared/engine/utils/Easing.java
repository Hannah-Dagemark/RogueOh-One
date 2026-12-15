/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils;

/**
 * A function that remaps a t-value between 0 and 1 to a new t-value between 0 and 1 using an easing
 * function. All math functions taken from {@link https://easings.net/}.
 */
@FunctionalInterface
public interface Easing {
  /**
   * Applies the easing function to the given t-value.
   *
   * @param t The t-value between 0 and 1.
   * @return The remapped t-value.
   */
  float apply(float t);

  static Easing easeInOutSin() {
    return t -> -((float) Math.cos(Math.PI * t) - 1) / 2;
  }

  static Easing easeInOutQuad() {
    return t -> t < 0.5f ? 2 * t * t : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
  }

  static Easing easeInOutQuart() {
    return t -> (t < 0.5f ? 8 * t * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 4) / 2);
  }

  /**
   * Takes an Easing and inverts the time. This makes an easeInOut curve that previously went slow
   * -> fast -> slow now go fast -> slow -> fast.
   *
   * @param easing The original easing.
   * @return The time inverted easing.
   */
  static Easing timeInvert(Easing easing) {
    return t -> 0.5f + (float) Math.signum(t - 0.5f) * easing.apply((float) Math.abs(t - 0.5f));
  }
}
