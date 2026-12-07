/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared;

import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

public class StaticMethodSources {
  public static Stream<Arguments> randomIntSource() {
    Random random = new Random();

    return Stream.generate(() -> Arguments.of(random.nextInt())).limit(1);
  }

  public static Stream<Arguments> twinRandomIntSource() {
    Random random = new Random();

    return Stream.generate(() -> Arguments.of(random.nextInt(), random.nextInt())).limit(1);
  }
}
