package com.roo.rogueyard.shared.game.item;

import com.badlogic.gdx.graphics.g2d.Sprite;

public abstract class Item {
    public Sprite sprite;
    public Item(Sprite sprite) {
        this.sprite = sprite;
    }
}
