/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.views.transitions;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.engine.utils.Easing;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;
import com.roo.rogueyard.views.GameView;
import java.util.Arrays;
import java.util.Random;

/** An arrow scene transition with text for the layer. */
class ArrowTransition implements SceneTransition {
  private static final int animationFPS = 12;
  private static final float animationTime = 2f;
  private static final int animationFrameCount = Math.round(animationTime * animationFPS);
  private static final float animationFrameTime = animationTime / animationFrameCount;

  private static final Easing easing = Easing.timeInvert(Easing.easeInOutQuart());

  private static final int width = GameView.horizontalPixelResolution;
  private static final int height = GameView.verticalPixelResolution;
  private static final int maxDistance = width + height;
  private static final int maxDistanceRandomVariation = maxDistance / 100;

  private static final Color BACKGROUND_COLOR = Color.BLACK;
  private static final Color STREAK_COLOR = Color.GRAY;
  private static final Color TEXT_COLOR = Color.WHITE;

  private static final int minStreaks = 8;
  private static final int maxStreaks = 20;
  private static final int minStreakLength = 40;
  private static final int maxStreakLength = 200;

  private final Random random = new Random();

  private final BitmapFont font;

  private Animation<Texture> animation;
  private float stateTime = 0f;
  private boolean started = false;
  private int layer = 0;

  public ArrowTransition() {
    font = Assets.getFont("OSPixelSans.ttf", Assets.FontSize.BIG_TEN);
    animation = createAnimation();
  }

  @Override
  public void start(int layer) {
    started = true;
    stateTime = Float.MIN_VALUE; // Makes inProgress return true even before the first update.
    this.layer = layer;
    animation = createAnimation();
  }

  @Override
  public boolean halfway() {
    return stateTime > animationTime / 2f;
  }

  @Override
  public boolean ended() {
    return stateTime > animationTime;
  }

  @Override
  public boolean inProgress() {
    return stateTime > 0f;
  }

  @Override
  public void setProgress(float t) {
    stateTime = animationTime * t;
  }

  @Override
  public void draw(SpriteBatch batch, float deltaTime) {
    if (!started) {
      return;
    }

    if (ended()) {
      stateTime = 0f;
      started = false;
      return;
    }

    stateTime += deltaTime;

    Texture frame = animation.getKeyFrame(stateTime);
    batch.draw(frame, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
  }

  private Animation<Texture> createAnimation() {
    Texture[] frames = new Texture[animationFrameCount];
    for (int i = 0; i < frames.length; i++) {
      frames[i] = createAnimationFrame(i, animationFrameCount);
    }
    return new Animation<>(animationFrameTime, frames);
  }

  private Texture createAnimationFrame(int frameIndex, int frameCount) {
    float t = easing.apply((float) frameIndex / frameCount);
    Pixmap frame = new Pixmap(width, height, Pixmap.Format.RGBA8888);

    frame.setBlending(Pixmap.Blending.None);

    frame.setColor(0, 0, 0, 0);
    frame.fill();

    int centerX = width / 2;
    int centerY = Math.round(MathUtilities.lerp(-maxDistance * 1.5f, height + maxDistance, t));
    int cutoutOffset = maxDistance;
    int cutoutCenterY = centerY - cutoutOffset;

    IncludedTest backgroundTest =
        (int x, int y) -> {
          int dx = Math.abs(x - centerX);

          boolean inOuter =
              dx + Math.abs(y - centerY)
                  < random.nextInt(
                      maxDistance - maxDistanceRandomVariation,
                      maxDistance + maxDistanceRandomVariation);
          if (!inOuter) {
            return false;
          }

          boolean inCutout =
              dx + Math.abs(y - cutoutCenterY)
                  < random.nextInt(
                      maxDistance - maxDistanceRandomVariation,
                      maxDistance + maxDistanceRandomVariation);

          return !inCutout;
        };

    int backgroundColor = Color.rgba8888(BACKGROUND_COLOR);
    int streakColor = Color.rgba8888(STREAK_COLOR);
    int textColor = Color.rgba8888(TEXT_COLOR);

    IncludedTest streakTest = streakTest(centerY);

    Pixmap fontPixmap = fontPixmap(centerX, height / 2);

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        if (backgroundTest.included(x, y)) {
          if (fontPixmap.getPixel(x, height - y) != 0) {
            frame.drawPixel(x, y, textColor);
          } else if (streakTest.included(x, y)) {
            frame.drawPixel(x, y, streakColor);
          } else {
            frame.drawPixel(x, y, backgroundColor);
          }
        }
      }
    }

    Texture frameTexture = new Texture(frame);
    frame.dispose();
    return frameTexture;
  }

  // Generated with AI
  private IncludedTest streakTest(int centerY) {
    int streakCount = random.nextInt(minStreaks, maxStreaks + 1);
    int[] streakTop = new int[width];
    int[] streakBottom = new int[width];
    Arrays.fill(streakTop, Integer.MAX_VALUE);
    Arrays.fill(streakBottom, Integer.MIN_VALUE);

    for (int i = 0; i < streakCount; i++) {
      int streakX = random.nextInt(width);
      int streakWidth = random.nextInt(1, 4); // 1 to 3 pixels wide
      int streakLength = random.nextInt(minStreakLength, maxStreakLength);

      // Start somewhere around the arrow so the streaks travel with it
      int top = random.nextInt(centerY - maxDistance, centerY + maxDistance);
      int bottom = top + streakLength;

      for (int x = streakX; x < streakX + streakWidth && x < width; x++) {
        // Union with any streak already in this column
        streakTop[x] = Math.min(streakTop[x], top);
        streakBottom[x] = Math.max(streakBottom[x], bottom);
      }
    }

    return (int x, int y) -> y >= streakTop[x] && y <= streakBottom[x];
  }

  // Help from AI
  private Pixmap fontPixmap(int x, int y) {
    FrameBuffer fbo = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    SpriteBatch batch = new SpriteBatch();

    fbo.begin();
    ScreenUtils.clear(0, 0, 0, 0);
    batch.setProjectionMatrix(batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height));
    batch.begin();
    font.draw(
        batch,
        "Layer %d".formatted(layer),
        x,
        Math.round(y + font.getCapHeight() / 2f), // Center on y-axis
        0,
        Align.center,
        false);
    batch.end();

    Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, width, height);
    fbo.end();

    return pixmap;
  }
}
