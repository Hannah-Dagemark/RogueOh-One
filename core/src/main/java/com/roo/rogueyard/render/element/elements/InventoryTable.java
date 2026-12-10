/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.UpdateInventoryEvent;
import java.util.function.Consumer;

public class InventoryTable extends Table {
  private static final TextureRegion[][] textureSheet =
      TextureRegion.split(Assets.getTexture("player/healthbar-spritesheet.png"), 32, 32);
  private static final Texture inventoryFrame = Assets.getTexture("player/inventory-frame.png");
  private static Image primaryItemImage = new Image();
  private static Image secondaryItemImage = new Image();
  private static Stack inventoryStack;

  private static final Consumer<UpdateInventoryEvent> updateInventoryListener =
      InventoryTable::onUpdateInventoryEvent;

  public InventoryTable() {
    inventoryStack = new Stack();

    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = Assets.getFont("inter.ttf", Assets.FontSize.SMALL);
    labelStyle.fontColor = Color.BLACK;

    Stack primaryStack = new Stack();
    primaryStack.add(primaryItemImage);
    primaryStack.add(new Image(new TextureRegionDrawable(inventoryFrame)));

    Table primaryTable = new Table();
    primaryTable
        .add(primaryStack)
        .expand()
        .top()
        .left()
        .size(Value.percentWidth(0.65f, primaryTable), Value.percentHeight(0.65f, primaryTable));

    Stack secondaryStack = new Stack();
    secondaryStack.add(secondaryItemImage);
    secondaryStack.add(new Image(new TextureRegionDrawable(inventoryFrame)));

    Table secondaryTable = new Table();
    secondaryTable
        .add(secondaryStack)
        .expand()
        .bottom()
        .right()
        .size(
            Value.percentWidth(0.55f, secondaryTable), Value.percentHeight(0.55f, secondaryTable));

    inventoryStack.add(secondaryTable);
    inventoryStack.add(primaryTable);

    this.add(inventoryStack).grow().center();
  }

  public void addSubscribers(GameControllerScreen gameControllerScreen) {
    gameControllerScreen.subscribeToModelEvent(UpdateInventoryEvent.class, updateInventoryListener);
  }

  private static void onUpdateInventoryEvent(UpdateInventoryEvent event) {}
}
