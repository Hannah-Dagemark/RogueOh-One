/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.world;

import com.roo.rogueyard.shared.engine.ecs.Component;

/**
 * Component to attach to entities which should not be destroyed when the 'scene' changes, such as
 * descending a layer.
 */
public class PreserveBetweenScenesComponent implements Component {}
