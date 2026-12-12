package com.elementalbattleground.model;

/**
 * Base class for all non-player opponents encountered across the 3 stages.
 * Supports distinct AI archetypes and polymorphic move selection overridden by concrete enemies and bosses.
 */
public abstract class Enemy extends Character {

    /**
     * High-level AI combat archetype for an enemy.
     */
    public enum BehaviorType {
        NORMAL,
        DEFENSIVE,
        BOSS
    }

    /**
     * Action choices an enemy can select on its turn.
     */
    public enum MoveType {
        ATTACK,
        DEFEND,
        SPECIAL,
        BUFF
    }

    private final BehaviorType behaviorType;
    private final String description;
    private final ActiveSkill specialSkill;

    /**
     * Constructs an enemy with its stats, elemental affinity, archetype, and optional special skill.
     *
     * @param name         enemy display name
     * @param maxHp        maximum HP
     * @param baseAttack   base attack stat
     * @param baseDefense  base defense stat
     * @param element      elemental affinity
     * @param behaviorType AI behavior archetype
     * @param description  short lore/tactical description
     * @param specialSkill optional signature enemy special skill
     */
    protected Enemy(
            String name,
            int maxHp,
            int baseAttack,
            int baseDefense,
            Element element,
            BehaviorType behaviorType,
            String description,
            ActiveSkill specialSkill) {
        super(name, maxHp, baseAttack, baseDefense, element);
        this.behaviorType = behaviorType != null ? behaviorType : BehaviorType.NORMAL;
        this.description = description != null ? description : "";
        this.specialSkill = specialSkill;
    }

    /**
     * Returns the enemy's AI behavior archetype.
     *
     * @return behavior type
     */
    public BehaviorType getBehaviorType() {
        return behaviorType;
    }

    /**
     * Returns a short description of this enemy.
     *
     * @return enemy description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the enemy's primary special skill, or {@code null} if it only uses basic actions.
     *
     * @return special skill or {@code null}
     */
    public ActiveSkill getSpecialSkill() {
        return specialSkill;
    }

    /**
     * Indicates whether this enemy is a stage boss.
     *
     * @return {@code true} if boss, {@code false} for regular wave enemies
     */
    public boolean isBoss() {
        return false;
    }

    /**
     * Polymorphically decides the enemy's next move based on turn count and combat state.
     * Subclasses override this method to implement unique AI patterns.
     *
     * @param turnNumber 1-based battle turn counter
     * @param target     the player's monster
     * @return selected {@link MoveType}
     */
    public abstract MoveType decideMove(int turnNumber, PlayerMonster target);

    /**
     * Returns the {@link ActiveSkill} to execute when {@link #decideMove(int, PlayerMonster)}
     * selects {@link MoveType#SPECIAL}.
     *
     * @param turnNumber 1-based battle turn counter
     * @return special skill to use
     */
    public ActiveSkill selectSpecialSkill(int turnNumber) {
        return specialSkill;
    }

    @Override
    public String getRoleTitle() {
        return switch (behaviorType) {
            case DEFENSIVE -> "Guardian Enemy";
            case BOSS -> "Stage Boss";
            case NORMAL -> "Wild Monster";
        };
    }
}
