package com.elementalbattleground.battle;

import com.elementalbattleground.model.Character;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.util.Constants;

import java.util.Random;

/**
 * Centralizes all combat damage calculations, including attack vs. defense mitigation,
 * elemental multipliers, passive mastery bonuses, critical hits, and defensive stances.
 */
public class DamageCalculator {

    private final Random random;

    /**
     * Creates a {@code DamageCalculator} with a default {@link Random} instance.
     */
    public DamageCalculator() {
        this(new Random());
    }

    /**
     * Creates a {@code DamageCalculator} with an injectable {@link Random} for deterministic testing.
     *
     * @param random random number generator used for critical hit rolls
     */
    public DamageCalculator(Random random) {
        this.random = random != null ? random : new Random();
    }

    /**
     * Calculates damage for an attack or skill using randomized critical strike detection.
     *
     * @param attacker        attacking character
     * @param defender        defending character
     * @param attackElement   element of the attack or skill
     * @param skillMultiplier skill power multiplier (1.0 for basic attacks)
     * @param allowCrit       whether critical hits can occur
     * @return {@link DamageResult} containing final damage and metadata
     */
    public DamageResult calculateDamage(
            Character attacker,
            Character defender,
            Element attackElement,
            double skillMultiplier,
            boolean allowCrit) {
        boolean isCrit = false;
        if (allowCrit) {
            double critChance = resolveCritChance(attacker);
            isCrit = random.nextDouble() < critChance;
        }
        return calculateFixedDamage(attacker, defender, attackElement, skillMultiplier, isCrit);
    }

    /**
     * Deterministic overload that calculates damage with an explicit critical hit flag.
     *
     * @param attacker        attacking character
     * @param defender        defending character
     * @param attackElement   element of the attack or skill
     * @param skillMultiplier skill power multiplier (1.0 for basic attacks)
     * @param forceCrit       {@code true} to apply critical multiplier
     * @return {@link DamageResult} containing final damage and metadata
     */
    public DamageResult calculateFixedDamage(
            Character attacker,
            Character defender,
            Element attackElement,
            double skillMultiplier,
            boolean forceCrit) {
        if (attacker == null || defender == null) {
            throw new IllegalArgumentException("Attacker and defender must not be null.");
        }

        Element effectiveElement = attackElement != null ? attackElement : attacker.getElement();
        double multiplier = Math.max(0.0, skillMultiplier);

        double baseRaw = Math.max(
                3.0,
                (attacker.getEffectiveAttack() * multiplier) - (defender.getEffectiveDefense() * 0.4)
        );

        double elemMultiplier = effectiveElement.getMultiplierAgainst(defender.getElement());
        if (attacker instanceof PlayerMonster player && effectiveElement.isEffectiveAgainst(defender.getElement())) {
            elemMultiplier += player.getElementalMasteryBonus();
        }

        double critMultiplier = forceCrit ? Constants.CRIT_MULTIPLIER : 1.0;
        boolean targetDefending = defender.isDefending();
        double defendMultiplier = targetDefending ? Constants.DEFEND_DAMAGE_MULTIPLIER : 1.0;

        int finalDamage = Math.max(
                Constants.MINIMUM_DAMAGE,
                (int) Math.round(baseRaw * elemMultiplier * critMultiplier * defendMultiplier)
        );

        String effectivenessMessage = effectiveElement.getEffectivenessMessage(defender.getElement());
        return new DamageResult(finalDamage, forceCrit, elemMultiplier, effectivenessMessage, targetDefending);
    }

    /**
     * Resolves the critical hit chance for the given character.
     *
     * @param attacker attacking character
     * @return critical hit probability in {@code [0.0, 1.0]}
     */
    public double resolveCritChance(Character attacker) {
        if (attacker instanceof PlayerMonster player) {
            return player.getCritChance();
        }
        return Constants.BASE_CRIT_CHANCE * 0.5;
    }

    /**
     * Rolls an independent probability check using this calculator's random source.
     *
     * @param probability chance in {@code [0.0, 1.0]}
     * @return {@code true} if the roll succeeded
     */
    public boolean rollChance(double probability) {
        return probability > 0.0 && random.nextDouble() < probability;
    }
}
