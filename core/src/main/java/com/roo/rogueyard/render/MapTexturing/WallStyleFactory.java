/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.MapTexturing;

/** Used to create wall styles. */
public class WallStyleFactory {
  public static WallStyle sandstoneBrick() {
    // sandstone ramp, dark -> light, from AAP-Splendor128 palette
    int[] ramp = {
      0x4f342fFF, // darkest (mortar in shade)
      0x724b2cFF,
      0x8c5b3eFF,
      0xb29476FF,
      0xd6a851FF,
      0xe2b27eFF,
      0xe1bf89FF,
      0xf6d896FF // lightest (edge highlight)
    };
    return new BrickWallStyle(ramp, 5, 8, 35);
  }

  public static WallStyle purpleBrick() {
    int[] ramp = {
      0x35264FFF,
      0x4B3572FF,
      0x62488CFF,
      0x8E76B2FF,
      0xA851D6FF,
      0xBE7EE2FF,
      0xBF89E1FF,
      0xD896F6FF,
    };
    return new BrickWallStyle(ramp, 7, 10, 40);
  }

  public static WallStyle emeraldBrick() {
    int[] ramp = {
      0x0b2e24FF, 0x0f4a37FF, 0x14634aFF, 0x2f8a68FF, 0x3fa87bFF, 0x62c295FF, 0x8fd9b4FF, 0xc4f0f6FF
    };
    return new BrickWallStyle(ramp, 7, 10, 45);
  }
}
