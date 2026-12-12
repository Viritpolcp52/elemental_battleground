package com.elementalbattleground.util;

/**
 * Central repository of gameplay, combat, progression, and UI constants for Elemental Battleground.
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation of utility constants class.
    }

    /** Window resolution width in pixels. */
    public static final int WINDOW_WIDTH = 960;

    /** Window resolution height in pixels. */
    public static final int WINDOW_HEIGHT = 540;

    /** Total number of stages in the campaign. */
    public static final int TOTAL_STAGES = 3;

    /** Number of waves per stage (Wave 3 is a Boss). */
    public static final int WAVES_PER_STAGE = 3;

    /** Total battles in a full run. */
    public static final int TOTAL_BATTLES = TOTAL_STAGES * WAVES_PER_STAGE;

    /** Maximum MP for playable monsters. */
    public static final int MAX_MP = 100;

    /** MP restored to the player after winning a wave. */
    public static final int WAVE_WIN_MP_RESTORE = 20;

    /** Fraction of Max HP restored after defeating a regular wave (10% breather). */
    public static final double WAVE_WIN_HP_RESTORE_RATIO = 0.10;

    /** Fraction of Max HP restored after defeating a Stage Boss (Waves 3 and 6). */
    public static final double STAGE_CLEAR_HP_RESTORE_RATIO = 0.25;

    /** Percentage of target Max HP dealt per turn by BURN (7%). */
    public static final double BURN_HP_PERCENT = 0.07;

    /** Minimum BURN damage per turn. */
    public static final int MIN_BURN_DAMAGE = 4;

    /** Percentage of target Max HP dealt per turn by POISON (5%). */
    public static final double POISON_HP_PERCENT = 0.05;

    /** Minimum POISON damage per turn. */
    public static final int MIN_POISON_DAMAGE = 4;

    /** Defense power reduction applied while afflicted by corrosive POISON (20%). */
    public static final double POISON_DEFENSE_REDUCTION = 0.20;

    /** Percentage of target Max HP dealt per turn by CHILL frostbite (4%). */
    public static final double CHILL_HP_PERCENT = 0.04;

    /** Minimum CHILL frostbite damage per turn. */
    public static final int MIN_CHILL_DAMAGE = 3;

    /** Attack power reduction applied while afflicted by CHILL (20%). */
    public static final double CHILL_ATTACK_REDUCTION = 0.20;

    /** Default duration in turns for BURN, POISON, and CHILL afflictions. */
    public static final int STATUS_EFFECT_DURATION = 2;

    /** Probability for Fire active skills to inflict BURN. */
    public static final double FIRE_SKILL_BURN_CHANCE = 0.40;

    /** Probability for Fire basic attacks to inflict BURN. */
    public static final double FIRE_ATTACK_BURN_CHANCE = 0.15;

    /** Probability for Water active skills to inflict CHILL. */
    public static final double WATER_SKILL_CHILL_CHANCE = 0.40;

    /** Probability for Water basic attacks to inflict CHILL. */
    public static final double WATER_ATTACK_CHILL_CHANCE = 0.15;

    /** Probability for Grass offensive skills to inflict POISON. */
    public static final double GRASS_SKILL_POISON_CHANCE = 0.40;

    /** Probability for Grass basic attacks to inflict POISON. */
    public static final double GRASS_ATTACK_POISON_CHANCE = 0.15;

    /** Base critical hit probability (15%). */
    public static final double BASE_CRIT_CHANCE = 0.15;

    /** Critical hit damage multiplier. */
    public static final double CRIT_MULTIPLIER = 1.5;

    /** Elemental advantage damage multiplier. */
    public static final double ELEMENT_ADVANTAGE_MULTIPLIER = 1.5;

    /** Elemental disadvantage damage multiplier. */
    public static final double ELEMENT_DISADVANTAGE_MULTIPLIER = 0.75;

    /** Elemental neutral damage multiplier. */
    public static final double ELEMENT_NEUTRAL_MULTIPLIER = 1.0;

    /** Damage reduction factor while defending (50% reduction). */
    public static final double DEFEND_DAMAGE_MULTIPLIER = 0.5;

    /** Base HP restored by the HEAL combat action. */
    public static final int HEAL_ACTION_AMOUNT = 25;

    /** Maximum number of HEAL action uses per battle. */
    public static final int MAX_HEAL_USES_PER_BATTLE = 2;

    /** Attack buff multiplier (+30% ATK). */
    public static final double ATTACK_BUFF_MULTIPLIER = 1.30;

    /** Duration in turns for the standard BUFF action. */
    public static final int ATTACK_BUFF_DURATION = 2;

    /** Number of non-duplicate skill reward cards shown after Waves 1-8. */
    public static final int REWARD_CARD_COUNT = 3;

    /** Minimum guaranteed damage on any damaging hit. */
    public static final int MINIMUM_DAMAGE = 1;
}
