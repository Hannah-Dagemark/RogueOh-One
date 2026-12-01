package com.roo.rogueyard.shared.game;

import com.roo.rogueyard.shared.engine.ecs.Component;

/**
 * Holds the asset source of an entity.
 */
public class AssetSourceComponent implements Component {
    public final AssetSource assetSource;

    public AssetSourceComponent(AssetSource assetSource) {
        this.assetSource = assetSource;
    }
}
