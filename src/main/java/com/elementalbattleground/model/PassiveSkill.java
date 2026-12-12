package com.elementalbattleground.model;

/**
 * Represents a permanent passive upgrade acquired by a {@link PlayerMonster} between waves.
 */
public class PassiveSkill implements Skill {

    /**
     * Enumerates all passive upgrade mechanics supported in Elemental Battleground.
     */
    public enum EffectType {
        IRON_SKIN,
        POWER_UP,
        VITALITY,
        REGENERATION,
        CRITICAL_BOOST,
        ELEMENTAL_MASTERY,
        SECOND_WIND
    }

    private final String id;
    private final String name;
    private final String description;
    private final EffectType effectType;
    private final double value;

    /**
     * Creates a new {@code PassiveSkill}.
     *
     * @param id          unique identifier
     * @param name        display name
     * @param description human-readable description
     * @param effectType  passive effect category
     * @param value       numeric magnitude of the passive effect
     */
    public PassiveSkill(String id, String name, String description, EffectType effectType, double value) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.effectType = effectType;
        this.value = value;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public SkillType getType() {
        return SkillType.PASSIVE;
    }

    @Override
    public int getMpCost() {
        return 0;
    }

    @Override
    public Element getElement() {
        return Element.NEUTRAL;
    }

    /**
     * Returns the passive effect category.
     *
     * @return passive effect type
     */
    public EffectType getEffectType() {
        return effectType;
    }

    /**
     * Returns the numeric magnitude associated with this passive (e.g., flat stat boost or ratio).
     *
     * @return effect magnitude
     */
    public double getValue() {
        return value;
    }

    /**
     * Applies immediate permanent stat increases when this passive is acquired by a player monster.
     *
     * @param player the receiving player monster
     */
    public void applyOnAcquire(PlayerMonster player) {
        if (player == null) {
            return;
        }
        if (effectType == EffectType.VITALITY) {
            int bonusHp = (int) Math.round(value);
            player.increaseMaxHpAndHeal(bonusHp);
        }
    }

    @Override
    public String getSummary() {
        return String.format("[PASSIVE] %s", description);
    }
}
