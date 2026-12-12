package com.elementalbattleground.model;

import com.elementalbattleground.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract base class for playable starter monsters ({@code IGNIS}, {@code AQUA}, {@code TERRA}).
 * Extends {@link Character} with MP management, limited battle heals, signature specials,
 * and unlockable active/passive skills.
 */
public abstract class PlayerMonster extends Character {

    private int maxMp;
    private int currentMp;
    private int healUsesRemaining;
    private boolean secondWindUsedInBattle;
    private boolean lastHitTriggeredSecondWind;

    private final ActiveSkill signatureSkill;
    private final List<ActiveSkill> activeSkills;
    private final List<PassiveSkill> passiveSkills;

    /**
     * Constructs a playable monster with default maximum MP and battle heal charges.
     *
     * @param name           monster name
     * @param maxHp          starting max HP
     * @param baseAttack     starting base ATK
     * @param baseDefense    starting base DEF
     * @param element        monster elemental affinity
     * @param signatureSkill innate signature special skill
     */
    protected PlayerMonster(
            String name,
            int maxHp,
            int baseAttack,
            int baseDefense,
            Element element,
            ActiveSkill signatureSkill) {
        super(name, maxHp, baseAttack, baseDefense, element);
        this.maxMp = Constants.MAX_MP;
        this.currentMp = Constants.MAX_MP;
        this.healUsesRemaining = Constants.MAX_HEAL_USES_PER_BATTLE;
        this.secondWindUsedInBattle = false;
        this.lastHitTriggeredSecondWind = false;
        this.signatureSkill = signatureSkill;
        this.activeSkills = new ArrayList<>();
        this.passiveSkills = new ArrayList<>();
    }

    /**
     * Returns the monster's maximum MP.
     *
     * @return max MP
     */
    public int getMaxMp() {
        return maxMp;
    }

    /**
     * Returns the monster's current MP.
     *
     * @return current MP
     */
    public int getCurrentMp() {
        return currentMp;
    }

    /**
     * Checks whether the monster has enough MP to pay {@code cost}.
     *
     * @param cost MP cost
     * @return {@code true} if {@code currentMp >= cost}
     */
    public boolean hasEnoughMp(int cost) {
        return currentMp >= Math.max(0, cost);
    }

    /**
     * Spends MP if available.
     *
     * @param cost MP cost to deduct
     * @return {@code true} if MP was deducted; {@code false} if insufficient MP
     */
    public boolean spendMp(int cost) {
        if (cost < 0 || currentMp < cost) {
            return false;
        }
        currentMp -= cost;
        return true;
    }

    /**
     * Restores MP up to {@link #maxMp}.
     *
     * @param amount MP to restore
     * @return actual MP restored
     */
    public int restoreMp(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int previous = currentMp;
        currentMp = Math.min(maxMp, currentMp + amount);
        return currentMp - previous;
    }

    /**
     * Returns how many HEAL actions remain in the current battle.
     *
     * @return remaining heal uses
     */
    public int getHealUsesRemaining() {
        return healUsesRemaining;
    }

    /**
     * Checks whether the player can still use the HEAL action in the current battle.
     *
     * @return {@code true} if at least 1 heal use remains
     */
    public boolean canUseHeal() {
        return healUsesRemaining > 0 && isAlive();
    }

    /**
     * Consumes one HEAL charge if available.
     *
     * @return {@code true} if a heal charge was consumed
     */
    public boolean consumeHealUse() {
        if (healUsesRemaining <= 0) {
            return false;
        }
        healUsesRemaining--;
        return true;
    }

    /**
     * Returns this monster's innate signature special skill.
     *
     * @return signature {@link ActiveSkill}
     */
    public ActiveSkill getSignatureSkill() {
        return signatureSkill;
    }

    /**
     * Returns an unmodifiable view of unlocked reward active skills.
     *
     * @return unlocked active skills
     */
    public List<ActiveSkill> getActiveSkills() {
        return Collections.unmodifiableList(activeSkills);
    }

    /**
     * Returns an unmodifiable view of unlocked passive skills.
     *
     * @return unlocked passive skills
     */
    public List<PassiveSkill> getPassiveSkills() {
        return Collections.unmodifiableList(passiveSkills);
    }

    /**
     * Returns all active skills usable in battle: the signature skill followed by unlocked active skills.
     *
     * @return list of usable active skills
     */
    public List<ActiveSkill> getAllUsableActiveSkills() {
        List<ActiveSkill> all = new ArrayList<>();
        if (signatureSkill != null) {
            all.add(signatureSkill);
        }
        all.addAll(activeSkills);
        return Collections.unmodifiableList(all);
    }

    /**
     * Checks whether this monster already possesses a skill with the given ID
     * (including its signature skill).
     *
     * @param skillId skill identifier
     * @return {@code true} if already learned
     */
    public boolean hasSkill(String skillId) {
        if (skillId == null) {
            return false;
        }
        if (signatureSkill != null && signatureSkill.getId().equals(skillId)) {
            return true;
        }
        for (ActiveSkill skill : activeSkills) {
            if (skill.getId().equals(skillId)) {
                return true;
            }
        }
        for (PassiveSkill skill : passiveSkills) {
            if (skill.getId().equals(skillId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Learns a new {@link Skill} polymorphically if not already owned.
     * Active skills are added to the combat skill list; passive skills apply their effects.
     *
     * @param skill the skill to learn
     * @return {@code true} if newly learned, {@code false} if null or duplicate
     */
    public boolean learnSkill(Skill skill) {
        if (skill == null || hasSkill(skill.getId())) {
            return false;
        }
        if (skill instanceof ActiveSkill activeSkill) {
            activeSkills.add(activeSkill);
            return true;
        }
        if (skill instanceof PassiveSkill passiveSkill) {
            passiveSkills.add(passiveSkill);
            passiveSkill.applyOnAcquire(this);
            return true;
        }
        return false;
    }

    /**
     * Increases max HP and heals the same amount when acquiring Vitality-style upgrades.
     *
     * @param bonusHp HP increase amount
     */
    public void increaseMaxHpAndHeal(int bonusHp) {
        if (bonusHp <= 0) {
            return;
        }
        setMaxHp(getMaxHp() + bonusHp);
        setCurrentHp(getCurrentHp() + bonusHp);
    }

    /**
     * Returns the sum of flat attack bonuses from acquired passive skills.
     *
     * @return passive attack bonus
     */
    public int getPassiveAttackBonus() {
        int bonus = 0;
        for (PassiveSkill passive : passiveSkills) {
            if (passive.getEffectType() == PassiveSkill.EffectType.POWER_UP) {
                bonus += (int) Math.round(passive.getValue());
            }
        }
        return bonus;
    }

    /**
     * Returns the sum of flat defense bonuses from acquired passive skills.
     *
     * @return passive defense bonus
     */
    public int getPassiveDefenseBonus() {
        int bonus = 0;
        for (PassiveSkill passive : passiveSkills) {
            if (passive.getEffectType() == PassiveSkill.EffectType.IRON_SKIN) {
                bonus += (int) Math.round(passive.getValue());
            }
        }
        return bonus;
    }

    /**
     * Returns total critical hit probability including {@code Critical Boost} passives.
     *
     * @return critical hit chance between 0.0 and 1.0
     */
    public double getCritChance() {
        double chance = Constants.BASE_CRIT_CHANCE;
        for (PassiveSkill passive : passiveSkills) {
            if (passive.getEffectType() == PassiveSkill.EffectType.CRITICAL_BOOST) {
                chance += passive.getValue();
            }
        }
        return Math.min(1.0, Math.max(0.0, chance));
    }

    /**
     * Returns additional elemental advantage bonus from {@code Elemental Mastery}.
     *
     * @return extra multiplier added when attacking with elemental advantage (e.g., 0.25)
     */
    public double getElementalMasteryBonus() {
        double bonus = 0.0;
        for (PassiveSkill passive : passiveSkills) {
            if (passive.getEffectType() == PassiveSkill.EffectType.ELEMENTAL_MASTERY) {
                bonus += passive.getValue();
            }
        }
        return bonus;
    }

    /**
     * Returns HP regenerated per turn from {@code Regeneration} passives.
     *
     * @return HP regenerated per turn
     */
    public int getRegenerationAmount() {
        int regen = 0;
        for (PassiveSkill passive : passiveSkills) {
            if (passive.getEffectType() == PassiveSkill.EffectType.REGENERATION) {
                regen += (int) Math.round(passive.getValue());
            }
        }
        return regen;
    }

    /**
     * Checks whether Second Wind is learned and still unused in the current battle.
     *
     * @return {@code true} if Second Wind can prevent a lethal blow
     */
    public boolean canTriggerSecondWind() {
        if (secondWindUsedInBattle) {
            return false;
        }
        for (PassiveSkill passive : passiveSkills) {
            if (passive.getEffectType() == PassiveSkill.EffectType.SECOND_WIND) {
                return true;
            }
        }
        return false;
    }

    /**
     * Consumes and returns whether the most recent hit triggered Second Wind.
     *
     * @return {@code true} if Second Wind saved the monster on the last hit
     */
    public boolean consumeSecondWindTriggeredFlag() {
        boolean triggered = lastHitTriggeredSecondWind;
        lastHitTriggeredSecondWind = false;
        return triggered;
    }

    @Override
    public int getEffectiveAttack() {
        int totalBase = getBaseAttack() + getPassiveAttackBonus();
        return Math.max(1, (int) Math.round(totalBase * getAttackBuffMultiplier() * getChillAttackMultiplier()));
    }

    @Override
    public int getEffectiveDefense() {
        int totalBase = getBaseDefense() + getPassiveDefenseBonus();
        return Math.max(0, (int) Math.round(totalBase * getDefenseBuffMultiplier() * getPoisonDefenseMultiplier()));
    }

    @Override
    public int receiveDamage(int damage) {
        lastHitTriggeredSecondWind = false;
        int sanitized = Math.max(0, damage);
        if (sanitized >= getCurrentHp() && getCurrentHp() > 0 && canTriggerSecondWind()) {
            int previousHp = getCurrentHp();
            secondWindUsedInBattle = true;
            lastHitTriggeredSecondWind = true;
            int surviveHp = Math.max(1, (int) Math.round(getMaxHp() * 0.25));
            setCurrentHp(surviveHp);
            return Math.max(0, previousHp - surviveHp);
        }
        return super.receiveDamage(sanitized);
    }

    /**
     * Resets per-battle resources (heal charges, temporary buffs, defending stance, Second Wind flag).
     */
    public void prepareForNewBattle() {
        clearTemporaryBattleEffects();
        this.healUsesRemaining = Constants.MAX_HEAL_USES_PER_BATTLE;
        this.secondWindUsedInBattle = false;
        this.lastHitTriggeredSecondWind = false;
    }

    /**
     * Returns a short flavor tagline describing this playable monster.
     *
     * @return monster tagline
     */
    public abstract String getTagline();
}
