/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.statemachine;

import java.util.List;

/** Represents an action that can be executed given a StateMachineContext. */
@FunctionalInterface
public interface Action<T extends StateMachineContext<T>> {
  /**
   * Run this action.
   *
   * @param ctx The context to apply the action to.
   */
  void execute(T ctx);

  /**
   * Executes all the given actions.
   *
   * @param actions The actions to execute.
   * @param ctx The context to apply all given actions to.
   */
  static <T extends StateMachineContext<T>> void executeAll(List<Action<T>> actions, T ctx) {
    for (var action : actions) {
      action.execute(ctx);
    }
  }
}
