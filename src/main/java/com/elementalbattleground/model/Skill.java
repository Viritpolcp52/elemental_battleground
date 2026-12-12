package com.elementalbattleground.model;

/**
 * Contract for all unlockable and innate skills in Elemental Battleground.
 * Implemented polymorphically by {@link ActiveSkill} and {@link PassiveSkill}.
 */
public interface Skill {

    /**
     * Returns the unique identifier for this skill.
     *
     * @return unique skill ID
     */
    String getId();

    /**
     * Returns the display name of the skill.
     *
     * @return skill name
     */
    String getName();

    /**
     * Returns a concise description of what the skill does.
     *
     * @return skill description
     */
    String getDescription();

    /**
     * Returns whether this skill is {@link SkillType#ACTIVE} or {@link SkillType#PASSIVE}.
     *
     * @return the skill type
     */
    SkillType getType();

    /**
     * Returns the MP cost required to activate this skill in battle (0 for passive skills).
     *
     * @return MP cost
     */
    int getMpCost();

    /**
     * Returns the elemental affinity associated with this skill.
     *
     * @return skill element
     */
    Element getElement();

    /**
     * Returns a formatted summary badge string suitable for cards and tooltips.
     *
     * @return formatted skill summary
     */
    String getSummary();
}
