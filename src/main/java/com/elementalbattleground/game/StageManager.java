package com.elementalbattleground.game;

import com.elementalbattleground.factory.EnemyFactory;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.util.Constants;

/**
 * Manages stage progression across the 3 realms of Elemental Battleground:
 * Enchanted Forest (Stage 1), Volcanic Land (Stage 2), and Dark Realm (Stage 3).
 */
public class StageManager {

    private int currentStage;

    /**
     * Initializes the stage manager at Stage 1.
     */
    public StageManager() {
        reset();
    }

    /**
     * Resets progression back to Stage 1.
     */
    public void reset() {
        this.currentStage = 1;
    }

    /**
     * Returns the current 1-based stage index (1-3).
     *
     * @return current stage number
     */
    public int getCurrentStage() {
        return currentStage;
    }

    /**
     * Returns the display title for the current stage.
     *
     * @return stage name
     */
    public String getCurrentStageName() {
        return EnemyFactory.getStageName(currentStage);
    }

    /**
     * Returns the primary elemental theme of the current stage.
     *
     * @return {@link Element#GRASS}, {@link Element#FIRE}, or {@link Element#NEUTRAL}
     */
    public Element getCurrentStageThemeElement() {
        return switch (currentStage) {
            case 1 -> Element.GRASS;
            case 2 -> Element.FIRE;
            case 3 -> Element.NEUTRAL;
            default -> Element.NEUTRAL;
        };
    }

    /**
     * Checks whether the player is currently on the final stage (Stage 3).
     *
     * @return {@code true} if {@code currentStage == 3}
     */
    public boolean isFinalStage() {
        return currentStage >= Constants.TOTAL_STAGES;
    }

    /**
     * Advances to the next stage if not already on the final stage.
     *
     * @return {@code true} if stage advanced, {@code false} if already at final stage
     */
    public boolean advanceStage() {
        if (currentStage < Constants.TOTAL_STAGES) {
            currentStage++;
            return true;
        }
        return false;
    }
}
