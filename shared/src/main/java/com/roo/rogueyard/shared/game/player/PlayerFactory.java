/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.CollisionMask.CategoryBits;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageFactorsComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.events.PlayerCreatedEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateInventoryEvent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;
import com.roo.rogueyard.shared.game.world.PreserveBetweenScenesComponent;

/** Handles creating players. */
public final class PlayerFactory {
  private static final float maxHealth = 100;
  private static final float radius = 1.2f;
  private static final int xpRequiredToLevelUp = 50;

  private PlayerFactory() {}

  /** Creates the default player entity. */
  public static PlayerEntity createPlayer(CompositeEventBus eventBus) {
    PlayerEntity player = new PlayerEntity(EntityManager.getInstance().claimEntityId());
    player.addComponent(new AssetSourceComponent(AssetSource.PLAYER));

    HealthComponent playerHealth = new HealthComponent(maxHealth);
    playerHealth.invincibilityDuration = 0.5f;
    player.addComponent(playerHealth);
    var transform = new TransformComponent(new Vector2());
    player.addComponent(transform);
    var physicsBody = new PhysicsBodyComponent(bodyBlueprint());
    player.addComponent(physicsBody);
    player.addComponent(new VisualComponent(VisualType.PLAYER));
    player.addComponent(new LevelComponent(xpRequiredToLevelUp));
    player.addComponent(new DamageFactorsComponent());
    player.addComponent(new AllegianceComponent(AllegianceType.FRIENDLY));
    player.addComponent(new InventoryComponent());
    player.addComponent(new PreserveBetweenScenesComponent());

    player.setup();

    eventBus.external.publish(new PlayerCreatedEvent(transform, physicsBody));
    eventBus.external.publish(
        new UpdateInventoryEvent(player, player.getComponent(InventoryComponent.class)));

    return player;
  }

  /** Returns the player body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    short categoryMask = CollisionMask.builder().only(CategoryBits.PLAYER).build().getMask();

    short collideMask = CollisionMask.builder().allExcept(CategoryBits.PLAYER).build().getMask();

    return BodyBlueprint.builderFromCircle(radius)
        .bullet()
        .disableSleep()
        .categoryBits(categoryMask) // I am ...
        .maskBits(collideMask) // I collide with ... not player
        .build();
  }
}
