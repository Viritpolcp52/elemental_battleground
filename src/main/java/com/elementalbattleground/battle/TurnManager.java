package com.elementalbattleground.battle;

/**
 * Tracks strict turn ordering and input-locking state during a single battle.
 */
public class TurnManager {

    /**
     * Current phase within the turn lifecycle.
     */
    public enum TurnPhase {
        PLAYER_TURN,
        ENEMY_TURN,
        BATTLE_OVER
    }

    private int turnNumber;
    private TurnPhase currentPhase;

    /**
     * Initializes a {@code TurnManager} at Turn 1 on the player's turn.
     */
    public TurnManager() {
        reset();
    }

    /**
     * Resets turn count to 1 and restores {@link TurnPhase#PLAYER_TURN}.
     */
    public void reset() {
        this.turnNumber = 1;
        this.currentPhase = TurnPhase.PLAYER_TURN;
    }

    /**
     * Returns the current 1-based battle turn number.
     *
     * @return turn number
     */
    public int getTurnNumber() {
        return turnNumber;
    }

    /**
     * Returns the active {@link TurnPhase}.
     *
     * @return current phase
     */
    public TurnPhase getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Returns whether player action controls should currently accept input.
     *
     * @return {@code true} only during {@link TurnPhase#PLAYER_TURN}
     */
    public boolean isPlayerInputAllowed() {
        return currentPhase == TurnPhase.PLAYER_TURN;
    }

    /**
     * Transitions from player action to the enemy's turn.
     */
    public void advanceToEnemyTurn() {
        if (currentPhase != TurnPhase.BATTLE_OVER) {
            this.currentPhase = TurnPhase.ENEMY_TURN;
        }
    }

    /**
     * Completes the current round after the enemy acts, incrementing the turn counter
     * and returning control to the player.
     */
    public void advanceToNextPlayerTurn() {
        if (currentPhase != TurnPhase.BATTLE_OVER) {
            this.turnNumber++;
            this.currentPhase = TurnPhase.PLAYER_TURN;
        }
    }

    /**
     * Marks the battle as concluded and locks further turn transitions.
     */
    public void markBattleOver() {
        this.currentPhase = TurnPhase.BATTLE_OVER;
    }
}
