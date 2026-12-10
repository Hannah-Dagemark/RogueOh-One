/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.combat.CollisionCategoryBits;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;

/** Handles creating players. */
public final class PlayerFactory {
  private static final float maxHealth = 100;
  private static final float radius = 1.2f;
  private static final float linearDamping = 10;

  private PlayerFactory() {}

  /** Creates the default player entity. */
  public static PlayerEntity createPlayer(CompositeEventBus eventBus) {
    PlayerEntity player = new PlayerEntity(EntityManager.getInstance().claimEntityId());
    player.addComponent(new AssetSourceComponent(AssetSource.PLAYER));
    player.addComponent(new HealthComponent(maxHealth));
    player.addComponent(new TransformComponent(new Vector2()));
    player.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    player.addComponent(new VisualComponent(VisualType.PLAYER));
    player.addComponent(new AllegianceComponent(AllegianceType.FRIENDLY));

    eventBus.external.publish(
        new TransformPlayerEvent(player.getComponent(TransformComponent.class)));

    return player;
  }

  /** Returns the player body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    return BodyBlueprint.builderFromCircle(radius)
        .bullet()
        .disableSleep()
        .linearDamping(linearDamping)
        .categoryBits(CollisionCategoryBits.PLAYER.mask) // I am ...
        .maskBits((short)~CollisionCategoryBits.PLAYER.mask) // I collide with ... not player
        .build();
  }
}
