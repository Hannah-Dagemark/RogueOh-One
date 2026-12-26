/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game;

import com.badlogic.gdx.math.Vector2;
import com.roo.rogueyard.shared.engine.ecs.ComponentManager;
import com.roo.rogueyard.shared.engine.ecs.ECSManager;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.engine.ecs.EntityManager;
import com.roo.rogueyard.shared.engine.ecs.SystemManager;
import com.roo.rogueyard.shared.engine.utils.seed.PseudoSeed;
import com.roo.rogueyard.shared.game.asset.AssetSourceComponent;
import com.roo.rogueyard.shared.game.combat.AllegianceComponent;
import com.roo.rogueyard.shared.game.combat.BulletComponent;
import com.roo.rogueyard.shared.game.combat.CreatedByComponent;
import com.roo.rogueyard.shared.game.combat.DeathComponent;
import com.roo.rogueyard.shared.game.combat.HealthComponent;
import com.roo.rogueyard.shared.game.combat.HealthSystem;
import com.roo.rogueyard.shared.game.combat.ResistanceSystem;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.combat.damage.DamageFactorsComponent;
import com.roo.rogueyard.shared.game.combat.weapon.WeaponComponent;
import com.roo.rogueyard.shared.game.event.CompositeEventBus;
import com.roo.rogueyard.shared.game.event.GameEventBus;
import com.roo.rogueyard.shared.game.event.events.CreateVisualLayerEvent;
import com.roo.rogueyard.shared.game.event.events.DescendEvent;
import com.roo.rogueyard.shared.game.event.events.GameOverEvent;
import com.roo.rogueyard.shared.game.event.events.GamePausedEvent;
import com.roo.rogueyard.shared.game.event.events.GameReturnToMenuEvent;
import com.roo.rogueyard.shared.game.event.events.PlayMusicEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateAmmoEvent;
import com.roo.rogueyard.shared.game.event.events.UpdateHealthEvent;
import com.roo.rogueyard.shared.game.item.InventoryComponent;
import com.roo.rogueyard.shared.game.item.items.ShotgunShell;
import com.roo.rogueyard.shared.game.npc.ecs.HuntBehaviourSystem;
import com.roo.rogueyard.shared.game.npc.ecs.TrackingBehaviourSystem;
import com.roo.rogueyard.shared.game.npc.ecs.XpComponent;
import com.roo.rogueyard.shared.game.physics.PhysicsSystem;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.physics.VelocityFactorSystem;
import com.roo.rogueyard.shared.game.physics.VelocitySystem;
import com.roo.rogueyard.shared.game.player.LevelSystem;
import com.roo.rogueyard.shared.game.player.PlayerEntity;
import com.roo.rogueyard.shared.game.player.PlayerFactory;
import com.roo.rogueyard.shared.game.sound.MusicTrack;
import com.roo.rogueyard.shared.game.statemachine.StateMachineSystem;
import com.roo.rogueyard.shared.game.visual.VisualSystem;
import com.roo.rogueyard.shared.game.world.PreserveBetweenScenesComponent;
import com.roo.rogueyard.shared.game.world.WorldManager;

/** Holds the game state. */
public final class GameModel implements PlayerInputMethods, UIModelInputMethods {
  private static final CompositeEventBus eventBus = new CompositeEventBus();

  private Entity[] enemies;
  private final PlayerEntity player;
  private final PseudoSeed seed;
  private Vector2 movementInput = new Vector2();
  private Vector2 pointerPositionInput = new Vector2();
  private Vector2 relatvePointerPosition = new Vector2();
  private boolean pointerDownInput;
  private boolean playerActionInput;
  private boolean playerSwapSlotsInput;
  private boolean dashInput;
  private boolean paused;
  private boolean descendNextFrame;

  /** Creates a new game model. */
  public GameModel() {
    this(12345);
  }

  public GameModel(int gameSeed) {
    seed = new PseudoSeed(gameSeed);
    initComponents();
    initSystems();
    initWorld();

    player = PlayerFactory.createPlayer(eventBus);
    initItems();

    eventBus.external.publish(new PlayMusicEvent(MusicTrack.BANJOES, 0.3f, true)); // adds music :D

    eventBus.internal.subscribe(DescendEvent.class, this::onDescend);

    player.positionPlayerInDescent(WorldManager.getInstance().getCurrentLayer());

    // NOTE: Placeholder
    eventBus.external.publish(
        new UpdateHealthEvent(player, player.getComponent(HealthComponent.class)));
  }

  /** Sets up all ECS components that don't have a primary system that initialises them. */
  private void initComponents() {
    ComponentManager.getInstance().registerComponent(TransformComponent.class);
    ComponentManager.getInstance().registerComponent(BulletComponent.class);
    ComponentManager.getInstance().registerComponent(BaseDamageComponent.class);
    ComponentManager.getInstance().registerComponent(InventoryComponent.class);
    ComponentManager.getInstance().registerComponent(AllegianceComponent.class);
    ComponentManager.getInstance().registerComponent(AssetSourceComponent.class);
    ComponentManager.getInstance().registerComponent(XpComponent.class);
    ComponentManager.getInstance().registerComponent(DamageFactorsComponent.class);
    ComponentManager.getInstance().registerComponent(PreserveBetweenScenesComponent.class);
    ComponentManager.getInstance().registerComponent(DeathComponent.class);
    ComponentManager.getInstance().registerComponent(CreatedByComponent.class);
  }

  /** Sets up all ECS systems. */
  private void initSystems() {
    // Order here is the order systems are executed in.
    new StateMachineSystem<>(WeaponComponent.class);
    new ResistanceSystem();
    new HealthSystem(eventBus);
    new PhysicsSystem();
    new TrackingBehaviourSystem();
    new HuntBehaviourSystem();
    new VelocitySystem();
    new VelocityFactorSystem();
    new VisualSystem(eventBus);
    new LevelSystem(eventBus);
  }

  private void initWorld() {
    WorldManager.getInstance().setSeed(seed);
    WorldManager.getInstance().generateNewMap();
    WorldManager.getInstance().initializeMap();

    sendCreateVisualEvent();
  }

  private void sendCreateVisualEvent() {
    eventBus.external.publish(
        new CreateVisualLayerEvent(
            WorldManager.getInstance().getCurrentLayer(),
            WorldManager.getInstance().getCurrentLayerNumber()));
  }

  private void initItems() {
    eventBus.external.publish(new UpdateAmmoEvent(player, ShotgunShell.class, 5));
  }

  /** Set the input vector that controls which direction the player moves. */
  public void setMovementInput(Vector2 movementInput) {
    this.movementInput = new Vector2(movementInput).nor();
  }

  /** Set the input vector that controls where the pointer is. */
  public void setPointerPositionInput(Vector2 pointerPositionInput) {
    this.pointerPositionInput = new Vector2(pointerPositionInput);

    var playerTransform = player.getComponent(TransformComponent.class);
    // Player might have been destroyed
    if (playerTransform != null) {
      relatvePointerPosition = new Vector2(pointerPositionInput).sub(playerTransform.position);
    }
  }

  /** Set the pointer down input. */
  public void setPointerDownInput(boolean pointerDownInput) {
    this.pointerDownInput = pointerDownInput;
  }

  /** Set the input to try to dash the next update. */
  public void dashInput() {
    dashInput = true;
  }

  /** Set the input to try to do a player action the next update. */
  public void playerActionInput() {
    playerActionInput = true;
  }

  /** Set the input to swap the player weapon slots the next update. */
  public void playerSwapSlotsInput() {
    playerSwapSlotsInput = true;
  }

  /**
   * Returns the game event bus that can be used to send and receive events from the GameModel to
   * the GameView.
   */
  public GameEventBus getExternalEventBus() {
    return eventBus.external;
  }

  public GameEventBus getSystemEventBus() {
    return eventBus.system;
  }

  /** Update the game state. */
  public void update(float deltaTime) {
    if (paused) {
      eventBus.system.dispatch();
      return;
    }

    if (player.getComponent(TransformComponent.class) == null) {
      eventBus.external.publish(new GameOverEvent());
      eventBus.external.dispatch();
      return;
    }

    if (descendNextFrame) {
      descendNextFrame = false;
      descend();
    }

    applyInput(deltaTime);

    ECSManager.getInstance().update(deltaTime);

    eventBus.internal.dispatch();
    eventBus.external.dispatch();
    eventBus.system.dispatch();
  }

  /**
   * Pauses the game model. Calls to update will not do anything while paused. Does nothing if it is
   * already paused.
   */
  public void pause() {
    paused = true;
    eventBus.system.publish(new GamePausedEvent(paused));
  }

  /** Unpauses the game model. Does nothing if it is not paused. */
  public void unpause() {
    paused = false;
    eventBus.system.publish(new GamePausedEvent(paused));
  }

  /** Switches the state of the game from paused to unpaused, and vice versa */
  public void changePauseState() {
    paused = !paused;
    eventBus.system.publish(new GamePausedEvent(paused));
  }

  /** Return to game title menu */
  public void returnToMenu() {
    eventBus.system.publish(new GameReturnToMenuEvent());
  }

  /**
   * If the game model is paused.
   *
   * @return If it is paused.
   */
  public boolean paused() {
    return paused;
  }

  private void onDescend(DescendEvent event) {
    descendNextFrame = true;
  }

  private void descend() {
    WorldManager.getInstance().getCurrentMap().descendLayer();
    var layer = WorldManager.getInstance().getCurrentLayer();
    eventBus.external.publish(
        new CreateVisualLayerEvent(layer, WorldManager.getInstance().getCurrentLayerNumber()));
    player.positionPlayerInDescent(layer);
  }

  /** Apply the current input to the game state. */
  private void applyInput(float deltaTime) {
    player.update(movementInput, deltaTime);

    if (pointerDownInput) {
      player.usePrimary(relatvePointerPosition);
    }

    if (dashInput) {
      dashInput = false;
      player.dash(movementInput);
    }

    if (playerActionInput) {
      playerActionInput = false;
      player.action(eventBus);
    }

    if (playerSwapSlotsInput) {
      playerSwapSlotsInput = false;
      player.swapSlots(eventBus);
    }
  }

  /** Clears the state of all managers related to the game model. */
  public static void resetAllManagers() {
    EntityManager.getInstance().reset();
    ComponentManager.getInstance().reset();
    SystemManager.getInstance().reset();
    ECSManager.getInstance().reset();
    WorldManager.getInstance().reset();
  }

  // TODO: Ugly hack for now
  public static CompositeEventBus getEventBus() {
    return eventBus;
  }

  /** Clears everything to do with the game model. Including managers. */
  public void dispose() {
    resetAllManagers();
  }
}
