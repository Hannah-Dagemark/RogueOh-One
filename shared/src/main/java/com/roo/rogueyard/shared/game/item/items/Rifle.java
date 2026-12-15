/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.item.InventoryType;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.Usable;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Generic rifle item which shoots many low-damage ranged projectiles at a high rate of fire */
public class Rifle extends Item implements Usable {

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
    return "There are those who think they can outsmart you. Maybe, maybe. But you've yet to meet someone who can outsmart Boolet";
  }

  @Override
  public InventoryType getInventoryType() {
    return InventoryType.HELD;
  }

  @Override
  public boolean use(Entity usedByEntity, Vector2 usedDirectionPosition) {

    Vector2 position = usedByEntity.getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(usedDirectionPosition).sub(position).nor();

    Entity bullet = EntityManager.getInstance().createEntity();
    bullet.addComponent(
        new TransformComponent(
            new Vector2(position).add(direction.scl(2f)),
            new Vector2(1f, 1f),
            direction.angleDeg()));

    short categoryMask =
        CollisionMask.builder().only(CollisionMask.CategoryBits.PLAYER).build().getMask();

    short collideMask =
        CollisionMask.builder().allExcept(CollisionMask.CategoryBits.PLAYER).build().getMask();

    bullet.addComponent(
        new PhysicsBodyComponent(
            BodyBlueprint.builderFromCircle(0.3f)
                .bullet()
                .initialVelocity(new Vector2(direction).scl(100f))
                .categoryBits(categoryMask)
                .maskBits(collideMask)
                .build()));

    bullet.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 2f, 0, 0)));
    bullet.addComponent(new VisualComponent(VisualType.BULLET));
    bullet.addComponent(new BulletComponent());

    return true;
  }
}
