package com.roo.rogueyard.shared.game.combat.damage;

import com.roo.rogueyard.shared.engine.ecs.Component;

import java.util.HashMap;
import java.util.Map;

public class DamageFactorsComponent implements Component {
  public Map<DamageType, Float> factors = new HashMap<>();

  public DamageFactorsComponent() {
    initFactors();
  }

  private void initFactors() {
    for (DamageType damageType : DamageType.values()) {
      factors.put(damageType, 1f);
    }
  }

  public float get(DamageType damageType) {
    return factors.get(damageType);
  }

  public void multiplyFactor(DamageType damageType, float factor) {
    float currentFactor = factors.get(damageType);
    factors.put(damageType, currentFactor * factor);
  }

  public void multiplyAllFactors(float factor){
    for (DamageType damageType : DamageType.values()) {
      multiplyFactor(damageType, factor);
    }
  }
}
