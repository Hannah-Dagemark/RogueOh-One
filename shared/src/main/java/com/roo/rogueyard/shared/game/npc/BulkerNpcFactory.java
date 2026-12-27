/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.npc;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.utils.RandomCollection;
import com.roo.rogueyard.shared.game.asset.AssetSource;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceType;
import com.roo.rogueyard.shared.game.combat.CollisionMask;
import com.roo.rogueyard.shared.game.combat.CollisionMask.CategoryBits;
import com.roo.rogueyard.shared.game.combat.DeathComponent;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageTypes;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.items.DoubleBarrelShotgun;
import com.roo.rogueyard.shared.game.item.items.Rifle;
import com.roo.rogueyard.shared.game.item.items.SacredRevolver;
import com.roo.rogueyard.shared.game.item.items.SawedOffDoubleBarrelShotgun;
import com.roo.rogueyard.shared.game.item.items.ScrappyRevolver;
import com.roo.rogueyard.shared.game.item.items.TheFirstRock;
import com.roo.rogueyard.shared.game.item.items.UltraRifle;
import com.roo.rogueyard.shared.game.npc.ecs.HuntBehaviourComponent;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourComponent;
import com.roo.rogueyard.shared.game.npc.ecs.WanderBehaviourComponent;
import com.roo.rogueyard.shared.game.npc.ecs.XpComponent;
import com.roo.rogueyard.shared.game.physics.BodyBlueprint;
import com.roo.rogueyard.shared.game.physics.PhysicsBodyComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.visual.VisualComponent;
import com.roo.rogueyard.shared.game.visual.VisualType;
import com.roo.rogueyard.shared.game.world.WorldManager;
import java.util.Optional;
import java.util.Random;

/**
 * Generic enemy Npc factory, which produces an enemy somewhere in the middle of the screen ( when
 * fullscreen ) which chases the player when it gets within range. At the moment, a good baseline
 * and template for expansion. Maybe a good future superclass to unify 'enemy' functionality and
 * structuring.
 */
public class BulkerNpcFactory implements NpcFactory {
  private static final float baseHealth = 100f;
  private static final float layerHealthFactor = 1.1f;
  private static final float baseXp = 25;
  private static final float layerXpFactor = 1.1f;
  private static final float baseDamage = 15;
  private static final float layerDamageFactor = 1.1f;
  private static final float radius = 3f;
  private static final float linearDamping = 1f;
  private static final float density = 3f;
  private static final Vector2 scale = new Vector2(1f, 1f);
  private static final float acceleration = 30000;
  private static final float maxVelocity = 0.01f;

  private final Random random;

  /**
   * Creates a new BulkerNpcFactory.
   *
   * @param random The random generator to use.
   */
  public BulkerNpcFactory(Random random) {
    this.random = random;
  }

  @Override
  public Entity createNPC(Vector2 position) {
    int layer = WorldManager.getInstance().getCurrentLayerNumber();
    float health = baseHealth * (float) Math.pow(layerHealthFactor, layer);
    int xp = Math.round(baseXp * (float) Math.pow(layerXpFactor, layer));
    int damage = Math.round(baseDamage * (float) Math.pow(layerDamageFactor, layer));

    Entity enemy = EntityManager.getInstance().createEntity();
    enemy.addComponent(new TransformComponent(position, scale, 0f));
    enemy.addComponent(new PhysicsBodyComponent(bodyBlueprint()));
    enemy.addComponent(new WanderBehaviourComponent());
    enemy.addComponent(new AssetSourceComponent(AssetSource.BULKER));
    enemy.addComponent(new HealthComponent(health));
    enemy.addComponent(new BaseDamageComponent(DamageTypes.melee(damage)));
    enemy.addComponent(
        new TrackingBehaviourComponent(50, this::onLockedTarget, this::onTrackingBrokenWithTarget));
    enemy.addComponent(new VisualComponent(VisualType.ENEMY, true));
    enemy.addComponent(new XpComponent(xp));
    enemy.addComponent(new AllegianceComponent(AllegianceType.HOSTILE));
    enemy.addComponent(new DeathComponent(onDeath(enemy)));
    return enemy;
  }

  /** Returns the enemy body blueprint. */
  private static BodyBlueprint bodyBlueprint() {
    short categoryMask = CollisionMask.builder().only(CategoryBits.HOSTILES).build().getMask();

    short collideMask = CollisionMask.builder().build().getMask();

    return BodyBlueprint.builderFromCircle(radius)
        .linearDamping(linearDamping)
        .density(density)
        .categoryBits(categoryMask) // I am ...
        .maskBits(collideMask) // I collide with ...
        .build();
  }

  /** What happens on the death of this enemy. */
  private Runnable onDeath(Entity enemy) {
    return () -> {
      int layer = WorldManager.getInstance().getCurrentLayerNumber();
      var rc =
          new RandomCollection<Optional<Item>>(random)
              .add(1000, Optional.empty())
              .add(10 * layer, Optional.of(new DoubleBarrelShotgun()))
              .add(10 * layer, Optional.of(new Rifle()))
              .add(2 * (layer - 5), Optional.of(new SawedOffDoubleBarrelShotgun()))
              .add(2 * (layer - 5), Optional.of(new UltraRifle()))
              .add(2000 - 200 * layer, Optional.of(new ScrappyRevolver()))
              .add(2 * (layer - 5), Optional.of(new SacredRevolver()))
              .add(0.5 * (layer - 5), Optional.of(new TheFirstRock()));
      Optional<Item> item = rc.next();
      if (item.isPresent()) {
        WorldManager.getInstance()
            .getCurrentLayer()
            .dropItemOntoLayer(item.get(), enemy.getComponent(TransformComponent.class).position);
      }
    };
  }

  private void onLockedTarget(TrackingBehaviourComponent.TrackerAndTracked trackerAndTracked) {
    Entity bulker = trackerAndTracked.tracker();
    Entity target = trackerAndTracked.tracked();
    if (bulker.getComponent(HuntBehaviourComponent.class) != null) {
      bulker.removeComponent(HuntBehaviourComponent.class);
    }
    if (bulker.getComponent(WanderBehaviourComponent.class).wanderTargetPosition != null) {
      bulker.getComponent(WanderBehaviourComponent.class).wanderTargetPosition = null;
    }
    bulker.addComponent(new HuntBehaviourComponent(target, acceleration, maxVelocity));
  }

  private void onTrackingBrokenWithTarget(
      TrackingBehaviourComponent.TrackerAndTracked trackerAndTracked) {
    Entity bulker = trackerAndTracked.tracker();
    Entity target = trackerAndTracked.tracked();

    bulker.getComponent(WanderBehaviourComponent.class).wanderTargetPosition =
        target.getComponent(TransformComponent.class).position;
    bulker.removeComponent(HuntBehaviourComponent.class);
  }
}
