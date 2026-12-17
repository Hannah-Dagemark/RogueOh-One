/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.item.items;

import com.roo.rogueyard.shared.game.combat.weapon.weapons.WeaponFactory;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** A rifle which shoots many low-damage ranged projectiles at a high rate of fire. */
public class Rifle extends WeaponEntityItem {
  public Rifle() {
    super(WeaponFactory::createRifle);
  }

  private static final float RIFLE_DAMAGE = 2f;
  private static final float INITIAL_VELOCITY_SCALAR = 100f;
  private static final float PHYSICS_RADIUS = 0.3f;
  private static final float SPAWN_DISTANCE_FROM_PLAYER = 0.5f;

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
  public boolean use(Entity usedByEntity, Vector2 usedDirectionPosition) {

    Vector2 position = usedByEntity.getComponent(TransformComponent.class).position;
    Vector2 direction = new Vector2(usedDirectionPosition).sub(position).nor();

    Entity bullet = EntityManager.getInstance().createEntity();
    bullet.addComponent(
        new TransformComponent(
            new Vector2(position).add(direction.scl(SPAWN_DISTANCE_FROM_PLAYER)),
            new Vector2(1f, 1f),
            direction.angleDeg()));

    short categoryMask =
        CollisionMask.builder().only(CollisionMask.CategoryBits.PLAYER).build().getMask();

    short collideMask =
        CollisionMask.builder().allExcept(CollisionMask.CategoryBits.PLAYER).build().getMask();

    bullet.addComponent(
        new PhysicsBodyComponent(
            BodyBlueprint.builderFromCircle(PHYSICS_RADIUS)
                .bullet()
                .initialVelocity(new Vector2(direction).scl(INITIAL_VELOCITY_SCALAR))
                .categoryBits(categoryMask)
                .maskBits(collideMask)
                .build()));

    bullet.addComponent(new BaseDamageComponent(new DamageTypes(0, 0, RIFLE_DAMAGE, 0, 0)));
    bullet.addComponent(new VisualComponent(VisualType.BULLET));
    bullet.addComponent(new BulletComponent());

    return true;
  }
}
