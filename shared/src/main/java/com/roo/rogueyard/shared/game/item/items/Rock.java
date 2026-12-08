package com.roo.rogueyard.shared.game.item.items;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.visual.VisualType;

public class Rock extends Item {

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.ROCK;
  }
}
