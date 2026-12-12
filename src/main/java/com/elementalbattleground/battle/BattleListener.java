package com.elementalbattleground.battle;

/**
 * Observer interface decoupling {@link BattleSystem} combat events from UI animations and audio.
 */
public interface BattleListener {

    /**
     * Invoked whenever a player or enemy turn action completes.
     *
     * @param result details of the executed combat step
     */
    void onActionExecuted(BattleActionResult result);

    /**
     * Invoked when the battle concludes in either victory or defeat.
     *
     * @param playerWon {@code true} if the enemy was defeated, {@code false} if the player fell
     */
    void onBattleEnded(boolean playerWon);
}
