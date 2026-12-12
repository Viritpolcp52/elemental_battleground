package com.elementalbattleground.model;

import com.elementalbattleground.util.Constants;

/**
 * Represents the four elemental affinities in Elemental Battleground and centralizes
 * elemental advantage/disadvantage calculations.
 *
 * <p>Affinity triangle: {@code FIRE > GRASS > WATER > FIRE}.
 * {@code NEUTRAL} deals and takes 1.0x damage against all elements.</p>
 */
public enum Element {
    FIRE("Fire"),
    WATER("Water"),
    GRASS("Grass"),
    NEUTRAL("Neutral");

    private final String displayName;

    Element(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable element name.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Determines whether this element has an offensive advantage over the target element.
     *
     * @param defender the defending element
     * @return {@code true} if this element deals 1.5x damage against {@code defender}
     */
    public boolean isEffectiveAgainst(Element defender) {
        if (defender == null || this == NEUTRAL || defender == NEUTRAL) {
            return false;
        }
        return (this == FIRE && defender == GRASS)
                || (this == GRASS && defender == WATER)
                || (this == WATER && defender == FIRE);
    }

    /**
     * Determines whether this element is at an offensive disadvantage against the target element.
     *
     * @param defender the defending element
     * @return {@code true} if this element deals 0.75x damage against {@code defender}
     */
    public boolean isWeakAgainst(Element defender) {
        if (defender == null || this == NEUTRAL || defender == NEUTRAL) {
            return false;
        }
        return defender.isEffectiveAgainst(this);
    }

    /**
     * Computes the elemental damage multiplier when this element attacks {@code defender}.
     *
     * @param defender the defending element
     * @return 1.5 for advantage, 0.75 for disadvantage, or 1.0 for neutral matchups
     */
    public double getMultiplierAgainst(Element defender) {
        if (isEffectiveAgainst(defender)) {
            return Constants.ELEMENT_ADVANTAGE_MULTIPLIER;
        }
        if (isWeakAgainst(defender)) {
            return Constants.ELEMENT_DISADVANTAGE_MULTIPLIER;
        }
        return Constants.ELEMENT_NEUTRAL_MULTIPLIER;
    }

    /**
     * Returns the combat log effectiveness callout for a matchup, or an empty string for neutral hits.
     *
     * @param defender the defending element
     * @return {@code "SUPER EFFECTIVE!"}, {@code "NOT VERY EFFECTIVE!"}, or {@code ""}
     */
    public String getEffectivenessMessage(Element defender) {
        if (isEffectiveAgainst(defender)) {
            return "SUPER EFFECTIVE!";
        }
        if (isWeakAgainst(defender)) {
            return "NOT VERY EFFECTIVE!";
        }
        return "";
    }
}
