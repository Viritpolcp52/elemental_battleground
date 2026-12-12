package com.elementalbattleground.battle;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Character;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.model.StatusEffect;
import com.elementalbattleground.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates turn-based combat between a {@link PlayerMonster} and an {@link Enemy}.
 * Enforces strict turn ordering ({@code Player -> Check Enemy -> Enemy AI -> Status Effects -> Check Outcomes})
 * with zero UI or threading dependencies.
 */
public class BattleSystem {

    /**
     * Actions available to the player during their turn.
     */
    public enum PlayerAction {
        ATTACK,
        DEFEND,
        HEAL,
        BUFF,
        SKILL
    }

    private final PlayerMonster player;
    private final Enemy enemy;
    private final DamageCalculator damageCalculator;
    private final EnemyAI enemyAI;
    private final TurnManager turnManager;
    private final List<BattleListener> listeners;

    private boolean skipPlayerAtkBuffTickThisRound;
    private boolean skipEnemyAtkBuffTickThisRound;

    /**
     * Creates a {@code BattleSystem} with default {@link DamageCalculator} and {@link EnemyAI}.
     *
     * @param player active player monster
     * @param enemy  current wave enemy or boss
     */
    public BattleSystem(PlayerMonster player, Enemy enemy) {
        this(player, enemy, new DamageCalculator(), new EnemyAI(), new TurnManager());
    }

    /**
     * Creates a {@code BattleSystem} with injectable collaborators for testing.
     *
     * @param player           active player monster
     * @param enemy            current wave enemy
     * @param damageCalculator damage calculation strategy
     * @param enemyAI          enemy decision strategy
     * @param turnManager      turn state tracker
     */
    public BattleSystem(
            PlayerMonster player,
            Enemy enemy,
            DamageCalculator damageCalculator,
            EnemyAI enemyAI,
            TurnManager turnManager) {
        if (player == null || enemy == null) {
            throw new IllegalArgumentException("Player and enemy must not be null.");
        }
        this.player = player;
        this.enemy = enemy;
        this.damageCalculator = damageCalculator != null ? damageCalculator : new DamageCalculator();
        this.enemyAI = enemyAI != null ? enemyAI : new EnemyAI();
        this.turnManager = turnManager != null ? turnManager : new TurnManager();
        this.listeners = new ArrayList<>();
        this.player.prepareForNewBattle();
        this.enemy.clearTemporaryBattleEffects();
        this.turnManager.reset();
    }

    /**
     * Registers a {@link BattleListener} to receive combat event notifications.
     *
     * @param listener listener instance
     */
    public void addListener(BattleListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public PlayerMonster getPlayer() {
        return player;
    }

    public Enemy getEnemy() {
        return enemy;
    }

    public TurnManager getTurnManager() {
        return turnManager;
    }

    public DamageCalculator getDamageCalculator() {
        return damageCalculator;
    }

    /**
     * Checks whether the battle has ended (either combatant defeated or turn phase marked over).
     *
     * @return {@code true} if battle is finished
     */
    public boolean isBattleOver() {
        return !player.isAlive()
                || !enemy.isAlive()
                || turnManager.getCurrentPhase() == TurnManager.TurnPhase.BATTLE_OVER;
    }

    /**
     * Executes a base player action ({@link PlayerAction#ATTACK}, {@link PlayerAction#DEFEND},
     * {@link PlayerAction#HEAL}, or {@link PlayerAction#BUFF}).
     *
     * @param action chosen player action
     * @return {@link BattleActionResult} describing the outcome
     */
    public BattleActionResult executePlayerAction(PlayerAction action) {
        return executePlayerAction(action, null);
    }

    /**
     * Executes a player turn action, optionally with an {@link ActiveSkill} when
     * {@code action == PlayerAction.SKILL}.
     *
     * @param action chosen player action
     * @param skill  active skill to cast (required when {@code action == SKILL})
     * @return {@link BattleActionResult} describing the outcome
     */
    public BattleActionResult executePlayerAction(PlayerAction action, ActiveSkill skill) {
        if (!turnManager.isPlayerInputAllowed() || isBattleOver()) {
            return BattleActionResult.rejected(player.getName(), "Cannot act right now.");
        }
        if (action == null) {
            return BattleActionResult.rejected(player.getName(), "No action selected.");
        }

        // Player's previous turn defend stance only lasts until the start of their next turn.
        player.setDefending(false);

        BattleActionResult result = switch (action) {
            case ATTACK -> performPlayerBasicAttack();
            case DEFEND -> performPlayerDefend();
            case HEAL -> performPlayerHeal();
            case BUFF -> performPlayerBuff();
            case SKILL -> performPlayerSkill(skill);
        };

        if (!result.isExecuted()) {
            return result;
        }

        // Enemy's defending stance expires after absorbing/withstanding this player turn.
        enemy.setDefending(false);

        if (!enemy.isAlive()) {
            turnManager.markBattleOver();
            notifyAction(result);
            notifyBattleEnd(true);
        } else {
            turnManager.advanceToEnemyTurn();
            notifyAction(result);
        }
        return result;
    }

    /**
     * Executes the enemy AI turn following the player's action.
     * Applies end-of-round status effects (Burn/Poison), Regeneration, and buff ticks.
     *
     * @return {@link BattleActionResult} describing the enemy's action and round-end status ticks
     */
    public BattleActionResult executeEnemyTurn() {
        if (turnManager.getCurrentPhase() != TurnManager.TurnPhase.ENEMY_TURN || isBattleOver()) {
            return BattleActionResult.rejected(enemy.getName(), "Not enemy's turn.");
        }

        enemy.setDefending(false);

        EnemyAI.EnemyDecision decision = enemyAI.decide(enemy, player, turnManager.getTurnNumber());
        List<String> logs = new ArrayList<>();
        int damageDealt = 0;
        boolean crit = false;
        String effectiveness = "";
        boolean secondWind = false;
        StatusEffect inflictedStatus = null;
        String actionName;

        switch (decision.getMoveType()) {
            case DEFEND -> {
                actionName = "Defend";
                enemy.setDefending(true);
                logs.add(enemy.getName() + " braces for impact! (Next damage reduced by 50%)");
            }
            case BUFF -> {
                actionName = "Power Surge";
                boolean applied = enemy.applyAttackBuff(
                        Constants.ATTACK_BUFF_MULTIPLIER,
                        Constants.ATTACK_BUFF_DURATION
                );
                if (applied) {
                    skipEnemyAtkBuffTickThisRound = true;
                    logs.add(enemy.getName() + " surges with power! (+30% ATK for 2 turns)");
                } else {
                    actionName = "Attack";
                    DamageResult dmg = damageCalculator.calculateDamage(
                            enemy, player, enemy.getElement(), 1.0, true
                    );
                    damageDealt = player.receiveDamage(dmg.getDamage());
                    crit = dmg.isCritical();
                    effectiveness = dmg.getEffectivenessMessage();
                    secondWind = player.consumeSecondWindTriggeredFlag();
                    appendAttackLogs(logs, enemy, "attacks", player,
                            "Basic Attack - " + enemy.getElement().getDisplayName(), damageDealt, dmg, secondWind);
                    if (player.isAlive()) {
                        inflictedStatus = tryInflictElementalStatus(enemy.getElement(), false, player, logs);
                    }
                }
            }
            case SPECIAL -> {
                ActiveSkill special = decision.getSpecialSkill();
                actionName = special.getName();
                Element attackElem = special.resolveElement(enemy);
                DamageResult dmg = damageCalculator.calculateDamage(
                        enemy, player, attackElem, special.getPowerMultiplier(), true
                );
                damageDealt = player.receiveDamage(dmg.getDamage());
                crit = dmg.isCritical();
                effectiveness = dmg.getEffectivenessMessage();
                secondWind = player.consumeSecondWindTriggeredFlag();
                appendAttackLogs(logs, enemy, "casts " + special.getName() + " on", player,
                        special.getName() + " - " + attackElem.getDisplayName(), damageDealt, dmg, secondWind);
                if (player.isAlive()) {
                    inflictedStatus = tryInflictElementalStatus(attackElem, true, player, logs);
                }
            }
            case ATTACK -> {
                actionName = "Attack";
                DamageResult dmg = damageCalculator.calculateDamage(
                        enemy, player, enemy.getElement(), 1.0, true
                );
                damageDealt = player.receiveDamage(dmg.getDamage());
                crit = dmg.isCritical();
                effectiveness = dmg.getEffectivenessMessage();
                secondWind = player.consumeSecondWindTriggeredFlag();
                appendAttackLogs(logs, enemy, "attacks", player,
                        "Basic Attack - " + enemy.getElement().getDisplayName(), damageDealt, dmg, secondWind);
                if (player.isAlive()) {
                    inflictedStatus = tryInflictElementalStatus(enemy.getElement(), false, player, logs);
                }
            }
            default -> actionName = "Wait";
        }

        // Player's defend stance expires after enemy finishes its attack.
        player.setDefending(false);

        // Apply end-of-round status effects (Burn / Poison) on both combatants.
        int statusDmgToEnemy = applyStatusDamageTick(enemy, logs);
        int statusDmgToPlayer = 0;
        if (player.isAlive()) {
            statusDmgToPlayer = applyStatusDamageTick(player, logs);
            if (player.consumeSecondWindTriggeredFlag()) {
                secondWind = true;
                logs.add(String.format("SECOND WIND! %s survives the affliction with %d HP!",
                        player.getName(), player.getCurrentHp()));
            }
        }

        boolean playerDefeated = !player.isAlive();
        boolean enemyDefeatedByStatus = !enemy.isAlive();
        int regenHealed = 0;

        if (playerDefeated || enemyDefeatedByStatus) {
            turnManager.markBattleOver();
        } else {
            int regen = player.getRegenerationAmount();
            if (regen > 0 && player.getCurrentHp() < player.getMaxHp()) {
                regenHealed = player.heal(regen);
                if (regenHealed > 0) {
                    logs.add(String.format("%s heals +%d HP! (Regeneration)", player.getName(), regenHealed));
                }
            }
            tickRoundBuffs();
            turnManager.advanceToNextPlayerTurn();
        }

        BattleActionResult result = new BattleActionResult(
                true,
                enemy.getName(),
                actionName,
                damageDealt,
                regenHealed,
                crit,
                effectiveness,
                secondWind,
                playerDefeated,
                inflictedStatus,
                statusDmgToPlayer,
                statusDmgToEnemy,
                logs
        );

        notifyAction(result);
        if (playerDefeated) {
            notifyBattleEnd(false);
        } else if (enemyDefeatedByStatus) {
            notifyBattleEnd(true);
        }
        return result;
    }

    private BattleActionResult performPlayerBasicAttack() {
        DamageResult dmg = damageCalculator.calculateDamage(
                player, enemy, player.getElement(), 1.0, true
        );
        int dealt = enemy.receiveDamage(dmg.getDamage());
        List<String> logs = new ArrayList<>();
        appendAttackLogs(logs, player, "attacks", enemy,
                "Basic Attack - " + player.getElement().getDisplayName(), dealt, dmg, false);

        StatusEffect status = null;
        if (enemy.isAlive()) {
            status = tryInflictElementalStatus(player.getElement(), false, enemy, logs);
        }

        return new BattleActionResult(
                true,
                player.getName(),
                "Attack",
                dealt,
                0,
                dmg.isCritical(),
                dmg.getEffectivenessMessage(),
                false,
                !enemy.isAlive(),
                status,
                0,
                0,
                logs
        );
    }

    private BattleActionResult performPlayerDefend() {
        player.setDefending(true);
        List<String> logs = List.of(
                player.getName() + " takes a defensive stance! Incoming damage reduced by 50%."
        );
        return new BattleActionResult(
                true, player.getName(), "Defend", 0, 0, false, "", false, false, logs
        );
    }

    private BattleActionResult performPlayerHeal() {
        if (!player.canUseHeal()) {
            return BattleActionResult.rejected(
                    player.getName(),
                    "No HEAL charges remaining in this battle!"
            );
        }
        player.consumeHealUse();
        int healed = player.heal(Constants.HEAL_ACTION_AMOUNT);
        List<String> logs = List.of(
                String.format("%s heals +%d HP! (HEAL | %d uses left)",
                        player.getName(), healed, player.getHealUsesRemaining())
        );
        return new BattleActionResult(
                true, player.getName(), "Heal", 0, healed, false, "", false, false, logs
        );
    }

    private BattleActionResult performPlayerBuff() {
        boolean applied = player.applyAttackBuff(
                Constants.ATTACK_BUFF_MULTIPLIER,
                Constants.ATTACK_BUFF_DURATION
        );
        if (!applied) {
            return BattleActionResult.rejected(
                    player.getName(),
                    "ATK Buff is already active and cannot stack!"
            );
        }
        skipPlayerAtkBuffTickThisRound = true;
        List<String> logs = List.of(
                player.getName() + " powers up! (+30% ATK for 2 turns)"
        );
        return new BattleActionResult(
                true, player.getName(), "Buff", 0, 0, false, "", false, false, logs
        );
    }

    private BattleActionResult performPlayerSkill(ActiveSkill skill) {
        if (skill == null) {
            return BattleActionResult.rejected(player.getName(), "No skill selected.");
        }
        if (!player.hasSkill(skill.getId())) {
            return BattleActionResult.rejected(player.getName(), player.getName() + " has not learned " + skill.getName() + ".");
        }
        if (!player.hasEnoughMp(skill.getMpCost())) {
            return BattleActionResult.rejected(
                    player.getName(),
                    String.format("Not enough MP for %s (requires %d MP)!", skill.getName(), skill.getMpCost())
            );
        }

        player.spendMp(skill.getMpCost());
        List<String> logs = new ArrayList<>();
        int damageDealt = 0;
        int healed = 0;
        boolean crit = false;
        String effectiveness = "";
        StatusEffect status = null;

        if (skill.getPowerMultiplier() > 0.0) {
            Element attackElement = skill.resolveElement(player);
            DamageResult dmg = damageCalculator.calculateDamage(
                    player, enemy, attackElement, skill.getPowerMultiplier(), true
            );
            damageDealt = enemy.receiveDamage(dmg.getDamage());
            crit = dmg.isCritical();
            effectiveness = dmg.getEffectivenessMessage();
            appendAttackLogs(logs, player, "uses " + skill.getName() + " on", enemy,
                    skill.getName() + " - " + attackElement.getDisplayName(), damageDealt, dmg, false);
            if (enemy.isAlive()) {
                status = tryInflictElementalStatus(attackElement, true, enemy, logs);
            }
        } else {
            logs.add(player.getName() + " activates " + skill.getName() + "!");
        }

        if (skill.getDefenseBoostTurns() > 0 && skill.getDefenseBoostMultiplier() > 1.0) {
            player.applyDefenseBuff(skill.getDefenseBoostMultiplier(), skill.getDefenseBoostTurns());
            int pct = (int) Math.round((skill.getDefenseBoostMultiplier() - 1.0) * 100);
            logs.add(String.format("%s gains +%d%% DEF for %d turns!",
                    player.getName(), pct, skill.getDefenseBoostTurns()));
        }

        if (skill.getHealAmount() > 0) {
            healed = player.heal(skill.getHealAmount());
            logs.add(String.format("%s heals +%d HP! (%s)",
                    player.getName(), healed, skill.getName()));
        }
        if (skill.getEffectType() == ActiveSkill.EffectType.SHIELD_AND_HEAL
                && (player.hasBurn() || player.hasPoison() || player.hasChill())) {
            player.clearStatusEffects();
            logs.add(player.getName() + " cleanses all status afflictions!");
        }

        return new BattleActionResult(
                true,
                player.getName(),
                skill.getName(),
                damageDealt,
                healed,
                crit,
                effectiveness,
                false,
                !enemy.isAlive(),
                status,
                0,
                0,
                logs
        );
    }

    private StatusEffect tryInflictElementalStatus(
            Element attackElement,
            boolean isSkill,
            Character target,
            List<String> logs) {
        if (attackElement == Element.FIRE) {
            double chance = isSkill ? Constants.FIRE_SKILL_BURN_CHANCE : Constants.FIRE_ATTACK_BURN_CHANCE;
            if (damageCalculator.rollChance(chance)) {
                target.inflictBurn(Constants.STATUS_EFFECT_DURATION);
                logs.add(String.format("BURN! %s is set ablaze for %d turns! (7%% Max HP/turn)",
                        target.getName(), Constants.STATUS_EFFECT_DURATION));
                return StatusEffect.BURN;
            }
        } else if (attackElement == Element.WATER) {
            double chance = isSkill ? Constants.WATER_SKILL_CHILL_CHANCE : Constants.WATER_ATTACK_CHILL_CHANCE;
            if (damageCalculator.rollChance(chance)) {
                target.inflictChill(Constants.STATUS_EFFECT_DURATION);
                logs.add(String.format("CHILL! %s is frozen (-20%% ATK, 4%% Max HP/turn for %d turns)!",
                        target.getName(), Constants.STATUS_EFFECT_DURATION));
                return StatusEffect.CHILL;
            }
        } else if (attackElement == Element.GRASS) {
            double chance = isSkill ? Constants.GRASS_SKILL_POISON_CHANCE : Constants.GRASS_ATTACK_POISON_CHANCE;
            if (damageCalculator.rollChance(chance)) {
                target.inflictPoison(Constants.STATUS_EFFECT_DURATION);
                logs.add(String.format("POISON! %s is corroded (-20%% DEF, 5%% Max HP/turn for %d turns)!",
                        target.getName(), Constants.STATUS_EFFECT_DURATION));
                return StatusEffect.POISON;
            }
        }
        return null;
    }

    private int applyStatusDamageTick(Character target, List<String> logs) {
        if (!target.isAlive()) {
            return 0;
        }
        int totalDamage = 0;
        if (target.hasBurn()) {
            int rawBurn = Math.max(Constants.MIN_BURN_DAMAGE,
                    (int) Math.round(target.getMaxHp() * Constants.BURN_HP_PERCENT));
            int burnDmg = target.receiveDamage(rawBurn);
            totalDamage += burnDmg;
            logs.add(String.format("%s takes %d DMG! (BURN)", target.getName(), burnDmg));
        }
        if (target.isAlive() && target.hasPoison()) {
            int rawPoison = Math.max(Constants.MIN_POISON_DAMAGE,
                    (int) Math.round(target.getMaxHp() * Constants.POISON_HP_PERCENT));
            int poisonDmg = target.receiveDamage(rawPoison);
            totalDamage += poisonDmg;
            logs.add(String.format("%s takes %d DMG! (POISON)", target.getName(), poisonDmg));
        }
        if (target.isAlive() && target.hasChill()) {
            int rawChill = Math.max(Constants.MIN_CHILL_DAMAGE,
                    (int) Math.round(target.getMaxHp() * Constants.CHILL_HP_PERCENT));
            int chillDmg = target.receiveDamage(rawChill);
            totalDamage += chillDmg;
            logs.add(String.format("%s takes %d DMG! (CHILL)", target.getName(), chillDmg));
        }
        target.decrementStatusDurations();
        return totalDamage;
    }

    private void tickRoundBuffs() {
        player.tickTurnEffects(!skipPlayerAtkBuffTickThisRound, true);
        skipPlayerAtkBuffTickThisRound = false;

        enemy.tickTurnEffects(!skipEnemyAtkBuffTickThisRound, true);
        skipEnemyAtkBuffTickThisRound = false;
    }

    private void appendAttackLogs(
            List<String> logs,
            Character attacker,
            String verb,
            Character defender,
            String source,
            int damage,
            DamageResult dmg,
            boolean secondWind) {
        StringBuilder line = new StringBuilder();
        line.append(String.format("%s %s %s -> %d DMG! (%s)",
                attacker.getName(), verb, defender.getName(), damage, source));

        if (dmg.isCritical()) {
            line.append(" CRIT!");
        }
        if (dmg.isTargetDefending()) {
            line.append(" (Blocked 50%)");
        }
        logs.add(line.toString());

        String effectiveness = dmg.getEffectivenessMessage();
        if (effectiveness != null && !effectiveness.isEmpty()) {
            logs.add(effectiveness);
        }
        if (secondWind) {
            logs.add(String.format("SECOND WIND! %s survives with %d HP!",
                    player.getName(), player.getCurrentHp()));
        }
    }

    private void notifyAction(BattleActionResult result) {
        for (BattleListener listener : listeners) {
            listener.onActionExecuted(result);
        }
    }

    private void notifyBattleEnd(boolean playerWon) {
        for (BattleListener listener : listeners) {
            listener.onBattleEnded(playerWon);
        }
    }
}
