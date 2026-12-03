package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.roo.rogueyard.Assets;

// TODO: lift map up x amount of pixels and render it on top of the old, creating wall effect
// then you could texturize this with tiles and lifting the selected texture x amount of pixels to have
// seamed texturing

// TODO: textures

/**
 * A renderable Map
 */
public class GameRenderableMap implements GameRenderable {

    private Texture mapTexture;
    private int[][] mapLayout;

    // temporary hardcoded colors for ground and walls
    private int WALL_COLOR = 0x090C08FF;
    private int GROUND_COLOR = 0x8A95A5FF;
    private int WALL_TEXTURED_COLOR = 0x757083FF;

    /**
     * Empty constructor uses default Texture Set and an empty map
     */

    public GameRenderableMap() {
        this.mapLayout = createTestMap();
        this.mapTexture = createMapTexture(this.mapLayout);
    }

    public GameRenderableMap(int[][] mapLayout) {
        this.mapLayout = mapLayout;
        this.mapTexture = createMapTexture(this.mapLayout);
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

    // FIX: this is cpu based, should be GPU
    private Texture createMapTexture(int[][] mapLayout) {

        int wallHeightPx = 35; // FIX: this is hardcoded, bad
        int height = mapLayout.length;
        int width = mapLayout[0].length;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);

        // GROUND and WALLS
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int clr = mapLayout[x][y] == 0 ? GROUND_COLOR : WALL_COLOR;
                pixmap.drawPixel(x, y, clr);
            }
        }

        // separate wall into textured and untextured areas
        for (int x = 0; x < width; ++x) {
            for (int y = height - 1; y > 0; --y) {
                // wall over ground pixel
                if (mapLayout[x][y - 1] == 1 && mapLayout[x][y] == 0) {
                    for (int i = 0; i < wallHeightPx; ++i) {
                        int targetY = y + i;
                        // out of bounds
                        if (targetY < 0 || targetY >= height) {
                            break;
                        }
                        // dont texture walls over walls
                        if (mapLayout[x][targetY] != 0) {
                            break;
                        }
                        pixmap.drawPixel(x, targetY, WALL_TEXTURED_COLOR);
                    }
                }
            }
        }
        return new Texture(pixmap);
    }

    public void draw(SpriteBatch batch) {
        // NOTE: small hack for now
        // the map is generated in a lower resolution and then scaled up
        Sprite mapsprite = new Sprite(this.mapTexture);
        mapsprite.scale(4);
        mapsprite.draw(batch);
    }
}
