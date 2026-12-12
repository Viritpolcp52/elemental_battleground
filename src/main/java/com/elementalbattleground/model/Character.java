package com.elementalbattleground.model;

import com.elementalbattleground.util.Constants;

/**
 * Abstract base class for all combat entities in Elemental Battleground, including playable monsters,
 * regular enemies, and stage bosses.
 *
 * <p>All state fields are strictly encapsulated as {@code private}, with controlled
 * {@code protected} helper methods exposed to subclasses.</p>
 */
public abstract class Character {

    private final String name;
    private int maxHp;
    private int currentHp;
    private int baseAttack;
    private int baseDefense;
    private final Element element;

    private boolean defending;
    private int attackBuffTurns;
    private double attackBuffMultiplier;
    private int defenseBuffTurns;
    private double defenseBuffMultiplier;
    private int burnTurns;
    private int poisonTurns;
    private int chillTurns;

    /**
     * Constructs a new combat character with validated base stats.
     *
     * @param name        character display name
     * @param maxHp       maximum hit points (at least 1)
     * @param baseAttack  base attack power (at least 1)
     * @param baseDefense base defense power (at least 0)
     * @param element     elemental affinity
     */
    protected Character(String name, int maxHp, int baseAttack, int baseDefense, Element element) {
        this.name = name;
        this.maxHp = Math.max(1, maxHp);
        this.currentHp = this.maxHp;
        this.baseAttack = Math.max(1, baseAttack);
        this.baseDefense = Math.max(0, baseDefense);
        this.element = element != null ? element : Element.NEUTRAL;
        this.defending = false;
        this.attackBuffTurns = 0;
        this.attackBuffMultiplier = 1.0;
        this.defenseBuffTurns = 0;
        this.defenseBuffMultiplier = 1.0;
        this.burnTurns = 0;
        this.poisonTurns = 0;
        this.chillTurns = 0;
    }

    /**
     * Returns the character's display name.
     *
     * @return character name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the character's maximum HP.
     *
     * @return maximum HP
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Returns the character's current HP.
     *
     * @return current HP
     */
    public int getCurrentHp() {
        return currentHp;
    }

    /**
     * Returns the character's unmodified base attack stat.
     *
     * @return base attack
     */
    public int getBaseAttack() {
        return baseAttack;
    }

    /**
     * Returns the character's unmodified base defense stat.
     *
     * @return base defense
     */
    public int getBaseDefense() {
        return baseDefense;
    }

    /**
     * Returns the character's elemental affinity.
     *
     * @return elemental affinity
     */
    public Element getElement() {
        return element;
    }

    /**
     * Indicates whether the character is currently in a defensive stance for the upcoming attack.
     *
     * @return {@code true} if defending
     */
    public boolean isDefending() {
        return defending;
    }

    /**
     * Updates the character's defensive stance flag.
     *
     * @param defending {@code true} to halve incoming damage on the next hit
     */
    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    /**
     * Returns remaining turns for the active attack buff.
     *
     * @return remaining buff turns (0 if inactive)
     */
    public int getAttackBuffTurns() {
        return attackBuffTurns;
    }

    /**
     * Returns the active attack buff multiplier (1.0 when inactive).
     *
     * @return attack buff multiplier
     */
    public double getAttackBuffMultiplier() {
        return attackBuffTurns > 0 ? attackBuffMultiplier : 1.0;
    }

    /**
     * Returns remaining turns for the active defense buff.
     *
     * @return remaining defense buff turns (0 if inactive)
     */
    public int getDefenseBuffTurns() {
        return defenseBuffTurns;
    }

    /**
     * Returns the active defense buff multiplier (1.0 when inactive).
     *
     * @return defense buff multiplier
     */
    public double getDefenseBuffMultiplier() {
        return defenseBuffTurns > 0 ? defenseBuffMultiplier : 1.0;
    }

    /**
     * Indicates whether an attack buff is currently active.
     *
     * @return {@code true} if attack buff turns remain
     */
    public boolean hasAttackBuff() {
        return attackBuffTurns > 0;
    }

    /**
     * Indicates whether a defense buff is currently active.
     *
     * @return {@code true} if defense buff turns remain
     */
    public boolean hasDefenseBuff() {
        return defenseBuffTurns > 0;
    }

    /**
     * Checks whether the character is still alive.
     *
     * @return {@code true} if {@code currentHp > 0}
     */
    public boolean isAlive() {
        return currentHp > 0;
    }

    /**
     * Returns the attack multiplier from {@link StatusEffect#CHILL} (0.80 when chilled, 1.0 otherwise).
     *
     * @return chill attack multiplier
     */
    public double getChillAttackMultiplier() {
        return chillTurns > 0 ? (1.0 - Constants.CHILL_ATTACK_REDUCTION) : 1.0;
    }

    /**
     * Computes effective attack including active combat buffs, chill debuff, and subclass modifiers.
     *
     * @return effective attack value
     */
    public int getEffectiveAttack() {
        return Math.max(1, (int) Math.round(baseAttack * getAttackBuffMultiplier() * getChillAttackMultiplier()));
    }

    /**
     * Returns the defense multiplier from corrosive {@link StatusEffect#POISON} (0.80 when poisoned, 1.0 otherwise).
     *
     * @return poison defense multiplier
     */
    public double getPoisonDefenseMultiplier() {
        return poisonTurns > 0 ? (1.0 - Constants.POISON_DEFENSE_REDUCTION) : 1.0;
    }

    /**
     * Computes effective defense including active combat buffs, poison corrosion debuff, and subclass modifiers.
     *
     * @return effective defense value
     */
    public int getEffectiveDefense() {
        return Math.max(0, (int) Math.round(baseDefense * getDefenseBuffMultiplier() * getPoisonDefenseMultiplier()));
    }

    /**
     * Applies final calculated damage to this character's HP, clamping at 0.
     *
     * @param damage calculated damage amount
     * @return actual HP lost
     */
    public int receiveDamage(int damage) {
        int actual = Math.max(0, Math.min(currentHp, damage));
        currentHp = clampHp(currentHp - actual);
        return actual;
    }

    /**
     * Restores HP up to {@link #maxHp}.
     *
     * @param amount HP to restore
     * @return actual HP restored
     */
    public int heal(int amount) {
        if (amount <= 0 || !isAlive()) {
            return 0;
        }
        int previous = currentHp;
        currentHp = clampHp(currentHp + amount);
        return currentHp - previous;
    }

    /**
     * Attempts to apply a non-stackable attack buff.
     *
     * @param multiplier attack multiplier (e.g., 1.30 for +30% ATK)
     * @param turns      duration in turns
     * @return {@code true} if applied, or {@code false} if an attack buff is already active
     */
    public boolean applyAttackBuff(double multiplier, int turns) {
        if (attackBuffTurns > 0) {
            return false;
        }
        applyAttackBuffInternal(multiplier, turns);
        return true;
    }

    /**
     * Applies or refreshes a defense boost effect.
     *
     * @param multiplier defense multiplier (e.g., 1.50 for +50% DEF)
     * @param turns      duration in turns
     */
    public void applyDefenseBuff(double multiplier, int turns) {
        applyDefenseBuffInternal(multiplier, turns);
    }

    /**
     * Advances all buff durations by one turn at the end of a round.
     */
    public void tickTurnEffects() {
        tickTurnEffects(true, true);
    }

    /**
     * Selectively advances attack and/or defense buff durations by one turn.
     *
     * @param tickAttack  whether to decrement attack buff duration
     * @param tickDefense whether to decrement defense buff duration
     */
    public void tickTurnEffects(boolean tickAttack, boolean tickDefense) {
        if (tickAttack && attackBuffTurns > 0) {
            attackBuffTurns--;
            if (attackBuffTurns == 0) {
                attackBuffMultiplier = 1.0;
            }
        }
        if (tickDefense && defenseBuffTurns > 0) {
            defenseBuffTurns--;
            if (defenseBuffTurns == 0) {
                defenseBuffMultiplier = 1.0;
            }
        }
    }

    /**
     * Inflicts or refreshes {@link StatusEffect#BURN} for at least {@code turns} turns.
     *
     * @param turns duration in turns
     * @return {@code true} if newly inflicted, {@code false} if already burning (duration refreshed)
     */
    public boolean inflictBurn(int turns) {
        if (turns <= 0 || !isAlive()) {
            return false;
        }
        boolean wasActive = this.burnTurns > 0;
        this.burnTurns = Math.max(this.burnTurns, turns);
        return !wasActive;
    }

    /**
     * Inflicts or refreshes {@link StatusEffect#POISON} for at least {@code turns} turns.
     *
     * @param turns duration in turns
     * @return {@code true} if newly inflicted, {@code false} if already poisoned (duration refreshed)
     */
    public boolean inflictPoison(int turns) {
        if (turns <= 0 || !isAlive()) {
            return false;
        }
        boolean wasActive = this.poisonTurns > 0;
        this.poisonTurns = Math.max(this.poisonTurns, turns);
        return !wasActive;
    }

    /**
     * Checks whether this character is currently afflicted with Burn.
     *
     * @return {@code true} if {@code burnTurns > 0}
     */
    public boolean hasBurn() {
        return burnTurns > 0;
    }

    /**
     * Returns remaining turns of Burn.
     *
     * @return remaining burn turns
     */
    public int getBurnTurns() {
        return burnTurns;
    }

    /**
     * Checks whether this character is currently afflicted with Poison.
     *
     * @return {@code true} if {@code poisonTurns > 0}
     */
    public boolean hasPoison() {
        return poisonTurns > 0;
    }

    /**
     * Returns remaining turns of Poison.
     *
     * @return remaining poison turns
     */
    public int getPoisonTurns() {
        return poisonTurns;
    }

    /**
     * Inflicts or refreshes {@link StatusEffect#CHILL} for at least {@code turns} turns.
     *
     * @param turns duration in turns
     * @return {@code true} if newly inflicted, {@code false} if already chilled (duration refreshed)
     */
    public boolean inflictChill(int turns) {
        if (turns <= 0 || !isAlive()) {
            return false;
        }
        boolean wasActive = this.chillTurns > 0;
        this.chillTurns = Math.max(this.chillTurns, turns);
        return !wasActive;
    }

    /**
     * Checks whether this character is currently afflicted with Chill.
     *
     * @return {@code true} if {@code chillTurns > 0}
     */
    public boolean hasChill() {
        return chillTurns > 0;
    }

    /**
     * Returns remaining turns of Chill.
     *
     * @return remaining chill turns
     */
    public int getChillTurns() {
        return chillTurns;
    }

    /**
     * Decrements one turn from active Burn, Poison, and Chill durations.
     */
    public void decrementStatusDurations() {
        if (burnTurns > 0) {
            burnTurns--;
        }
        if (poisonTurns > 0) {
            poisonTurns--;
        }
        if (chillTurns > 0) {
            chillTurns--;
        }
    }

    /**
     * Clears active Burn, Poison, and Chill afflictions.
     */
    public void clearStatusEffects() {
        this.burnTurns = 0;
        this.poisonTurns = 0;
        this.chillTurns = 0;
    }

    /**
     * Resets temporary battle-scoped stances, buffs, and status effects between battles.
     */
    public void clearTemporaryBattleEffects() {
        this.defending = false;
        this.attackBuffTurns = 0;
        this.attackBuffMultiplier = 1.0;
        this.defenseBuffTurns = 0;
        this.defenseBuffMultiplier = 1.0;
        this.burnTurns = 0;
        this.poisonTurns = 0;
        this.chillTurns = 0;
    }

    /**
     * Returns a short role or archetype title for UI headers and combat descriptions.
     *
     * @return role title
     */
    public abstract String getRoleTitle();

    /**
     * Protected helper to clamp an HP value within {@code [0, maxHp]}.
     *
     * @param hp candidate HP
     * @return clamped HP
     */
    protected int clampHp(int hp) {
        return Math.max(0, Math.min(maxHp, hp));
    }

    /**
     * Protected helper to update maximum HP safely.
     *
     * @param maxHp new max HP (at least 1)
     */
    protected void setMaxHp(int maxHp) {
        this.maxHp = Math.max(1, maxHp);
        this.currentHp = clampHp(this.currentHp);
    }

    /**
     * Protected helper to set current HP within valid bounds.
     *
     * @param currentHp new current HP
     */
    protected void setCurrentHp(int currentHp) {
        this.currentHp = clampHp(currentHp);
    }

    /**
     * Protected helper to adjust base attack.
     *
     * @param baseAttack new base attack (at least 1)
     */
    protected void setBaseAttack(int baseAttack) {
        this.baseAttack = Math.max(1, baseAttack);
    }

    /**
     * Protected helper to adjust base defense.
     *
     * @param baseDefense new base defense (at least 0)
     */
    protected void setBaseDefense(int baseDefense) {
        this.baseDefense = Math.max(0, baseDefense);
    }

    /**
     * Protected helper to set attack buff state directly.
     *
     * @param multiplier attack multiplier
     * @param turns      duration in turns
     */
    protected void applyAttackBuffInternal(double multiplier, int turns) {
        this.attackBuffMultiplier = Math.max(1.0, multiplier);
        this.attackBuffTurns = Math.max(0, turns);
    }

    /**
     * Protected helper to set defense buff state directly.
     *
     * @param multiplier defense multiplier
     * @param turns      duration in turns
     */
    protected void applyDefenseBuffInternal(double multiplier, int turns) {
        this.defenseBuffMultiplier = Math.max(1.0, multiplier);
        this.defenseBuffTurns = Math.max(0, turns);
    }
}
