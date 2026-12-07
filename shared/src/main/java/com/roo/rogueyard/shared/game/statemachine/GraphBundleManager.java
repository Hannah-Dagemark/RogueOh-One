/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.statemachine;

import com.roo.rogueyard.shared.engine.HasStaticState;
import java.util.ArrayList;
import java.util.List;

/** Holds all graph bundles. */
public class GraphBundleManager implements HasStaticState {
  private static GraphBundleManager instance = new GraphBundleManager();

  private final List<GraphBundle<?>> graphBundles = new ArrayList<>();

  private GraphBundleManager() {}

  /** Returns the singleton instance of this class. */
  public static GraphBundleManager getInstance() {
    return instance;
  }

  @Override
  public void reset() {
    instance = new GraphBundleManager();
  }

  /** Adds a new graph bundle to this manager and returns a reference to it. */
  <T extends StateMachineContext<T>> GraphBundleRef<T> register(GraphBundle<T> graphBundle) {
    var graphBundleRef = new GraphBundleRef<T>(graphBundles.size());
    graphBundles.add(graphBundle);
    return graphBundleRef;
  }

  /** Returns the graph bundle corresponding to the given reference. */
  @SuppressWarnings("unchecked")
  <T extends StateMachineContext<T>> GraphBundle<T> get(GraphBundleRef<T> graphBundleRef) {
    return (GraphBundle<T>) graphBundles.get(graphBundleRef.id());
  }
}
