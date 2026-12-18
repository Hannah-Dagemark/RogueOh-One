/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.debug;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.game.physics.LayerBodyFactory;
import com.roo.rogueyard.shared.game.world.WalkableLayer;
import com.roo.rogueyard.shared.game.world.WorldManager;
import java.util.List;

/** Debug renderer for walls generated from marching squares. */
public class DebugWallRenderer {
  private static ShapeRenderer debugRenderer = new ShapeRenderer();

  private static void drawDebugLine(
      Vector2 start, Vector2 end, int lineWidth, Color color, Matrix4 projectionMatrix) {
    Gdx.gl.glLineWidth(lineWidth);
    debugRenderer.setProjectionMatrix(projectionMatrix);
    debugRenderer.begin(ShapeRenderer.ShapeType.Line);
    debugRenderer.setColor(color);
    debugRenderer.line(start, end);
    debugRenderer.end();
    Gdx.gl.glLineWidth(1);
  }

  /** Render all wall lines. */
  public static void render(Matrix4 projectionMatrix) {
    float[][] layer =
        WorldManager.getInstance()
            .getCurrentLayer()
            .getConnectedLayerLayoutFloat(
                LayerBodyFactory.layerHitboxResolutionFactor, WalkableLayer.WALL_CLIPPING_VALUE);
    List<Vector2[]> loops = LayerBodyFactory.debugBodyBlueprintLoops(layer);

    for (var loop : loops) {
      renderLoop(loop, projectionMatrix);
    }
  }

  /** Render the given loop of connected edges. */
  private static void renderLoop(Vector2[] loop, Matrix4 projectionMatrix) {
    for (int i = 0; i < loop.length - 1; i++) {
      drawDebugLine(loop[i], loop[i + 1], 1, Color.WHITE, projectionMatrix);
    }
    drawDebugLine(loop[0], loop[loop.length - 1], 1, Color.RED, projectionMatrix);
  }
}
