package com.roo.rogueyard.shared;

import org.junit.jupiter.params.provider.Arguments;

import java.util.Random;
import java.util.stream.Stream;

public class StaticMethodSources {
    public static Stream<Arguments> randomIntSource() {
        Random random = new Random();

        return Stream.generate(() -> Arguments.of(
            random.nextInt()
        )).limit(10);
    }


    public static Stream<Arguments> twinRandomIntSource() {
        Random random = new Random();

        return Stream.generate(() -> Arguments.of(
            random.nextInt(),
            random.nextInt()
        )).limit(10);
    }
}
