/* (C)2026 */
package com.roo.rogueyard.shared.game.player;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.game.AssetSource;
import com.roo.rogueyard.shared.game.AssetSourceComponent;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.VisualComponent;
import com.roo.rogueyard.shared.game.VisualType;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.PlaySoundEvent;
import com.roo.rogueyard.shared.game.event.TransformPlayerEvent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.physics.VelocityComponent;
import com.roo.rogueyard.shared.game.physics.VelocityFactorComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

/** Handles creating players. */
public final class PlayerFactory {
  private static final float maxHealth = 100;
  private static final float radius = 10;
  private static final float linearDamping = 10;

  private PlayerFactory() {}

  /** Creates the default player entity. */
  public static PlayerEntity createPlayer(CompositeEventBus eventBus) {
    PlayerEntity player = new PlayerEntity(EntityManager.getInstance().claimEntityId());
    player.addComponent(new AssetSourceComponent(AssetSource.PLAYER));
    player.addComponent(new HealthComponent(maxHealth));
    player.addComponent(new TransformComponent(new Vector2(500, 200)));
    player.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    player.addComponent(new VisualComponent(VisualType.PLAYER));
    player.addComponent(new VelocityComponent(new Vector2(0, 0)));
    player.addComponent(new VelocityFactorComponent());

    eventBus.external.publish(
        new TransformPlayerEvent(player.getComponent(TransformComponent.class)));

    // TODO: Create body for player
    /* player.addComponent(new PhysicsBodyComponent(null)); */

    return player;
  }

  /** Returns the player body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    return BodyBlueprint.builderFromCircle(radius)
        .bullet()
        .disableSleep()
        .linearDamping(linearDamping)
        .build();
  }
}
