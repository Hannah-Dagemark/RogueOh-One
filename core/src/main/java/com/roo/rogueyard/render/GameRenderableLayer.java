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
  private Color WALL_COLOR = new Color(0x090C08FF);
  private Color GROUND_COLOR = new Color(0x8A95A5FF);
  private Color WALL_TEXTURED_COLOR = new Color(0x757083FF);
  private int WALL_HEIGHT_PX = 15;

  /** Empty constructor uses default Texture Set and an empty map */
  public GameRenderableLayer(float layerSpriteScale) {
    this.layerLayout = createTestMap();
    this.layerSpriteScale = layerSpriteScale;
    createMapTexture(this.layerLayout);
    createSprites();
    updateSprites();
  }

  /**
   * Creates a GameRenderableMap with the given map layout and scale.
   *
   * @param layerLayout The layer layout.
   * @param layerSpriteScale The scale applied to the generated sprite.
   */
  public GameRenderableLayer(int[][] layerLayout, float layerSpriteScale) {
    this.layerLayout = layerLayout;
    this.layerSpriteScale = layerSpriteScale;
    createMapTexture(this.layerLayout);
    createSprites();
    updateSprites();
  }

  private int[][] createTestMap() {
    int mapSize = 1024;
    int[][] mapLayout = new int[mapSize][mapSize];

    for (int i = 0; i < mapLayout.length; ++i) {
      mapLayout[i][0] = 1;
      mapLayout[0][i] = 1;
      mapLayout[i][i] = 1;

      mapLayout[i][mapLayout.length - 1] = 1;
      mapLayout[mapLayout.length - 1][i] = 1;
    }

    int squareStart = mapSize / 4;
    int squareEnd = (mapSize * 3) / 4;

    for (int row = squareStart; row < squareEnd; ++row) {
      for (int col = squareStart; col < squareEnd; ++col) {
        mapLayout[row][col] = 1;
      }
    }
    return mapLayout;
  }

  // FIX: this is cpu based, should be GPU!
  private void createMapTexture(int[][] mapLayout) {
    int height = mapLayout.length;
    int width = mapLayout[0].length;

    Pixmap ground = new Pixmap(width, height, Pixmap.Format.RGBA8888);
    Pixmap walls = new Pixmap(width, height, Pixmap.Format.RGBA8888);
    Pixmap wallOverlay = new Pixmap(width, height, Pixmap.Format.RGBA8888);

    ground.setBlending(Pixmap.Blending.None);
    walls.setBlending(Pixmap.Blending.None);
    wallOverlay.setBlending(Pixmap.Blending.None);

    ground.setColor(0, 0, 0, 0);
    ground.fill();

    walls.setColor(0, 0, 0, 0);
    walls.fill();

    wallOverlay.setColor(0, 0, 0, 0);
    wallOverlay.fill();

    // GROUND and WALLS
    for (int y = 0; y < height; ++y) {
      for (int x = 0; x < width; ++x) {
        if (mapLayout[x][y] == 0) {
          ground.drawPixel(x, y, Color.rgba8888(GROUND_COLOR));
        } else {
          walls.drawPixel(x, y, Color.rgba8888(WALL_COLOR));
        }
      }
    }

    // separate wall into textured and untextured areas
    for (int x = 0; x < width; ++x) {
      for (int y = height - 1; y > 0; --y) {
        // wall over ground pixel
        if (mapLayout[x][y - 1] == 1 && mapLayout[x][y] == 0) {
          for (int i = 0; i < WALL_HEIGHT_PX; ++i) {
            int targetY = y + i;
            // out of bounds
            if (targetY < 0 || targetY >= height) {
              break;
            }
            // dont texture walls over walls
            if (mapLayout[x][targetY] != 0) {
              break;
            }
            Color clr = new Color(WALL_TEXTURED_COLOR).sub(new Color(0x130410FF * (i % 8)));
            wallOverlay.drawPixel(x, targetY, Color.argb8888(clr));
          }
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

  private void createSprites() {

    groundSprite = new Sprite(groundTexture);
    wallSprite = new Sprite(wallTexture);
    wallOverlaySprite = new Sprite(wallOverlayTexture);
  }

  private void updateSprites() {

    Sprite[] sprites = {groundSprite, wallSprite, wallOverlaySprite};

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
