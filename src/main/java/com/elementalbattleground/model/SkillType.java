package com.elementalbattleground.model;

/**
 * Categorizes skills as either MP-consuming active combat abilities or permanent passive upgrades.
 */
public enum SkillType {
    ACTIVE("Active"),
    PASSIVE("Passive");

    private final String displayName;

    SkillType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable skill type label.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}
