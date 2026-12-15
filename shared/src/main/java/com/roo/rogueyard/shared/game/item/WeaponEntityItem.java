package com.roo.rogueyard.shared.game.item;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityFactory;
import com.roo.rogueyard.shared.game.combat.weapon.UseInput;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;

/** An item that has a representing weapon entity that is spawned upon equpping the item. */
public abstract class WeaponEntityItem extends EntityItem implements Usable {
  /**
   * Create a WeaponEntityItem.
   *
   * @param factory The factory to used to create the entity this item represents.
   */
  public WeaponEntityItem(EntityFactory factory) {
    super(factory);
  }

  @Override
  public boolean use(Entity usedByEntity, Vector2 usedDirectionPosition) {
    if (entity == null) {
      return false;
    }

    entity.getComponent(WeaponComponent.class).ctx.useInput =
        new UseInput(usedByEntity, usedDirectionPosition);

    return true;
  }
}
