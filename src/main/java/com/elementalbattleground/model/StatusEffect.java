package com.elementalbattleground.model;

/**
 * Elemental and combat status afflictions that apply turn-based effects in battle.
 */
public enum StatusEffect {
    BURN("Burn"),
    POISON("Poison"),
    CHILL("Chill");

    private final String displayName;

    StatusEffect(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable status name.
     *
     * @return status display name
     */
    public String getDisplayName() {
        return displayName;
    }
}
