/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils;

import java.util.NavigableMap;
import java.util.Random;
import java.util.TreeMap;

/**
 * A simple random selector. Source
 * https://stackoverflow.com/questions/6409652/random-weighted-selection-in-java.
 *
 * <p>Usage:
 *
 * <pre>{@code
 * RandomCollection<String> rc = new RandomCollection<>()
 *                               .add(40, "dog").add(35, "cat").add(25, "horse");
 *
 * for (int i = 0; i < 10; i++) {
 *     System.out.println(rc.next());
 * }
 * }</pre>
 */
public class RandomCollection<E> {
  private final NavigableMap<Double, E> map = new TreeMap<Double, E>();
  private final Random random;
  private double total = 0;

  public RandomCollection() {
    this(new Random());
  }

  public RandomCollection(Random random) {
    this.random = random;
  }

  /**
   * Adds an element to the collection. If weight is less than or equal to 0 it is ignored.
   *
   * @param weight The weight for this item.
   * @param result The item.
   * @return This instance.
   */
  public RandomCollection<E> add(double weight, E result) {
    if (weight <= 0) return this;
    total += weight;
    map.put(total, result);
    return this;
  }

  /**
   * The next selected item.
   *
   * @return The randomly selected item.
   */
  public E next() {
    double value = random.nextDouble() * total;
    return map.higherEntry(value).getValue();
  }
}
