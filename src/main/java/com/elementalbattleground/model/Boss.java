package com.elementalbattleground.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for Stage Bosses (Wave 3 of each stage).
 * Extends {@link Enemy} with multi-special skill support and an enraged phase below 50% HP.
 */
public abstract class Boss extends Enemy {

    private final int stageNumber;
    private final List<ActiveSkill> bossSkills;

    /**
     * Constructs a stage boss.
     *
     * @param name        boss display name
     * @param maxHp       maximum HP
     * @param baseAttack  base attack stat
     * @param baseDefense base defense stat
     * @param element     elemental affinity
     * @param stageNumber stage index (1-3)
     * @param description boss lore description
     * @param skills      one or more boss special skills
     */
    protected Boss(
            String name,
            int maxHp,
            int baseAttack,
            int baseDefense,
            Element element,
            int stageNumber,
            String description,
            List<ActiveSkill> skills) {
        super(
                name,
                maxHp,
                baseAttack,
                baseDefense,
                element,
                BehaviorType.BOSS,
                description,
                (skills != null && !skills.isEmpty()) ? skills.get(0) : null
        );
        this.stageNumber = stageNumber;
        this.bossSkills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
    }

    /**
     * Returns the stage number (1-3) guarded by this boss.
     *
     * @return stage number
     */
    public int getStageNumber() {
        return stageNumber;
    }

    /**
     * Returns an unmodifiable list of all special skills possessed by this boss.
     *
     * @return boss special skills
     */
    public List<ActiveSkill> getBossSkills() {
        return Collections.unmodifiableList(bossSkills);
    }

    /**
     * Checks whether the boss is in its enraged state (below 50% max HP).
     *
     * @return {@code true} if current HP is strictly below 50% of max HP
     */
    public boolean isEnraged() {
        return getCurrentHp() < (getMaxHp() * 0.5);
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public String getRoleTitle() {
        return stageNumber == 3 ? "FINAL BOSS" : "STAGE " + stageNumber + " BOSS";
    }
}
