package com.elementalbattleground;

import com.elementalbattleground.battle.BattleActionResult;
import com.elementalbattleground.battle.BattleListener;
import com.elementalbattleground.battle.BattleSystem;
import com.elementalbattleground.battle.DamageCalculator;
import com.elementalbattleground.battle.EnemyAI;
import com.elementalbattleground.battle.TurnManager;
import com.elementalbattleground.enemy.AbyssKing;
import com.elementalbattleground.enemy.ForestSlime;
import com.elementalbattleground.enemy.ThornBeast;
import com.elementalbattleground.factory.SkillFactory;
import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.model.StatusEffect;
import com.elementalbattleground.monster.FireMonster;
import com.elementalbattleground.monster.GrassMonster;
import com.elementalbattleground.monster.WaterMonster;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link BattleSystem}, {@link TurnManager}, {@link BattleActionResult},
 * and {@link BattleListener}.
 */
@DisplayName("BattleSystem & TurnManager Tests")
class BattleSystemTest {

    private DamageCalculator noCritCalculator() {
        return new DamageCalculator(new Random() {
            @Override
            public double nextDouble() {
                return 0.99; // Never rolls a random critical hit
            }
        });
    }

    @Test
    @DisplayName("Strict turn order prevents out-of-turn actions and advances round counter")
    void testStrictTurnOrder() {
        PlayerMonster ignis = new FireMonster();
        Enemy slime = new ForestSlime();
        TurnManager turnManager = new TurnManager();
        BattleSystem battle = new BattleSystem(ignis, slime, noCritCalculator(), new EnemyAI(), turnManager);

        assertEquals(1, turnManager.getTurnNumber());
        assertTrue(turnManager.isPlayerInputAllowed());

        // Enemy cannot act before player
        assertFalse(battle.executeEnemyTurn().isExecuted());

        // Player acts -> shifts to ENEMY_TURN
        BattleActionResult playerRes = battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        assertTrue(playerRes.isExecuted());
        assertEquals(TurnManager.TurnPhase.ENEMY_TURN, turnManager.getCurrentPhase());
        assertFalse(turnManager.isPlayerInputAllowed());

        // Second consecutive player action rejected
        assertFalse(battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK).isExecuted());

        // Enemy acts -> shifts to Turn 2 PLAYER_TURN
        BattleActionResult enemyRes = battle.executeEnemyTurn();
        assertTrue(enemyRes.isExecuted());
        assertEquals(2, turnManager.getTurnNumber());
        assertEquals(TurnManager.TurnPhase.PLAYER_TURN, turnManager.getCurrentPhase());
    }

    @Test
    @DisplayName("DEFEND halves incoming enemy damage and expires after the enemy turn")
    void testDefendReducesDamageAndExpires() {
        PlayerMonster terra = new GrassMonster(); // 13 DEF
        Enemy slime = new ForestSlime();         // 11 ATK, Grass
        BattleSystem battle = new BattleSystem(terra, slime, noCritCalculator(), new EnemyAI(), new TurnManager());

        BattleActionResult defend = battle.executePlayerAction(BattleSystem.PlayerAction.DEFEND);
        assertTrue(defend.isExecuted());
        assertTrue(terra.isDefending());

        // Raw = 11 - (13 * 0.4) = 5.8; * 0.5 (defend) = 2.9 -> 3
        BattleActionResult enemyHitWhileDefending = battle.executeEnemyTurn();
        assertEquals(3, enemyHitWhileDefending.getDamageDealt());
        assertFalse(terra.isDefending(), "Defend stance must reset after enemy turn");

        // Next turn without defending: 5.8 -> 6
        battle.executePlayerAction(BattleSystem.PlayerAction.BUFF);
        BattleActionResult enemyHitUnprotected = battle.executeEnemyTurn();
        assertEquals(6, enemyHitUnprotected.getDamageDealt());
    }

    @Test
    @DisplayName("HEAL restores +25 HP up to 2 times per battle and BUFF grants non-stackable +30% ATK for 2 attacks")
    void testHealLimitAndNonStackableBuffDuration() {
        PlayerMonster ignis = new FireMonster();
        ignis.receiveDamage(60); // HP = 40/100
        Enemy boss = new AbyssKing(); // High HP so it survives through Turn 6
        BattleSystem battle = new BattleSystem(ignis, boss, noCritCalculator(), new EnemyAI(), new TurnManager());

        // Heal 1 -> 65 HP
        assertTrue(battle.executePlayerAction(BattleSystem.PlayerAction.HEAL).isExecuted());
        assertEquals(65, ignis.getCurrentHp());
        assertEquals(1, ignis.getHealUsesRemaining());
        battle.executeEnemyTurn();

        // Heal 2 -> 90 HP (or slightly less if enemy hit)
        int hpBeforeSecondHeal = ignis.getCurrentHp();
        assertTrue(battle.executePlayerAction(BattleSystem.PlayerAction.HEAL).isExecuted());
        assertEquals(hpBeforeSecondHeal + 25, ignis.getCurrentHp());
        assertEquals(0, ignis.getHealUsesRemaining());
        battle.executeEnemyTurn();

        // Heal 3 -> rejected
        assertFalse(battle.executePlayerAction(BattleSystem.PlayerAction.HEAL).isExecuted());

        // Buff on Turn 3
        assertTrue(battle.executePlayerAction(BattleSystem.PlayerAction.BUFF).isExecuted());
        assertTrue(ignis.hasAttackBuff());
        assertFalse(battle.executePlayerAction(BattleSystem.PlayerAction.BUFF).isExecuted());
        battle.executeEnemyTurn();

        // Turn 4: still has full 2 turns remaining for attacks
        assertEquals(2, ignis.getAttackBuffTurns());
        battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        battle.executeEnemyTurn();

        // Turn 5: 1 turn remaining
        assertEquals(1, ignis.getAttackBuffTurns());
        battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        battle.executeEnemyTurn();

        // Turn 6: buff expired
        assertFalse(ignis.hasAttackBuff());
    }

    @Test
    @DisplayName("Active skills spend MP, reject insufficient MP, and apply damage, heal, and shield effects")
    void testActiveSkillExecutionAndMpCheck() {
        PlayerMonster aqua = new WaterMonster(); // Signature: Aqua Wave (25 MP, 1.35x + 22 heal)
        aqua.receiveDamage(30); // HP = 90/120
        Enemy slime = new ForestSlime();
        BattleSystem battle = new BattleSystem(aqua, slime, noCritCalculator(), new EnemyAI(), new TurnManager());

        ActiveSkill aquaWave = aqua.getSignatureSkill();
        BattleActionResult res = battle.executePlayerAction(BattleSystem.PlayerAction.SKILL, aquaWave);
        assertTrue(res.isExecuted());
        assertEquals(75, aqua.getCurrentMp());
        assertEquals(22, res.getHpHealed());
        assertEquals(112, aqua.getCurrentHp());
        assertTrue(res.getDamageDealt() > 0);
        battle.executeEnemyTurn();

        // Drain MP below 25 and confirm rejection
        aqua.spendMp(60); // 15 MP left
        BattleActionResult rejected = battle.executePlayerAction(BattleSystem.PlayerAction.SKILL, aquaWave);
        assertFalse(rejected.isExecuted());
        assertEquals(15, aqua.getCurrentMp());
    }

    @Test
    @DisplayName("Regeneration heals at round end and Second Wind prevents lethal blow once per battle")
    void testRegenerationAndSecondWind() {
        PlayerMonster testIgnis = new FireMonster();
        testIgnis.learnSkill(SkillFactory.createSkillById("passive_regeneration"));
        testIgnis.learnSkill(SkillFactory.createSkillById("passive_second_wind"));
        BattleSystem battle = new BattleSystem(
                testIgnis, new ForestSlime(), noCritCalculator(), new EnemyAI(), new TurnManager()
        );
        testIgnis.receiveDamage(95); // 5 HP left; Slime deals 5 dmg on Turn 1

        battle.executePlayerAction(BattleSystem.PlayerAction.BUFF);
        BattleActionResult enemyTurn = battle.executeEnemyTurn();

        assertTrue(enemyTurn.isSecondWindTriggered(), "Second Wind must trigger on first fatal hit");
        assertTrue(testIgnis.isAlive(), "Player must survive fatal hit via Second Wind");
        // Survives with 25% of 100 = 25 HP, then Regeneration adds +6 -> 31 HP
        assertEquals(31, testIgnis.getCurrentHp());
        assertFalse(testIgnis.canTriggerSecondWind(), "Second Wind can only trigger once per battle");

        // Drop HP to 4 and let enemy deal lethal damage again -> player dies
        testIgnis.receiveDamage(27);
        battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        BattleActionResult secondLethal = battle.executeEnemyTurn();
        assertFalse(secondLethal.isSecondWindTriggered());
        assertTrue(secondLethal.isTargetDefeated());
        assertFalse(testIgnis.isAlive());
    }

    @Test
    @DisplayName("BattleListener receives action and victory callbacks when enemy HP reaches 0")
    void testBattleListenerVictoryNotification() {
        PlayerMonster ignis = new FireMonster();
        Enemy slime = new ForestSlime();
        slime.receiveDamage(50); // 5 HP left

        BattleSystem battle = new BattleSystem(ignis, slime, noCritCalculator(), new EnemyAI(), new TurnManager());
        AtomicInteger actionCount = new AtomicInteger(0);
        AtomicBoolean endedCalled = new AtomicBoolean(false);
        AtomicBoolean wonFlag = new AtomicBoolean(false);

        battle.addListener(new BattleListener() {
            @Override
            public void onActionExecuted(BattleActionResult result) {
                actionCount.incrementAndGet();
            }

            @Override
            public void onBattleEnded(boolean playerWon) {
                endedCalled.set(true);
                wonFlag.set(playerWon);
            }
        });

        BattleActionResult finish = battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        assertTrue(finish.isTargetDefeated());
        assertTrue(battle.isBattleOver());
        assertEquals(1, actionCount.get());
        assertTrue(endedCalled.get());
        assertTrue(wonFlag.get());
    }

    @Test
    @DisplayName("Fire Burn status effect inflicts DoT damage, ticks duration, and can finish off an enemy")
    void testBurnStatusInflictionAndDotDamage() {
        PlayerMonster ignis = new FireMonster();
        Enemy wolf = new com.elementalbattleground.enemy.ShadowWolf(); // 90 HP, Neutral
        // Random returning 0.0 triggers both crit and Burn infliction
        DamageCalculator burnCalc = new DamageCalculator(new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        });
        BattleSystem battle = new BattleSystem(ignis, wolf, burnCalc, new EnemyAI(), new TurnManager());

        BattleActionResult attackRes = battle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        assertEquals(StatusEffect.BURN, attackRes.getInflictedStatus());
        assertTrue(wolf.hasBurn());
        assertEquals(2, wolf.getBurnTurns());

        int hpBeforeTick = wolf.getCurrentHp();
        BattleActionResult enemyTurn = battle.executeEnemyTurn();
        // ShadowWolf Max HP = 98 -> 7% = 6.86 -> 7 BURN damage
        assertEquals(7, enemyTurn.getStatusDamageToEnemy());
        assertEquals(hpBeforeTick - 7, wolf.getCurrentHp());
        assertEquals(1, wolf.getBurnTurns());

        // Drop wolf to 5 HP so end-of-round Burn finishes it off
        wolf.receiveDamage(wolf.getCurrentHp() - 5);
        battle.executePlayerAction(BattleSystem.PlayerAction.DEFEND);
        BattleActionResult lethalBurnTurn = battle.executeEnemyTurn();
        assertFalse(wolf.isAlive());
        assertTrue(battle.isBattleOver());
        assertEquals(5, lethalBurnTurn.getStatusDamageToEnemy());
    }

    @Test
    @DisplayName("Water CHILL (-20% ATK & 4% HP) and Grass POISON (-20% DEF & 5% HP) apply equalized effects")
    void testWaterChillAndGrassPoisonEffects() {
        PlayerMonster aqua = new WaterMonster();
        Enemy wolf = new com.elementalbattleground.enemy.ShadowWolf(); // 90 HP, 17 ATK, 8 DEF
        DamageCalculator alwaysProcCalc = new DamageCalculator(new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        });
        BattleSystem waterBattle = new BattleSystem(aqua, wolf, alwaysProcCalc, new EnemyAI(), new TurnManager());

        BattleActionResult aquaHit = waterBattle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        assertEquals(StatusEffect.CHILL, aquaHit.getInflictedStatus());
        assertTrue(wolf.hasChill());
        // 16 ATK * 0.80 = 12.8 -> 13 effective ATK while chilled
        assertEquals(13, wolf.getEffectiveAttack());

        int hpBeforeFrost = wolf.getCurrentHp();
        BattleActionResult wolfTurn = waterBattle.executeEnemyTurn();
        // 90 * 4% = 3.6 -> 4 frostbite damage
        assertEquals(4, wolfTurn.getStatusDamageToEnemy());
        assertEquals(hpBeforeFrost - 4, wolf.getCurrentHp());

        // Grass POISON test (-20% DEF & 5% Max HP)
        PlayerMonster terra = new GrassMonster();
        Enemy wolf2 = new com.elementalbattleground.enemy.ShadowWolf(); // 9 DEF
        BattleSystem grassBattle = new BattleSystem(terra, wolf2, alwaysProcCalc, new EnemyAI(), new TurnManager());
        BattleActionResult terraHit = grassBattle.executePlayerAction(BattleSystem.PlayerAction.ATTACK);
        assertEquals(StatusEffect.POISON, terraHit.getInflictedStatus());
        // 9 DEF * 0.80 = 7.2 -> 7 effective DEF while corroded by Poison
        assertEquals(7, wolf2.getEffectiveDefense());

        int hpBeforePoison = wolf2.getCurrentHp();
        BattleActionResult wolf2Turn = grassBattle.executeEnemyTurn();
        // 90 * 5% = 4.5 -> 5 POISON damage
        assertEquals(5, wolf2Turn.getStatusDamageToEnemy());
        assertEquals(hpBeforePoison - 5, wolf2.getCurrentHp());
    }
}
