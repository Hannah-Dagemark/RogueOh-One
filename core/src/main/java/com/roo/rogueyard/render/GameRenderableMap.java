package com.roo.rogueyard.render;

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
    private TextureRegion selectedTile;
    private double[][] mapLayout;

    /**
     * Empty constructor uses default Texture Set and an empty map
     */

    public GameRenderableMap() {
        tileMap = Assets.getTexture("map_test.png");

        selectTile(0, 256, 32);
    }

    /**
     * select a tile from the tilemap
     */
    private TextureRegion selectTile(int tileIndex, int dimension, int tileSize) {

        TextureRegion region = null;

        int tileX = (tileIndex * (dimension / tileSize)) % (dimension / tileSize);
        int tileY = tileIndex / dimension;
        // TODO: Tests for tileX and tileY numbers

        if (tileMap != null) {
            region = new TextureRegion(tileMap, tileX, tileY, tileSize, tileSize);
        } else {
            throw new NullPointerException("[Map Rendering] : failed to select tile, map texture not initialized");
        }
        return region;
    }

    private void debugDrawMap() {

    }

    public void draw(SpriteBatch batch) {

        for (int x = 0; x < mapLayout.length; ++x) {
            for (int y = 0; y < mapLayout[0].length; ++y) {

                if((int)mapLayout[x][y] == 0) {
                } else {

                }

            }
        }
    }
}
