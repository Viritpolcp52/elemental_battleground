package com.elementalbattleground.model;

/**
 * Represents an MP-consuming active combat skill that can deal elemental damage,
 * restore HP, and/or grant a defensive shield.
 */
public class ActiveSkill implements Skill {

    /**
     * Defines the primary combat effect pattern of an active skill.
     */
    public enum EffectType {
        DAMAGE,
        DAMAGE_AND_HEAL,
        SHIELD_AND_HEAL,
        PIERCING_DAMAGE
    }

    private final String id;
    private final String name;
    private final String description;
    private final Element element;
    private final int mpCost;
    private final double powerMultiplier;
    private final int healAmount;
    private final double defenseBoostMultiplier;
    private final int defenseBoostTurns;
    private final EffectType effectType;
    private final boolean usesUserElement;

    /**
     * Creates an {@code ActiveSkill} with full effect parameters.
     *
     * @param id                     unique identifier
     * @param name                   display name
     * @param description            human-readable description
     * @param element                skill element
     * @param mpCost                 MP cost to cast
     * @param powerMultiplier        attack damage multiplier (0 if non-damaging)
     * @param healAmount             HP healed on cast (0 if none)
     * @param defenseBoostMultiplier defense multiplier applied to caster (1.0 if none)
     * @param defenseBoostTurns      duration of defense boost in turns
     * @param effectType             categorized effect type
     * @param usesUserElement        whether the skill inherits the caster's element
     */
    public ActiveSkill(
            String id,
            String name,
            String description,
            Element element,
            int mpCost,
            double powerMultiplier,
            int healAmount,
            double defenseBoostMultiplier,
            int defenseBoostTurns,
            EffectType effectType,
            boolean usesUserElement) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.element = element;
        this.mpCost = Math.max(0, mpCost);
        this.powerMultiplier = Math.max(0.0, powerMultiplier);
        this.healAmount = Math.max(0, healAmount);
        this.defenseBoostMultiplier = Math.max(1.0, defenseBoostMultiplier);
        this.defenseBoostTurns = Math.max(0, defenseBoostTurns);
        this.effectType = effectType;
        this.usesUserElement = usesUserElement;
    }

    /**
     * Convenience constructor for purely offensive active skills.
     *
     * @param id              unique identifier
     * @param name            display name
     * @param description     human-readable description
     * @param element         skill element
     * @param mpCost          MP cost
     * @param powerMultiplier attack multiplier
     */
    public ActiveSkill(
            String id,
            String name,
            String description,
            Element element,
            int mpCost,
            double powerMultiplier) {
        this(id, name, description, element, mpCost, powerMultiplier,
                0, 1.0, 0, EffectType.DAMAGE, false);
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
        return SkillType.ACTIVE;
    }

    @Override
    public int getMpCost() {
        return mpCost;
    }

    @Override
    public Element getElement() {
        return element;
    }

    /**
     * Resolves the effective element when cast by a specific character.
     *
     * @param caster the character using this skill
     * @return the caster's element if {@link #usesUserElement} is true, otherwise {@link #element}
     */
    public Element resolveElement(Character caster) {
        if (usesUserElement && caster != null) {
            return caster.getElement();
        }
        return element;
    }

    /**
     * Returns the attack power multiplier.
     *
     * @return power multiplier
     */
    public double getPowerMultiplier() {
        return powerMultiplier;
    }

    /**
     * Returns the HP restored when this skill is cast.
     *
     * @return heal amount
     */
    public int getHealAmount() {
        return healAmount;
    }

    /**
     * Returns the defense multiplier granted to the caster.
     *
     * @return defense boost multiplier
     */
    public double getDefenseBoostMultiplier() {
        return defenseBoostMultiplier;
    }

    /**
     * Returns the duration in turns of the defense boost.
     *
     * @return defense boost duration
     */
    public int getDefenseBoostTurns() {
        return defenseBoostTurns;
    }

    /**
     * Returns the categorized effect type of this active skill.
     *
     * @return effect type
     */
    public EffectType getEffectType() {
        return effectType;
    }

    /**
     * Returns whether this skill dynamically adapts to the caster's elemental affinity.
     *
     * @return {@code true} if it uses the caster's element
     */
    public boolean isUsesUserElement() {
        return usesUserElement;
    }

    @Override
    public String getSummary() {
        String elemLabel = usesUserElement ? "Adaptive" : element.getDisplayName();
        return String.format("[ACTIVE | %s | %d MP] %s", elemLabel, mpCost, description);
    }
}
