/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.roo.rogueyard.render.MapTexturing.BandedWallStyle;
import com.roo.rogueyard.render.MapTexturing.SandstoneWallStyle;
import com.roo.rogueyard.render.MapTexturing.WallStyle;

// TODO: textures

/** A renderable Map */
public class GameRenderableLayer implements GameRenderable {

  private static Color WALL_COLOR = new Color(0x33272AFF);
  private static Color GROUND_COLOR = new Color(0xbda499FF);

  private final int[][] layerLayout;
  private final float layerSpriteScale;
  private final WallStyle wallStyle;

  private Texture groundTexture;
  private Texture wallTexture;
  private Texture wallOverlayTexture;
  private Sprite groundSprite;
  private Sprite wallSprite;
  private Sprite wallOverlaySprite;

  /**
   * Creates a GameRenderableMap with the given map layout and scale.
   *
   * @param layerLayout      The layer layout.
   * @param layerSpriteScale The scale applied to the generated sprite.
   */
  public GameRenderableLayer(int[][] layerLayout, float layerSpriteScale) {
    this.layerLayout = layerLayout;
    this.layerSpriteScale = layerSpriteScale;
    this.wallStyle = new SandstoneWallStyle();
    createMapTexture(this.layerLayout);
    createSprites();
    updateSprites();
  }

  // FIX: this is cpu based, should be GPU!
  private void createMapTexture(int[][] map) {
    int height = map[0].length;
    int width = map.length;

    Pixmap ground = newLayer(width, height);
    Pixmap walls = newLayer(width, height);
    Pixmap wallOverlay = newLayer(width, height);

    final int groundRGBA = Color.rgba8888(GROUND_COLOR);
    final int wallRGBA = Color.rgba8888(WALL_COLOR);

    // separate wall into textured and untextured areas
    for (int y = 0; y < height; ++y) {
      for (int x = 0; x < width; ++x) {
        if (map[x][y] == 0) {
          ground.drawPixel(x, y, groundRGBA);

          if (y > 0 && map[x][y - 1] != 0) {
            paintWallFace(wallOverlay, map, x, y);
          }

        } else {
          walls.drawPixel(x, y, wallRGBA);
        }
      }
    }

    // Convert Pixmaps to Textures
    groundTexture = new Texture(ground);
    wallTexture = new Texture(walls);
    wallOverlayTexture = new Texture(wallOverlay);

    // Dispose CPU-side Pixmaps
    ground.dispose();
    walls.dispose();
    wallOverlay.dispose();
  }

  private static Pixmap newLayer(int w, int h) {
    Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
    p.setBlending(Pixmap.Blending.None);
    p.setColor(0, 0, 0, 0);
    p.fill();
    return p;
  }

  private void paintWallFace(Pixmap overlay, int[][] map, int x, int topY) {
    int bottomY = Math.min(topY + wallStyle.getWallHeightPx(), map[x].length);
    for (int y = topY; y < bottomY && map[x][y] == 0; ++y) {
      int row = y - topY;
      overlay.drawPixel(x, y, wallStyle.getPixel(x, row));
    }
  }

  private void createSprites() {
    groundSprite = new Sprite(groundTexture);
    wallSprite = new Sprite(wallTexture);
    wallOverlaySprite = new Sprite(wallOverlayTexture);
  }

  private void updateSprites() {
    Sprite[] sprites = { groundSprite, wallSprite, wallOverlaySprite };

    for (Sprite sprite : sprites) {
      sprite.setOrigin(sprite.getWidth() / 2f, sprite.getHeight() / 2f);

      sprite.setScale(layerSpriteScale);

      sprite.setPosition(
          -sprite.getWidth() / 2f, -sprite.getHeight() / 2f + wallStyle.getWallHeightPx() * layerSpriteScale);
    }
  }

  public void drawGround(SpriteBatch batch) {
    groundSprite.draw(batch);
  }

  public void drawWalls(SpriteBatch batch) {
    wallSprite.setAlpha(0.5f);
    wallSprite.draw(batch);
  }

  public void drawWallOverlay(SpriteBatch batch) {
    wallOverlaySprite.draw(batch);
  }

  @Override
  public void draw(SpriteBatch batch) {
    drawGround(batch);
    drawWallOverlay(batch);
  }
}
