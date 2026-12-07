package com.roo.rogueyard.render.element;

import com.badlogic.gdx.math.Shape2D;

public interface ButtonElement {
  boolean pressed();
  Shape2D getHitbox();
}
