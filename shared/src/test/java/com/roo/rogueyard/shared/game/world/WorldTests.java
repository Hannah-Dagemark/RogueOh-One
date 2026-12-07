/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.roo.rogueyard.shared.game.IntegrationTest;
import org.junit.jupiter.api.Test;

public class WorldTests extends IntegrationTest {
  @Test
  void testLayerBounds() {
    int size = WorldManager.getInstance().getCurrentMapSize();
    for (int i = 0; i <= size; i++) {
      WorldManager.getInstance().getCurrentMap().descendLayer();
      int position = WorldManager.getInstance().getCurrentMap().getCurrentLayerPosition();
      assertTrue(position <= size);
    }
    assertEquals(1, WorldManager.getInstance().getCurrentMap().getCurrentLayerPosition());
    assertTrue(WorldManager.getInstance().getCurrentMapSize() > size);
  }
}
