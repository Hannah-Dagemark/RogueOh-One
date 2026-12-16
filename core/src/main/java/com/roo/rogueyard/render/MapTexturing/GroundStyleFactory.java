/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

/** Used to create ground styles. */
public class GroundStyleFactory {
  public static GroundStyle sandstoneBrick() {
    int[] ramp = {
      0x3e2827FF, 0x472e2bFF, 0x4f342fFF, 0x724b2cFF, 0x8c5b3eFF, 0xb29476FF,
    };
    return new BrickGroundStyle(ramp, 25, 25, 100000);
  }

  public static GroundStyle purpleBrick() {
    int[] ramp = {
      0x2f2140FF, 0x382748FF, 0x422e52FF, 0x5d3f73FF, 0x76508fFF, 0x9d82b5FF,
    };
    return new BrickGroundStyle(ramp, 30, 30, 100000);
  }

  public static GroundStyle emeraldBrick() {
    int[] ramp = {
      0x0b2a1fFF, 0x0f3527FF, 0x14402fFF, 0x1f6b4aFF, 0x2f9a6dFF, 0x8fcfb0FF,
    };
    return new BrickGroundStyle(ramp, 35, 35, 100000);
  }
}
