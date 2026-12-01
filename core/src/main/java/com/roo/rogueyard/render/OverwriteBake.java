package com.roo.rogueyard.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;


public class OverwriteBake {
    private final FrameBuffer fbo;
    private final SpriteBatch batch;
    private final Matrix4 projection = new Matrix4();

    public OverwriteBake(int width, int height) {
        this.fbo = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
        this.batch = new SpriteBatch();
        this.projection.setToOrtho2D(0, 0, width, height);
    }

    public Texture bleedUp(Texture base, int dy) {
        int width = base.getWidth();
        int height = base.getHeight();

        FrameBuffer fbo = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
        Matrix4 proj = new Matrix4().setToOrtho2D(0, 0, width, height);
        SpriteBatch batch = new SpriteBatch();

        fbo.begin();
        ScreenUtils.clear(0f, 0f, 0f, 0f, true);

        batch.setProjectionMatrix(proj);
        batch.begin();
        batch.setColor(Color.WHITE); // TODO: change this color

        // batch.setBlendFunction(GL20.GL_ONE, GL20.GL_ZERO);
        // batch.draw(base, 0, 0, width, height);

        // Draw overlay only where source alpha > 0
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        for(int i = 0; i < dy; ++i) {
            batch.draw(base, 0, 0 + i, width, height);
        }

        batch.end();
        fbo.end();
        batch.dispose();

        return fbo.getColorBufferTexture();
    }

    public void dispose() {
        fbo.dispose();
        batch.dispose();
    }
}
