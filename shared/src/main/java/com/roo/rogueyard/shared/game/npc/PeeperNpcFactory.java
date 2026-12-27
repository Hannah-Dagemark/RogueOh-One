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
import com.roo.rogueyard.shared.game.combat.weapon.UseInput;
import com.roo.rogueyard.shared.game.item.Item;
import com.roo.rogueyard.shared.game.item.WeaponEntityItem;
import com.roo.rogueyard.shared.game.item.items.DoubleBarrelShotgun;
import com.roo.rogueyard.shared.game.item.items.Rifle;
import com.roo.rogueyard.shared.game.item.items.SacredRevolver;
import com.roo.rogueyard.shared.game.item.items.SawedOffDoubleBarrelShotgun;
import com.roo.rogueyard.shared.game.item.items.ScrappyRevolver;
import com.roo.rogueyard.shared.game.item.items.TheFirstRock;
import com.roo.rogueyard.shared.game.item.items.UltraRifle;
import com.roo.rogueyard.shared.game.npc.ecs.AttackBehaviourComponent;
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
public class PeeperNpcFactory implements NpcFactory {
  private static final float baseHealth = 75f;
  private static final float layerHealthFactor = 1.1f;
  private static final float baseXp = 30;
  private static final float layerXpFactor = 1.1f;
  private static final float baseDamage = 30;
  private static final float layerDamageFactor = 1.2f;
  private static final float radius = 3f;
  private static final float linearDamping = 1f;
  private static final float density = 3f;
  private static final Vector2 scale = new Vector2(1f, 1f);
  private static final float acceleration = 30000;
  private static final float maxVelocity = 0.015f;
  private static final WeaponEntityItem peepersBoomstick = new ScrappyRevolver();

  private final Random random;

  /**
   * Creates a new BulkerNpcFactory.
   *
   * @param random The random generator to use.
   */
  public PeeperNpcFactory(Random random) {
    this.random = random;
    peepersBoomstick.onEquip();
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
    enemy.addComponent(new WanderBehaviourComponent(1f, 50f, true));
    enemy.addComponent(new AssetSourceComponent(AssetSource.PEEPER));
    enemy.addComponent(new HealthComponent(health));
    enemy.addComponent(new BaseDamageComponent(DamageTypes.melee(damage)));
    enemy.addComponent(
        new TrackingBehaviourComponent(
            100, this::onLockedTarget, this::onTrackingBrokenWithTarget));
    enemy.addComponent(new VisualComponent(VisualType.PEEPER, true));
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
    Entity peeper = trackerAndTracked.tracker();
    Entity target = trackerAndTracked.tracked();
    Vector2 offset =
        new Vector2(target.getComponent(TransformComponent.class).position)
            .sub(peeper.getComponent(TransformComponent.class).position)
            .setLength(25f);
    Vector2 destination =
        new Vector2(target.getComponent(TransformComponent.class).position).sub(offset);
    peeper.getComponent(WanderBehaviourComponent.class).wanderToPosition(destination, false);
    if (peeper.getComponent(AttackBehaviourComponent.class) != null) {
      peeper.removeComponent(AttackBehaviourComponent.class);
    }
    System.out.println("Peeper " + peeper + " locked onto " + target);
    peeper.addComponent(new AttackBehaviourComponent(target, 3f, this::attackTarget));
  }

  private void onTrackingBrokenWithTarget(
      TrackingBehaviourComponent.TrackerAndTracked trackerAndTracked) {
    Entity peeper = trackerAndTracked.tracker();
    Entity target = trackerAndTracked.tracked();

    if (peeper.getComponent(AttackBehaviourComponent.class) != null) {
      peeper.removeComponent(AttackBehaviourComponent.class);
    }

    peeper
        .getComponent(WanderBehaviourComponent.class)
        .wanderToPosition(target.getComponent(TransformComponent.class).position);
  }

  private void attackTarget(AttackBehaviourComponent.AttackerAndAttacked attackerAndAttacked) {
    System.out.println("Peeper tried to attack!");
    Entity attacker = attackerAndAttacked.attacker();
    Entity attacked = attackerAndAttacked.attacked();
    System.out.println(
        "Attacker position "
            + attacker.getComponent(TransformComponent.class).position
            + "\nAttacked position "
            + attacked.getComponent(TransformComponent.class).position);
    peepersBoomstick.use(
        new UseInput(attacker, attacked.getComponent(TransformComponent.class).position));
  }
}
