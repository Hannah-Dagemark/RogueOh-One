/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.item.InventoryType;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.Usable;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/**
 * The humble rock, a basic item which spawns on the layer floor. It can be picked up and chucked at
 * enemies for great damage, but is used up when thrown.
 */
public class Rock extends Item implements Usable {

  @Override
  public VisualType getItemEntityVisualType() {
    return VisualType.ROCK;
  }

  @Override
  public String getItemName() {
    return "A trusty rock";
  }

  @Override
  public String getItemDescription() {
    return "It may just be a rock, but a rock can do a lot. Pretty good for throwing at things.";
  }

  @Override
  public InventoryType getInventoryType() {
    return InventoryType.HELD;
  }

  @Override
  public boolean use(Entity usedByEntity, Vector2 usedDirectionPosition) {
    Vector2 position = usedByEntity.getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(usedDirectionPosition).sub(position).nor();

    Entity rockProjectile = EntityManager.getInstance().createEntity();
    rockProjectile.addComponent(
        new TransformComponent(
            new Vector2(position).add(direction.scl(2f)),
            new Vector2(1f, 1f),
            direction.angleDeg()));
    rockProjectile.addComponent(
        new PhysicsBodyComponent(
            BodyBlueprint.builderFromCircle(0.5f)
                .bullet()
                .initialVelocity(new Vector2(direction).scl(100f))
                .categoryBits((short) 0b000000000000010)
                .maskBits((short) 0b111111111111101)
                .build()));
    rockProjectile.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, 50f, 0, 0)));
    rockProjectile.addComponent(new VisualComponent(VisualType.BULLET));
    rockProjectile.addComponent(new BulletComponent());

    usedByEntity.getComponent(InventoryComponent.class).expendPrimary(usedByEntity);
    return true;
  }
}
