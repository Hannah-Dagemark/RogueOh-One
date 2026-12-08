package com.roo.rogueyard.shared.game.item;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.roo.rogueyard.shared.game.visual.VisualType;

public abstract class Item {
    public Item() {
    }

    public abstract VisualType getItemEntityVisualType();

}
