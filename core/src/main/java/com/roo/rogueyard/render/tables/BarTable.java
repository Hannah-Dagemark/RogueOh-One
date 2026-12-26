/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;

/** LibGDX Graphics2d.ui 'Table' element which displays a bar for a currency. */
public abstract class BarTable extends Table implements TableSubscriptionToModel {
  private final TextureRegion[][] textureSheet;
  private final int textureSheetWidth;
  private final int textureCount;
  private Image image;
  private Label label;

  /**
   * Creates a bar table.
   *
   * @param textureSheet The texture sheet to use.
   * @param textureSheetWidth The width of the texture sheet in amount of entries.
   * @param textureCount The amount of textures in the texture sheet.
   * @param startingFilled The filled amount of the bar at creation.
   */
  public BarTable(
      TextureRegion[][] textureSheet,
      int textureSheetWidth,
      int textureCount,
      float startingFilled) {
    this.textureSheet = textureSheet;
    this.textureSheetWidth = textureSheetWidth;
    this.textureCount = textureCount;

    image = new Image(new TextureRegionDrawable(textureSheet[0][0]));
    reselectSprite(startingFilled);

    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = Assets.getDefaultFont(Assets.FontSize.BIG);
    labelStyle.fontColor = Color.WHITE;

    label = new Label("", labelStyle);
    label.setAlignment(Align.center);

    this.add(image).size(Value.percentWidth(1f, this), Value.percentHeight(0.5f, this));
    this.row();
    this.add(label).width(Value.percentWidth(1f, this)).center();
  }

  /**
   * Sets the label text.
   *
   * @param text The text to set to.
   */
  protected void setLabelText(String text) {
    label.setText(text);
  }

  /**
   * Relects the sprite region based on how filled the bar is.
   *
   * @param filled How filled the bar is from 0 to 1.
   */
  protected void reselectSprite(float filled) {
    int i = Math.round(MathUtilities.lerp(0, textureCount - 1, 1 - filled));
    int[] xy = MathUtilities.indexToXY(i, textureSheetWidth);
    Vector2 spriteRegion = new Vector2(xy[1], xy[0]);
    updateBarTextureRegion(spriteRegion);
  }

  /**
   * For elements which use sprite sheets, this can be used to update which sprite in the sprite
   * sheet they use.
   *
   * @param spriteRegion The sprites position in the sprite matrix which should be used to represent
   *     the element.
   */
  private void updateBarTextureRegion(Vector2 spriteRegion) {
    image.setDrawable(
        new TextureRegionDrawable(textureSheet[(int) spriteRegion.x][(int) spriteRegion.y]));
  }
}
