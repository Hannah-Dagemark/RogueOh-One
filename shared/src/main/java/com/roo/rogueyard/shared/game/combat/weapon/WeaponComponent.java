/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat.weapon;

import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.ComponentWithRequirements;
import com.roo.rogueyard.shared.engine.ecs.RequiredComponentsBuilder;
import com.roo.rogueyard.shared.game.combat.damage.BaseDamageComponent;
import com.roo.rogueyard.shared.game.physics.TransformComponent;
import com.roo.rogueyard.shared.game.statemachine.StateMachineComponent;
import java.util.List;

/** Holds the parameters for a weapon. */
public class WeaponComponent extends StateMachineComponent<WeaponContext>
    implements ComponentWithRequirements {
  public WeaponComponent(WeaponContext ctx) {
    this.ctx = ctx;
  }

  @Override
  public List<Class<? extends Component>> requiredComponents() {
    return new RequiredComponentsBuilder()
        .add(TransformComponent.class)
        .add(BaseDamageComponent.class)
        .build();
  }
}
