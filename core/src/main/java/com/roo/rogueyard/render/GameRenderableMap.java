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
    private double[][] mapLayout;
    private Texture wallTexture;
    private int wallHeight = 25;
    /**
     * Empty constructor uses default Texture Set and an empty map
     */

    // WARN: temporary debug constructor
    public GameRenderableMap() {

        this.mapLayout = createTestMap();
        this.mapTexture = createMapTexture(this.mapLayout);
        this.wallTexture = createWallTexture(this.mapTexture);
    }

    public GameRenderableMap(double[][] mapLayout) {

        this.mapLayout = mapLayout;
        this.mapTexture = createMapTexture(this.mapLayout);
        this.wallTexture = createWallTexture(this.mapTexture);

    }

    private double[][] createTestMap() {
        int mapSize = 512;
        double[][] mapLayout = new double[mapSize][mapSize];

        // WARN:
        for (int i = 0; i < mapLayout.length; ++i) {
            mapLayout[i][0] = 1;
            mapLayout[0][i] = 1;
            mapLayout[i][i] = 1;

            mapLayout[i][mapLayout.length - 1] = 1;
            mapLayout[mapLayout.length - 1][i] = 1;
        }
        return mapLayout;
    }

    /**
     * construct a debug map that matches the resolution of the game map
     * (This is useful to compare how the tiled result compares to the actual map)
     */
    private Texture createMapTexture(double[][] mapLayout) {
        int height = mapLayout.length;
        int width = mapLayout[0].length;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int clr = mapLayout[x][y] == 0 ? Color.argb8888(0, 0, 0, 0) : Color.argb8888(1, 1, 1, 1); // trans =
                                                                                                          // wall
                pixmap.drawPixel(x, y, clr);
            }
        }

        Texture pixTexture = new Texture(pixmap);
        pixTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        pixmap.dispose();
        return pixTexture;
    }

    private Texture createWallTexture(Texture mapTexture) {

        Texture wallTexture;

        int w = mapTexture.getWidth();
        int h = mapTexture.getHeight();
        OverwriteBake baker = new OverwriteBake(w, h);

        wallTexture = baker.bleedUp(mapTexture, wallHeight);
        // OpenGL flips the texture so we have to flip it back :)

        return wallTexture;

    }

    public void draw(SpriteBatch batch) {

        // draw ground
        batch.draw(this.mapTexture, 0, 0);

        // draw walls
        // Have to flip because OpenGL flips x-axis for some reason
        Sprite wallSprite = new Sprite(this.wallTexture);
        wallSprite.flip(true, false);
        batch.draw(wallSprite, 0, 0);

    }
}
