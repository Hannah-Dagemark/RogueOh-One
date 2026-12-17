/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.event.events;

import com.roo.rogueyard.shared.game.event.GameEvent;
import com.roo.rogueyard.shared.game.world.WalkableLayer;

/**
 * Represents the event that a new layer layout should be created in the view.
 *
 * @param layer The layer to create the layout from.
 * @param layerNumber The layer number of the layer.
 */
public record CreateVisualLayerEvent(WalkableLayer layer, int layerNumber) implements GameEvent {}
