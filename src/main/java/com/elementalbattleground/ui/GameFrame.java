package com.elementalbattleground.ui;

import com.elementalbattleground.factory.MonsterFactory;
import com.elementalbattleground.game.GameManager;
import com.elementalbattleground.model.GameState;
import com.elementalbattleground.model.Skill;
import com.elementalbattleground.util.SoundGenerator;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application {@link JFrame} hosting all game screens via {@link CardLayout}
 * and coordinating transitions with {@link GameManager}.
 */
public class GameFrame extends JFrame {

    private static final String CARD_MENU = "MENU";
    private static final String CARD_SELECT = "SELECT";
    private static final String CARD_BATTLE = "BATTLE";
    private static final String CARD_REWARD = "REWARD";
    private static final String CARD_RESULT = "RESULT";

    private final GameManager gameManager;
    private final CardLayout cardLayout;
    private final JPanel rootPanel;

    private final MainMenuPanel mainMenuPanel;
    private final CharacterSelectionPanel selectionPanel;
    private final BattlePanel battlePanel;
    private final RewardPanel rewardPanel;
    private final ResultPanel resultPanel;

    /**
     * Constructs and initializes the 960x540 centered Elemental Battleground window.
     */
    public GameFrame() {
        super("ELEMENTAL BATTLEGROUND - 2D Turn-Based RPG");
        this.gameManager = new GameManager();
        this.cardLayout = new CardLayout();
        this.rootPanel = new JPanel(cardLayout);

        this.mainMenuPanel = new MainMenuPanel(this);
        this.selectionPanel = new CharacterSelectionPanel(this);
        this.battlePanel = new BattlePanel(this);
        this.rewardPanel = new RewardPanel(this);
        this.resultPanel = new ResultPanel(this);

        rootPanel.add(mainMenuPanel, CARD_MENU);
        rootPanel.add(selectionPanel, CARD_SELECT);
        rootPanel.add(battlePanel, CARD_BATTLE);
        rootPanel.add(rewardPanel, CARD_REWARD);
        rootPanel.add(resultPanel, CARD_RESULT);

        setContentPane(rootPanel);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SoundGenerator.stopBgm();
            }
        });

        SoundGenerator.startBgm();
        showMainMenu();
    }

    /**
     * Returns the central {@link GameManager} instance.
     *
     * @return game manager
     */
    public GameManager getGameManager() {
        return gameManager;
    }

    /**
     * Navigates to the Main Menu screen and resets run state.
     */
    public void showMainMenu() {
        gameManager.goToMainMenu();
        mainMenuPanel.syncSoundLabel();
        cardLayout.show(rootPanel, CARD_MENU);
    }

    /**
     * Navigates to the Character Selection screen.
     */
    public void showCharacterSelection() {
        gameManager.startNewGameSelection();
        cardLayout.show(rootPanel, CARD_SELECT);
    }

    /**
     * Starts a fresh campaign with the selected starter monster and opens the battle screen.
     *
     * @param type selected starter monster archetype
     */
    public void startCampaignWithMonster(MonsterFactory.MonsterType type) {
        gameManager.selectMonsterAndStart(type);
        battlePanel.startBattle();
        cardLayout.show(rootPanel, CARD_BATTLE);
    }

    /**
     * Handles winning the current battle, transitioning to Skill Rewards (Waves 1-8)
     * or Victory (Wave 9 Final Boss).
     */
    public void handleBattleVictory() {
        GameState nextState = gameManager.onBattleWon();
        if (nextState == GameState.VICTORY) {
            resultPanel.setResult(true);
            cardLayout.show(rootPanel, CARD_RESULT);
        } else {
            rewardPanel.loadRewards(gameManager.getPendingRewards());
            cardLayout.show(rootPanel, CARD_REWARD);
        }
    }

    /**
     * Applies the chosen reward skill and launches the next battle wave.
     *
     * @param chosenSkill chosen reward skill or {@code null}
     */
    public void chooseRewardAndAdvance(Skill chosenSkill) {
        gameManager.selectRewardAndAdvance(chosenSkill);
        battlePanel.startBattle();
        cardLayout.show(rootPanel, CARD_BATTLE);
    }

    /**
     * Handles player defeat and transitions to the Game Over screen.
     */
    public void handleBattleDefeat() {
        gameManager.onBattleLost();
        resultPanel.setResult(false);
        cardLayout.show(rootPanel, CARD_RESULT);
    }
}
