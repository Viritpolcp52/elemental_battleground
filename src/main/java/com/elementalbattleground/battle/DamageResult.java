package com.elementalbattleground.battle;

/**
 * Immutable result object summarizing a single damage calculation.
 */
public final class DamageResult {

    private final int damage;
    private final boolean critical;
    private final double elementalMultiplier;
    private final String effectivenessMessage;
    private final boolean targetDefending;

    /**
     * Constructs a {@code DamageResult}.
     *
     * @param damage               final damage value
     * @param critical             whether the hit was a critical strike
     * @param elementalMultiplier  applied elemental multiplier
     * @param effectivenessMessage effectiveness callout ({@code "SUPER EFFECTIVE!"},
     *                             {@code "NOT VERY EFFECTIVE!"}, or {@code ""})
     * @param targetDefending      whether the defender's defending stance halved the damage
     */
    public DamageResult(
            int damage,
            boolean critical,
            double elementalMultiplier,
            String effectivenessMessage,
            boolean targetDefending) {
        this.damage = damage;
        this.critical = critical;
        this.elementalMultiplier = elementalMultiplier;
        this.effectivenessMessage = effectivenessMessage != null ? effectivenessMessage : "";
        this.targetDefending = targetDefending;
    }

    /**
     * Returns the final calculated damage.
     *
     * @return final damage
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Returns whether this hit was a critical strike.
     *
     * @return {@code true} if critical
     */
    public boolean isCritical() {
        return critical;
    }

    /**
     * Returns the applied elemental multiplier.
     *
     * @return elemental multiplier
     */
    public double getElementalMultiplier() {
        return elementalMultiplier;
    }

    /**
     * Returns the effectiveness callout message for the battle log.
     *
     * @return effectiveness message or empty string
     */
    public String getEffectivenessMessage() {
        return effectivenessMessage;
    }

    /**
     * Returns whether the defender had an active defend stance that halved this hit.
     *
     * @return {@code true} if defended
     */
    public boolean isTargetDefending() {
        return targetDefending;
    }
}
