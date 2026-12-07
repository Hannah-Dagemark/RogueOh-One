/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.debug;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.shared.engine.utils.mapgeneration.MarchingSquares;
import com.roo.rogueyard.shared.game.world.WorldManager;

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
    float[][] map =
        WorldManager.getInstance()
            .getCurrentLayer()
            .getLayerLayoutFloat(
                WorldManager.getInstance().getLayerBodyFactory().getLayerHitboxResolutionFactor());
    Vector2[] lines =
        MarchingSquares.march(
            map, WorldManager.getInstance().getLayerBodyFactory().getIsovalue(), 1);

    Vector2 offset = new Vector2(map.length, map[0].length).scl(-0.5f);
    float scale = WorldManager.getInstance().getLayerBodyFactory().getLayerHitboxScale();
    MathUtilities.applyOffsetAndScale(lines, offset, new Vector2(scale, -scale));

    for (int i = 0; i < lines.length / 2; i++) {
      drawDebugLine(
          new Vector2(lines[i * 2]),
          new Vector2(lines[i * 2 + 1]),
          1,
          Color.WHITE,
          projectionMatrix);
    }
  }

  /** Render the given loop of connected edges. */
  public static void renderLoop(int loopIndex, Matrix4 projectionMatrix) {
    float[][] map =
        WorldManager.getInstance()
            .getCurrentLayer()
            .getLayerLayoutFloat(
                WorldManager.getInstance().getLayerBodyFactory().getLayerHitboxResolutionFactor());
    Vector2[] loop =
        MarchingSquares.collectToLoops(MarchingSquares.march(map, 0.25f, 1)).get(loopIndex);

    Vector2 offset = new Vector2(map.length, map[0].length).scl(-0.5f);
    float scale = WorldManager.getInstance().getLayerBodyFactory().getLayerHitboxScale();
    MathUtilities.applyOffsetAndScale(loop, offset, new Vector2(scale, -scale));

    for (int i = 0; i < loop.length - 1; i++) {
      drawDebugLine(loop[i], loop[i + 1], 1, Color.WHITE, projectionMatrix);
    }
    drawDebugLine(loop[0], loop[loop.length - 1], 1, Color.RED, projectionMatrix);
  }
}
