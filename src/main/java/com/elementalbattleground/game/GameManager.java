package com.elementalbattleground.game;

import com.elementalbattleground.battle.BattleSystem;
import com.elementalbattleground.battle.DamageCalculator;
import com.elementalbattleground.battle.EnemyAI;
import com.elementalbattleground.battle.TurnManager;
import com.elementalbattleground.factory.EnemyFactory;
import com.elementalbattleground.factory.MonsterFactory;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.GameState;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.model.Skill;
import com.elementalbattleground.util.Constants;

import java.util.Collections;
import java.util.List;

/**
 * Top-level game coordinator managing screen states, campaign progression (3 stages x 3 waves),
 * battle lifecycle, MP recovery, skill rewards, and win/loss transitions.
 */
public class GameManager {

    private final StageManager stageManager;
    private final WaveManager waveManager;
    private final RewardManager rewardManager;
    private final DamageCalculator damageCalculator;

    private GameState currentState;
    private PlayerMonster player;
    private Enemy currentEnemy;
    private BattleSystem currentBattle;
    private List<Skill> pendingRewards;

    /**
     * Constructs a {@code GameManager} starting in {@link GameState#MAIN_MENU}.
     */
    public GameManager() {
        this(new StageManager(), new WaveManager(), new RewardManager(), new DamageCalculator());
    }

    /**
     * Constructs a {@code GameManager} with injectable managers for unit testing.
     *
     * @param stageManager     stage progression manager
     * @param waveManager      wave progression manager
     * @param rewardManager    skill reward generator
     * @param damageCalculator shared damage calculator
     */
    public GameManager(
            StageManager stageManager,
            WaveManager waveManager,
            RewardManager rewardManager,
            DamageCalculator damageCalculator) {
        this.stageManager = stageManager != null ? stageManager : new StageManager();
        this.waveManager = waveManager != null ? waveManager : new WaveManager();
        this.rewardManager = rewardManager != null ? rewardManager : new RewardManager();
        this.damageCalculator = damageCalculator != null ? damageCalculator : new DamageCalculator();
        this.currentState = GameState.MAIN_MENU;
        this.pendingRewards = Collections.emptyList();
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public StageManager getStageManager() {
        return stageManager;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public RewardManager getRewardManager() {
        return rewardManager;
    }

    public PlayerMonster getPlayer() {
        return player;
    }

    public Enemy getCurrentEnemy() {
        return currentEnemy;
    }

    public BattleSystem getCurrentBattle() {
        return currentBattle;
    }

    public List<Skill> getPendingRewards() {
        return pendingRewards;
    }

    /**
     * Returns to the Main Menu and resets run progress.
     */
    public void goToMainMenu() {
        resetRunState();
        this.currentState = GameState.MAIN_MENU;
    }

    /**
     * Enters the Character Selection screen to start a fresh campaign.
     */
    public void startNewGameSelection() {
        resetRunState();
        this.currentState = GameState.CHARACTER_SELECT;
    }

    /**
     * Selects a starter monster by archetype and begins Stage 1 Wave 1 battle.
     *
     * @param monsterType starter monster archetype
     */
    public void selectMonsterAndStart(MonsterFactory.MonsterType monsterType) {
        selectMonsterAndStart(MonsterFactory.createMonster(monsterType));
    }

    /**
     * Sets the chosen {@link PlayerMonster} and starts Stage 1 Wave 1 battle.
     *
     * @param chosenMonster chosen playable monster
     */
    public void selectMonsterAndStart(PlayerMonster chosenMonster) {
        if (chosenMonster == null) {
            throw new IllegalArgumentException("Chosen monster cannot be null.");
        }
        resetRunState();
        this.player = chosenMonster;
        startBattleForCurrentWave();
        this.currentState = GameState.BATTLE;
    }

    /**
     * Handles winning the current battle: restores 20 MP, records progress, and transitions
     * either to {@link GameState#VICTORY} (after Stage 3 Boss) or {@link GameState#REWARD} (Waves 1-8).
     *
     * @return resulting {@link GameState}
     */
    public GameState onBattleWon() {
        if (player == null) {
            throw new IllegalStateException("Cannot resolve victory without an active player.");
        }
        waveManager.markWaveCleared();
        player.restoreMp(Constants.WAVE_WIN_MP_RESTORE);

        boolean clearedFinalBoss = stageManager.isFinalStage() && waveManager.isBossWave();
        if (clearedFinalBoss) {
            this.pendingRewards = Collections.emptyList();
            this.currentState = GameState.VICTORY;
        } else {
            double ratio = waveManager.isBossWave()
                    ? Constants.STAGE_CLEAR_HP_RESTORE_RATIO
                    : Constants.WAVE_WIN_HP_RESTORE_RATIO;
            int bonusHp = (int) Math.round(player.getMaxHp() * ratio);
            player.heal(bonusHp);
            this.pendingRewards = rewardManager.generateRewardChoices(player);
            this.currentState = GameState.REWARD;
        }
        return currentState;
    }

    /**
     * Applies the chosen skill reward (if any) and advances to the next wave/stage battle.
     *
     * @param chosenSkill selected reward card, or {@code null} if skipped/none available
     * @return resulting {@link GameState} ({@link GameState#BATTLE})
     */
    public GameState selectRewardAndAdvance(Skill chosenSkill) {
        if (currentState != GameState.REWARD) {
            throw new IllegalStateException("Can only select reward while in REWARD state.");
        }
        if (chosenSkill != null) {
            rewardManager.applyReward(player, chosenSkill);
        }
        this.pendingRewards = Collections.emptyList();

        boolean stageCompleted = waveManager.advanceWave();
        if (stageCompleted) {
            stageManager.advanceStage();
        }

        startBattleForCurrentWave();
        this.currentState = GameState.BATTLE;
        return currentState;
    }

    /**
     * Transitions the game to {@link GameState#GAME_OVER} when the player falls in battle.
     *
     * @return {@link GameState#GAME_OVER}
     */
    public GameState onBattleLost() {
        this.pendingRewards = Collections.emptyList();
        this.currentState = GameState.GAME_OVER;
        return currentState;
    }

    /**
     * Returns a formatted campaign progress string (e.g., {@code "Stage 1/3 - Wave 2/3 (Battle 2/9)"}).
     *
     * @return progress banner label
     */
    public String getProgressLabel() {
        int stage = stageManager.getCurrentStage();
        int wave = waveManager.getCurrentWave();
        int battle = waveManager.getOverallBattleNumber(stage);
        return String.format("%s | Wave %d/%d (Battle %d/%d)",
                stageManager.getCurrentStageName(),
                wave, Constants.WAVES_PER_STAGE,
                battle, Constants.TOTAL_BATTLES);
    }

    private void startBattleForCurrentWave() {
        this.currentEnemy = EnemyFactory.createEnemy(
                stageManager.getCurrentStage(),
                waveManager.getCurrentWave()
        );
        this.currentBattle = new BattleSystem(
                player,
                currentEnemy,
                damageCalculator,
                new EnemyAI(),
                new TurnManager()
        );
    }

    private void resetRunState() {
        stageManager.reset();
        waveManager.reset();
        this.player = null;
        this.currentEnemy = null;
        this.currentBattle = null;
        this.pendingRewards = Collections.emptyList();
    }
}
