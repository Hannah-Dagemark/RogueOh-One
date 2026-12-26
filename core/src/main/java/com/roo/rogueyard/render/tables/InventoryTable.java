/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.tables;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.event.GameEventBus;
import com.roo.rogueyard.shared.game.event.events.UpdateInventoryEvent;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.visual.VisualType;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * LibGDX Graphics2d.ui 'Table' based Inventory element which displays the player inventory and
 * hotbar. Stores the different Icons used for items when in the player's inventory, and changes
 * icons using Inventory Update Events.
 */
public class InventoryTable extends Table implements TableSubscriptionToModel {
  private static String EMPTY_TEXT = "Fist";

  /**
   * Map which stores the corresponding texture path to the icon for each VisualType. Remember to
   * put new icons in here when you add new Visual Types!
   */
  private static final Map<VisualType, String> itemIcons =
      new HashMap<>() {
        {
          put(VisualType.ROCK, "items/rock.png");
          put(VisualType.THE_FIRST_ROCK, "items/the-first-rock.png");
          put(VisualType.SCRAPPY_REVOLVER, "items/scrappy-revolver.png");
          put(VisualType.SACRED_REVOLVER, "items/sacred-revolver.png");
          put(VisualType.RIFLE, "items/rifle.png");
          put(VisualType.ULTRA_RIFLE, "items/ultra-rifle.png");
          put(VisualType.DOUBLE_BARREL_SHOTGUN, "items/double-barrel-shotgun.png");
          put(
              VisualType.SAWED_OFF_DOUBLE_BARREL_SHOTGUN,
              "items/sawed-off-double-barrel-shotgun.png");
        }
      };

  private static final Texture inventoryFrame = Assets.getTexture("player/inventory-frame.png");
  private static Image primaryItemIcon = new Image();
  private static Image secondaryItemIcon = new Image();
  private static Label itemTitleLabel;

  private static final Consumer<UpdateInventoryEvent> updateInventoryListener =
      InventoryTable::onUpdateInventoryEvent;

  public InventoryTable() {
    Label.LabelStyle titleStyle = new Label.LabelStyle();
    titleStyle.font = Assets.getDefaultFont(Assets.FontSize.BIG);
    titleStyle.fontColor = Color.WHITE;
    itemTitleLabel = new Label(EMPTY_TEXT, titleStyle);
    itemTitleLabel.setAlignment(Align.center);
    this.add(itemTitleLabel).top();
    this.row();

    Stack inventoryStack = new Stack();

    Stack primaryStack = new Stack();
    primaryStack.add(primaryItemIcon);
    primaryStack.add(new Image(new TextureRegionDrawable(inventoryFrame)));

    Table primaryTable = new Table();
    primaryTable
        .add(primaryStack)
        .expand()
        .top()
        .left()
        .size(Value.percentWidth(0.65f, primaryTable), Value.percentHeight(0.65f, primaryTable));

    Stack secondaryStack = new Stack();
    secondaryStack.add(secondaryItemIcon);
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

  @Override
  public void addSubscribers(GameEventBus gameEventBus) {
    gameEventBus.subscribe(UpdateInventoryEvent.class, updateInventoryListener);
  }

  private static void onUpdateInventoryEvent(UpdateInventoryEvent event) {
    Item primary = event.inventoryComponent().getPrimary();
    if (primary != null) {
      if (itemIcons.containsKey(primary.getItemEntityVisualType())) {
        primaryItemIcon.setDrawable(
            new TextureRegionDrawable(
                Assets.getTexture(itemIcons.get(primary.getItemEntityVisualType()))));
      } else {
        throw new RuntimeException(
            "Could not find drawable icon for primary item visual type "
                + primary.getItemEntityVisualType());
      }
      if (primary.getItemName() != null) {
        itemTitleLabel.setText(primary.getItemName());
      }
    } else {
      primaryItemIcon.setDrawable(null);
      itemTitleLabel.setText(EMPTY_TEXT);
    }
    Item secondary = event.inventoryComponent().getSecondary();
    if (secondary != null) {
      if (itemIcons.containsKey(secondary.getItemEntityVisualType())) {
        secondaryItemIcon.setDrawable(
            new TextureRegionDrawable(
                Assets.getTexture(itemIcons.get(secondary.getItemEntityVisualType()))));
      } else {
        throw new RuntimeException(
            "Could not find drawable icon for secondary item visual type "
                + secondary.getItemEntityVisualType());
      }
    } else {
      secondaryItemIcon.setDrawable(null);
    }
  }
}
