package com.roo.rogueyard.render;

import java.awt.Color;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.roo.rogueyard.Assets;

/**
 * A renderable Map
 * TODO: I guess this should inherit from GameRenderable but for now this works
 */
public class GameRenderableMap implements GameRenderable {

    private Texture tileMap; // A 256x256 square tile map
    private Texture debugMap;
    private TextureRegion selectedTile;
    private double[][] mapLayout;

    /**
     * Empty constructor uses default Texture Set and an empty map
     */

    // WARN: temporary debug constructor
    public GameRenderableMap() {

        int mapSize = 1024;
        mapLayout = new double[mapSize][mapSize];
        tileMap = Assets.getTexture("map_test.png");

        selectTile(0, 256, 32);

        // WARN:
        for (int i = 0; i < mapLayout.length; ++i) {
            mapLayout[i][0] = 1;
            mapLayout[0][i] = 1;

            mapLayout[i][mapLayout.length - 1] = 1;
            mapLayout[mapLayout.length - 1][i] = 1;
        }

        constructDebugMap();
    }

    // FIX: right now, tilemap assumes that tilemap is always 256x256 with 32 px size tiles
    // SOLUTION: create a class TileMap to allow all types of sizes of maps and squares
    public GameRenderableMap(double[][] mapLayout) {

        tileMap = Assets.getTexture("map_test.png");
        selectTile(0, 256, 32);
        constructDebugMap();

    }

    public GameRenderableMap(double[][] mapLayout, Texture tileMap) {

        this.tileMap = tileMap;
        selectTile(0, 256, 32);
        constructDebugMap();

    }

    /**
     * select a tile from the tilemap
     */
    // TODO: Tests that this actually selects correct tile
    private TextureRegion selectTile(int tileIndex, int dimension, int tileSize) {

        TextureRegion region = null;

        int tileX = (tileIndex * (dimension / tileSize)) % (dimension / tileSize);
        int tileY = tileIndex / dimension;


        if (tileMap != null) {
            region = new TextureRegion(tileMap, tileX, tileY, tileSize, tileSize);
        } else {
            throw new NullPointerException("[Map Rendering] : failed to select tile, map texture not initialized");
        }
        return region;
    }

    /**
     * construct a debug map that matches the resolution of the game map
     * (This is useful to compare how the tiled result compares to the actual map)
     */
    private void constructDebugMap() {
        int height = mapLayout.length;
        int width = mapLayout[0].length;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                Color clr = mapLayout[x][y] == 0 ? Color.black : Color.white;
                pixmap.drawPixel(x, y, clr.getRGB());
            }
        }

        Texture pixTexture = new Texture(pixmap);
        pixTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        System.out.println(pixTexture);

        this.debugMap = pixTexture;

        pixmap.dispose();
    }

    public void draw(SpriteBatch batch) {

        // TODO: make dbgMap a transparent overlay or a toggle
        batch.draw(debugMap, 0, 0);

        // TODO: algorithm for bleeding pixels down, creating the wall effect
        // TODO: algorithm fill ground with ground tiles and walls with wall tiles. Covered walls should probably be black

        for (int x = 0; x < mapLayout.length; ++x) {
            for (int y = 0; y < mapLayout[0].length; ++y) {

                if ((int) mapLayout[x][y] == 0) {
                } else {

                }

            }
        }
    }
}
