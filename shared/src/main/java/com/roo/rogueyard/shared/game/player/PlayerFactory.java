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
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.PlayerCreatedEvent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Handles creating players. */
public final class PlayerFactory {
  private static final float maxHealth = 100;
  private static final float radius = 1.2f;

  private PlayerFactory() {}

  /** Creates the default player entity. */
  public static PlayerEntity createPlayer(CompositeEventBus eventBus) {
    PlayerEntity player = new PlayerEntity(EntityManager.getInstance().claimEntityId());
    player.addComponent(new AssetSourceComponent(AssetSource.PLAYER));

    HealthComponent playerHealth = new HealthComponent(maxHealth);
    playerHealth.invincibilityDuration = 0.5f;
    player.addComponent(playerHealth);
    player.addComponent(new TransformComponent(new Vector2()));
    player.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    var transform = new TransformComponent(new Vector2());
    player.addComponent(transform);
    var physicsBody = new PhysicsBodyComponent(bodyBlueprint());
    player.addComponent(physicsBody);
    player.addComponent(new VisualComponent(VisualType.PLAYER));
    player.addComponent(new AllegianceComponent(AllegianceType.FRIENDLY));

    player.setup();

    eventBus.external.publish(new PlayerCreatedEvent(transform, physicsBody));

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
