package com.elementalbattleground;

import com.elementalbattleground.factory.MonsterFactory;
import com.elementalbattleground.game.GameManager;
import com.elementalbattleground.game.StageManager;
import com.elementalbattleground.game.WaveManager;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.GameState;
import com.elementalbattleground.model.Skill;
import com.elementalbattleground.util.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GameManager}, {@link StageManager}, and {@link WaveManager},
 * verifying the complete 3-stage x 3-wave campaign flow, MP recovery, reward transitions,
 * victory, and game-over states.
 */
@DisplayName("GameManager, StageManager & WaveManager Tests")
class GameManagerTest {

    @Test
    @DisplayName("StageManager and WaveManager track stage themes, boss waves, and wrap-around correctly")
    void testStageAndWaveManagers() {
        StageManager stageManager = new StageManager();
        WaveManager waveManager = new WaveManager();

        assertEquals(1, stageManager.getCurrentStage());
        assertEquals(Element.GRASS, stageManager.getCurrentStageThemeElement());
        assertEquals(1, waveManager.getCurrentWave());
        assertFalse(waveManager.isBossWave());

        assertFalse(waveManager.advanceWave()); // Wave 2
        assertEquals(2, waveManager.getCurrentWave());
        assertFalse(waveManager.advanceWave()); // Wave 3
        assertEquals(3, waveManager.getCurrentWave());
        assertTrue(waveManager.isBossWave());
        assertEquals(3, waveManager.getOverallBattleNumber(stageManager.getCurrentStage()));

        assertTrue(waveManager.advanceWave(), "Advancing past wave 3 wraps to wave 1 of next stage");
        assertTrue(stageManager.advanceStage());
        assertEquals(2, stageManager.getCurrentStage());
        assertEquals(Element.FIRE, stageManager.getCurrentStageThemeElement());
        assertEquals(1, waveManager.getCurrentWave());
        assertEquals(4, waveManager.getOverallBattleNumber(stageManager.getCurrentStage()));

        assertTrue(stageManager.advanceStage());
        assertTrue(stageManager.isFinalStage());
        assertFalse(stageManager.advanceStage(), "Cannot advance past Stage 3");
    }

    @Test
    @DisplayName("Full 9-wave campaign restores 20 MP per wave, offers rewards for Waves 1-8, and reaches VICTORY on Wave 9")
    void testFullNineWaveVictoryCampaign() {
        GameManager gm = new GameManager();
        assertEquals(GameState.MAIN_MENU, gm.getCurrentState());

        gm.startNewGameSelection();
        assertEquals(GameState.CHARACTER_SELECT, gm.getCurrentState());

        gm.selectMonsterAndStart(MonsterFactory.MonsterType.IGNIS);
        assertEquals(GameState.BATTLE, gm.getCurrentState());
        assertEquals("Forest Slime", gm.getCurrentEnemy().getName());

        // Simulate clearing Waves 1-8 with skill reward selection and 20 MP recovery
        for (int battleNum = 1; battleNum <= 8; battleNum++) {
            gm.getPlayer().spendMp(30); // Ensure MP is below 100 before win
            int mpBeforeWin = gm.getPlayer().getCurrentMp();

            GameState afterWin = gm.onBattleWon();
            assertEquals(GameState.REWARD, afterWin, "Battle " + battleNum + " should present skill rewards");
            assertEquals(mpBeforeWin + Constants.WAVE_WIN_MP_RESTORE, gm.getPlayer().getCurrentMp());

            List<Skill> rewards = gm.getPendingRewards();
            assertEquals(3, rewards.size());

            GameState nextState = gm.selectRewardAndAdvance(rewards.get(0));
            assertEquals(GameState.BATTLE, nextState);
        }

        // Wave 9 must be Abyss King (Stage 3 Boss)
        assertEquals(3, gm.getStageManager().getCurrentStage());
        assertEquals(3, gm.getWaveManager().getCurrentWave());
        assertEquals("Abyss King", gm.getCurrentEnemy().getName());
        assertTrue(gm.getCurrentEnemy().isBoss());

        // Winning Wave 9 skips reward screen and enters VICTORY
        GameState finalState = gm.onBattleWon();
        assertEquals(GameState.VICTORY, finalState);
        assertTrue(gm.getPendingRewards().isEmpty());
        assertEquals(9, gm.getWaveManager().getTotalWavesCleared());
    }

    @Test
    @DisplayName("Losing a battle transitions GameManager to GAME_OVER and returning to menu resets progress")
    void testGameOverAndReset() {
        GameManager gm = new GameManager();
        gm.selectMonsterAndStart(MonsterFactory.MonsterType.TERRA);

        assertEquals(GameState.GAME_OVER, gm.onBattleLost());
        assertEquals(GameState.GAME_OVER, gm.getCurrentState());

        gm.goToMainMenu();
        assertEquals(GameState.MAIN_MENU, gm.getCurrentState());
        assertNull(gm.getPlayer());
        assertEquals(1, gm.getStageManager().getCurrentStage());
        assertEquals(1, gm.getWaveManager().getCurrentWave());
    }

    @Test
    @DisplayName("Balance check: all three starters (IGNIS, AQUA, TERRA) can clear all 9 waves to VICTORY")
    void testAllThreeStartersCanClearFullCampaign() {
        for (MonsterFactory.MonsterType type : MonsterFactory.MonsterType.values()) {
            GameManager gm = new GameManager(
                    new StageManager(),
                    new WaveManager(),
                    new com.elementalbattleground.game.RewardManager(new java.util.Random(42)),
                    new com.elementalbattleground.battle.DamageCalculator(new java.util.Random(42))
            );
            gm.selectMonsterAndStart(type);

            for (int waveIdx = 1; waveIdx <= 9; waveIdx++) {
                com.elementalbattleground.battle.BattleSystem battle = gm.getCurrentBattle();
                com.elementalbattleground.model.PlayerMonster player = gm.getPlayer();
                com.elementalbattleground.model.Enemy enemy = gm.getCurrentEnemy();

                int safetyTurns = 0;
                while (!battle.isBattleOver() && safetyTurns < 40) {
                    safetyTurns++;
                    int turn = battle.getTurnManager().getTurnNumber();
                    com.elementalbattleground.model.ActiveSkill bestSkill = pickBestAffordableSkill(player, enemy);
                    if (player.getCurrentHp() < player.getMaxHp() * 0.55 && player.canUseHeal()) {
                        battle.executePlayerAction(com.elementalbattleground.battle.BattleSystem.PlayerAction.HEAL);
                    } else if (enemy.isBoss() && turn % 3 == 0 && player.getCurrentHp() < player.getMaxHp() * 0.70) {
                        battle.executePlayerAction(com.elementalbattleground.battle.BattleSystem.PlayerAction.DEFEND);
                    } else if (!player.hasAttackBuff() && player.getCurrentHp() > player.getMaxHp() * 0.45) {
                        battle.executePlayerAction(com.elementalbattleground.battle.BattleSystem.PlayerAction.BUFF);
                    } else if (bestSkill != null) {
                        battle.executePlayerAction(
                                com.elementalbattleground.battle.BattleSystem.PlayerAction.SKILL,
                                bestSkill
                        );
                    } else {
                        battle.executePlayerAction(com.elementalbattleground.battle.BattleSystem.PlayerAction.ATTACK);
                    }

                    if (!battle.isBattleOver()) {
                        battle.executeEnemyTurn();
                    }
                }

                assertTrue(player.isAlive(), type + " died on battle " + waveIdx + " (" + enemy.getName() + ")");
                assertFalse(enemy.isAlive(), type + " failed to defeat enemy on battle " + waveIdx);

                GameState state = gm.onBattleWon();
                if (waveIdx < 9) {
                    assertEquals(GameState.REWARD, state);
                    gm.selectRewardAndAdvance(pickSmartReward(player, gm.getPendingRewards()));
                } else {
                    assertEquals(GameState.VICTORY, state);
                }
            }
        }
    }

    private Skill pickSmartReward(com.elementalbattleground.model.PlayerMonster player, List<Skill> rewards) {
        List<String> prefs = player.getElement() == Element.WATER
                ? List.of("active_fire_burst", "passive_vitality", "passive_regeneration",
                        "passive_second_wind", "active_power_strike", "passive_iron_skin")
                : List.of("passive_vitality", "passive_second_wind", "passive_regeneration",
                        "sig_aqua_wave", "passive_iron_skin", "active_elemental_explosion", "passive_power_up");
        for (String preferredId : prefs) {
            for (Skill s : rewards) {
                if (s.getId().equals(preferredId)) {
                    return s;
                }
            }
        }
        return rewards.get(0);
    }

    private com.elementalbattleground.model.ActiveSkill pickBestAffordableSkill(
            com.elementalbattleground.model.PlayerMonster player,
            com.elementalbattleground.model.Enemy enemy) {
        com.elementalbattleground.model.ActiveSkill best = null;
        double bestScore = -1.0;
        for (com.elementalbattleground.model.ActiveSkill skill : player.getAllUsableActiveSkills()) {
            if (!player.hasEnoughMp(skill.getMpCost())) {
                continue;
            }
            if (skill.getEffectType() == com.elementalbattleground.model.ActiveSkill.EffectType.SHIELD_AND_HEAL
                    && player.hasDefenseBuff()
                    && !player.hasBurn()
                    && player.getCurrentHp() > player.getMaxHp() * 0.70) {
                continue;
            }
            double elemMult = skill.resolveElement(player).getMultiplierAgainst(enemy.getElement());
            double score = (skill.getPowerMultiplier() * elemMult) + (skill.getHealAmount() * 0.02);
            if (score > bestScore) {
                bestScore = score;
                best = skill;
            }
        }
        return best;
    }
}
