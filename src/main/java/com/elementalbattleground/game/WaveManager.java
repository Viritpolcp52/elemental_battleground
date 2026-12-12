package com.elementalbattleground.game;

import com.elementalbattleground.util.Constants;

/**
 * Tracks wave progression within a stage (Waves 1-3, where Wave 3 is a Boss)
 * as well as total battles cleared across the 9-battle campaign.
 */
public class WaveManager {

    private int currentWave;
    private int totalWavesCleared;

    /**
     * Initializes the wave manager at Wave 1 with 0 cleared battles.
     */
    public WaveManager() {
        reset();
    }

    /**
     * Resets wave counter to 1 and total cleared waves to 0.
     */
    public void reset() {
        this.currentWave = 1;
        this.totalWavesCleared = 0;
    }

    /**
     * Returns the current 1-based wave index within the active stage (1-3).
     *
     * @return current wave number
     */
    public int getCurrentWave() {
        return currentWave;
    }

    /**
     * Returns the total number of battles won so far in the current run (0-9).
     *
     * @return total waves cleared
     */
    public int getTotalWavesCleared() {
        return totalWavesCleared;
    }

    /**
     * Checks whether the current wave is a Stage Boss encounter (Wave 3).
     *
     * @return {@code true} if {@code currentWave == 3}
     */
    public boolean isBossWave() {
        return currentWave == Constants.WAVES_PER_STAGE;
    }

    /**
     * Computes the overall 1-based battle index (1-9) given the current stage.
     *
     * @param currentStage active stage (1-3)
     * @return overall battle index from 1 to 9
     */
    public int getOverallBattleNumber(int currentStage) {
        return ((currentStage - 1) * Constants.WAVES_PER_STAGE) + currentWave;
    }

    /**
     * Marks the current wave as cleared.
     */
    public void markWaveCleared() {
        if (totalWavesCleared < Constants.TOTAL_BATTLES) {
            totalWavesCleared++;
        }
    }

    /**
     * Advances to the next wave within the stage, or wraps back to Wave 1 when transitioning
     * to the next stage.
     *
     * @return {@code true} if wrapping to Wave 1 (meaning the caller should advance the stage)
     */
    public boolean advanceWave() {
        if (currentWave < Constants.WAVES_PER_STAGE) {
            currentWave++;
            return false;
        }
        currentWave = 1;
        return true;
    }
}
