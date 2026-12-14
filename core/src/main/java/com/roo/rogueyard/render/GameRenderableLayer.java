/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

// TODO: textures

/** A renderable Map */
public class GameRenderableLayer implements GameRenderable {
  private final int[][] layerLayout;
  private final float layerSpriteScale;
  private Texture groundTexture;
  private Texture wallTexture;
  private Texture wallOverlayTexture;
  private Sprite groundSprite;
  private Sprite wallSprite;
  private Sprite wallOverlaySprite;

  // temporary hardcoded colors for ground 'n' walls
  private static Color WALL_COLOR = new Color(0x33272AFF);
  private static Color GROUND_COLOR = new Color(0xbda499FF);
  private static Color WALL_TEXTURED_COLOR = new Color(0x594D4DFF);
  private static int WALL_HEIGHT_PX = 15;
  private static int SHADE_COUNT = 8;

  /**
   * Creates a GameRenderableMap with the given map layout and scale.
   *
   * @param layerLayout      The layer layout.
   * @param layerSpriteScale The scale applied to the generated sprite.
   */

  public GameRenderableLayer(int[][] layerLayout, float layerSpriteScale) {
    this.layerLayout = layerLayout;
    this.layerSpriteScale = layerSpriteScale;
    createMapTexture(this.layerLayout);
    createSprites();
    updateSprites();
  }

  // FIX: this is cpu based, should be GPU!
  private void createMapTexture(int[][] map) {
    int height = map.length;
    int width = map[0].length;

    Pixmap ground = newLayer(width, height);
    Pixmap walls = newLayer(width, height);
    Pixmap wallOverlay = newLayer(width, height);

    final int groundRGBA = Color.rgba8888(GROUND_COLOR);
    final int wallRGBA = Color.rgba8888(WALL_COLOR);
    final int[] shades = buildShades();

    // separate wall into textured and untextured areas
    for (int y = 0; y < height; ++y) {
      for (int x = 0; x < width; ++x) {
        if (map[x][y] == 0) {
          ground.drawPixel(x, y, groundRGBA);

          if (y > 0 && map[x][y - 1] != 0) {
            int maxY = Math.min(y + WALL_HEIGHT_PX, height);
            for (int ty = y; ty < maxY && map[x][ty] == 0; ++ty) {
              wallOverlay.drawPixel(x, ty, shades[(ty - y) % SHADE_COUNT]);
            }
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

  private int[] buildShades() {
    int[] shades = new int[SHADE_COUNT];
    for (int i = 0; i < SHADE_COUNT; ++i) {
      Color c = new Color(WALL_TEXTURED_COLOR);
      float d = i * 0.04f; // tweak to taste
      c.r = Math.max(0f, c.r - d);
      c.g = Math.max(0f, c.g - d);
      c.b = Math.max(0f, c.b - d); // alpha untouched
      shades[i] = Color.rgba8888(c);
    }
    return shades;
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
          -sprite.getWidth() / 2f, -sprite.getHeight() / 2f + WALL_HEIGHT_PX * layerSpriteScale);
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
