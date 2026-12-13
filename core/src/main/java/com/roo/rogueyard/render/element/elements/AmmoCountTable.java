/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.render.element.elements;

/* (C)2026 */

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.screens.GameControllerScreen;
import com.roo.rogueyard.shared.game.event.CreateAmmoEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateAmmoEvent;
import com.roo.rogueyard.shared.game.item.Ammo;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import com.roo.rogueyard.shared.game.visual.VisualType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Element on the HUD which displays the player's health. Listens to health update events, updating
 * itself based on the health change if the event belongs to the player entity.
 */
public class AmmoCountTable extends Table {

  private static final Map<VisualType, String> shellIcons =
    new HashMap<>() {
      {
        put(VisualType.SHOTGUN_SHELL, "items/shotgun-shell.png");
      }
    };

  private static Map<Class<? extends Ammo>, TextureRegion> spriteMap = new HashMap<>();
  private static Class<? extends Ammo> currentAmmoType;
  private static final Vector2 scale = new Vector2(4, 4);
  private static Sprite sprite;
  private static int ammoAmount;
  private ArrayList<Table> ammoUnitTables;

  private static final Consumer<UpdateAmmoEvent> updateAmmoListener =
      AmmoCountTable::onUpdateAmmoEvent;
  private static final Consumer<CreateAmmoEvent> createAmmoListener =
      AmmoCountTable::onCreateAmmoEvent;

  public AmmoCountTable() {
    ammoAmount = 0;
    sprite = new Sprite(Assets.getTexture("items/shotgun-shell.png"));

    Stack ammoCountStack = new Stack();
    this.add(ammoCountStack).grow().center();
  }

  public void addSubscribers(GameControllerScreen gameControllerScreen) {
    gameControllerScreen.subscribeToModelEvent(UpdateAmmoEvent.class, updateAmmoListener);
    gameControllerScreen.subscribeToModelEvent(CreateAmmoEvent.class, createAmmoListener);
  }

  public void draw(SpriteBatch batch) {
    for (int i = 0; i < ammoAmount; i++) {
      Sprite ammoIterative = new Sprite(sprite);
      ammoIterative.setX(sprite.getX() - i * (10 + sprite.getWidth()));
      ammoIterative.draw(batch);
    }
  }

  public void updateRelativeSize(int width, int height) {
    float spriteY = sprite.getY();
    sprite.setY(spriteY + height);
  }

  public Vector2 getPosition() {
    return new Vector2(sprite.getX(), sprite.getY());
  }

  public Vector2 getSize() {
    return new Vector2(
        sprite.getHeight() * sprite.getScaleX(), sprite.getWidth() * sprite.getScaleY());
  }

  public Shape2D getHitbox() {
    return new Rectangle(
        sprite.getX() - sprite.getWidth() / 2,
        sprite.getY() - sprite.getWidth(),
        getSize().x / 2,
        getSize().y);
  }

  /**
   * handles UpdateHealthEvent events, which notify that an entity has had their health impacted in
   * some way
   *
   * @param event target UpdateHealthEvent
   */
  private static void onUpdateAmmoEvent(UpdateAmmoEvent event) {
    System.out.println("Updating ammo" + event);
    /*
    if (event.entity().getClass() == PlayerEntity.class) {
      ammoAmount = event.ammoCount();

      if (event.ammoType() != currentAmmoType) {
        selectSpriteOnMap(event.ammoType());
      }
    }
     */
  }

  private static void onCreateAmmoEvent(CreateAmmoEvent event) {
    spriteMap.put(event.ammoType(), new TextureRegion(Assets.getTexture(event.file())));
  }

  /**
   * For elements which use sprite sheets, this can be used to update which sprite in the sprite
   * sheet they use.
   *
   * @param spriteRegion the sprites position in the sprite matrix which should be used to represent
   *     the element
   */
  private static void selectSpriteOnMap(Class<? extends Ammo> ammoType) {
    float spriteX = sprite.getX();
    float spriteY = sprite.getY();
    float spriteScaleX = sprite.getScaleX();
    float spriteScaleY = sprite.getScaleY();
    TextureRegion ammoTextureRegion = spriteMap.get(ammoType);
    if (ammoTextureRegion != null) {
      currentAmmoType = ammoType;
      sprite = new Sprite(ammoTextureRegion);
      sprite.setPosition(spriteX, spriteY);
      sprite.setScale(spriteScaleX, spriteScaleY);
    } else {
      throw new RuntimeException("Could not find ammo texture for ammo %s".formatted(ammoType));
    }
  }
}
