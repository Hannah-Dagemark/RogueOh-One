/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.combat.weapon.UseInput;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.EntityItem;
import com.roo.rogueyard.shared.game.item.Usable;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Generic rifle item which shoots many low-damage ranged projectiles at a high rate of fire */
public class Rifle extends EntityItem implements Usable {
  public Rifle() {
    super(WeaponFactory::createRifle);
  }

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.RIFLE;
  }

  @Override
  public String getItemName() {
    return "Rapid-Fire Shooty";
  }

  @Override
  public String getItemDescription() {
    return "There are those who think they can outsmart you. Maybe, maybe. But you've yet to meet"
        + " someone who can outsmart Boolet";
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
