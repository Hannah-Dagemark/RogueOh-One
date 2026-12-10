/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.asset;

import com.roo.rogueyard.shared.engine.ecs.Component;

/** Holds the asset source of an entity. */
public class AssetSourceComponent implements Component {
  public final AssetSource assetSource;

  public AssetSourceComponent(AssetSource assetSource) {
    this.assetSource = assetSource;
  }
}
