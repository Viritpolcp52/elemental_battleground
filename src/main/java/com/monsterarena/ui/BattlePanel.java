package com.monsterarena.ui;

import com.monsterarena.battle.BattleActionResult;
import com.monsterarena.battle.BattleSystem;
import com.monsterarena.game.GameManager;
import com.monsterarena.model.ActiveSkill;
import com.monsterarena.model.Boss;
import com.monsterarena.model.Element;
import com.monsterarena.model.Enemy;
import com.monsterarena.model.PassiveSkill;
import com.monsterarena.model.PlayerMonster;
import com.monsterarena.model.StatusEffect;
import com.monsterarena.util.Constants;
import com.monsterarena.util.SoundGenerator;
import com.monsterarena.util.SpriteGenerator;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Interactive 2D turn-based battle screen featuring custom stage backdrops,
 * animated pixel-art sprites, smooth HP/MP bar transitions, hit flashes,
 * floating damage popups, and non-blocking {@link Timer} turn sequencing.
 */
public class BattlePanel extends JPanel {

    private static final int PLAYER_CENTER_X = 205;
    private static final int ENEMY_CENTER_X = 760;

    private static final class FloatingPopup {
        String text;
        Color color;
        double anchorCenterX;
        double y;
        int life;
        int maxLife;
        boolean shimmer;

        FloatingPopup(String text, Color color, double anchorCenterX, double y, int maxLife) {
            this(text, color, anchorCenterX, y, maxLife, false);
        }

        FloatingPopup(String text, Color color, double anchorCenterX, double y, int maxLife, boolean shimmer) {
            this.text = text;
            this.color = color;
            this.anchorCenterX = anchorCenterX;
            this.y = y;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.shimmer = shimmer;
        }
    }

    private static final class AttackEffect {
        Element element;
        int centerX;
        int centerY;
        int life;
        int maxLife;

        AttackEffect(Element element, int centerX, int centerY, int maxLife) {
            this.element = element != null ? element : Element.NEUTRAL;
            this.centerX = centerX;
            this.centerY = centerY;
            this.life = maxLife;
            this.maxLife = maxLife;
        }
    }

    private static final class HealEffect {
        int centerX;
        int centerY;
        int life;
        int maxLife;

        HealEffect(int centerX, int centerY, int maxLife) {
            this.centerX = centerX;
            this.centerY = centerY;
            this.life = maxLife;
            this.maxLife = maxLife;
        }
    }

    private final GameFrame frame;
    private BattleSystem battleSystem;

    private BufferedImage playerSprite;
    private BufferedImage playerFlashSprite;
    private BufferedImage enemySprite;
    private BufferedImage enemyFlashSprite;

    private double displayedPlayerHp;
    private double displayedPlayerMp;
    private double displayedEnemyHp;

    private int animTick;
    private int playerFlashFrames;
    private int enemyFlashFrames;
    private int playerLungeFrames;
    private int enemyLungeFrames;
    private float playerDefeatProgress;
    private float enemyDefeatProgress;
    private boolean actionLocked;

    private final List<FloatingPopup> popups = new ArrayList<>();
    private final List<AttackEffect> attackEffects = new ArrayList<>();
    private final List<HealEffect> healEffects = new ArrayList<>();
    private final JTextArea battleLogArea;
    private final JScrollPane logScrollPane;

    private final JPanel commandDeckPanel;
    private final CardLayout deckLayout;
    private final JPanel skillsListPanel;

    private final UITheme.PixelButton attackBtn;
    private final UITheme.PixelButton defendBtn;
    private final UITheme.PixelButton healBtn;
    private final UITheme.PixelButton buffBtn;
    private final UITheme.PixelButton skillsMenuBtn;
    private final UITheme.PixelButton muteBtn;

    private final Rectangle playerHoverBounds = new Rectangle(149, 155, 112, 118);
    private final Rectangle enemyHoverBounds = new Rectangle(692, 110, 136, 142);
    private boolean hoveringPlayer;
    private boolean hoveringEnemy;

    private Timer pendingSequenceTimer;

    /**
     * Creates the Battle panel and initializes HUD components and animation timer.
     *
     * @param frame parent {@link GameFrame}
     */
    public BattlePanel(GameFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setLayout(null);

        // Top-right sound toggle
        muteBtn = new UITheme.PixelButton("SFX: ON", UITheme.BTN_NEUTRAL);
        muteBtn.setFont(UITheme.FONT_SMALL);
        muteBtn.setBounds(Constants.WINDOW_WIDTH - 122, 8, 108, 28);
        muteBtn.addActionListener(e -> {
            boolean muted = SoundGenerator.toggleMute();
            syncMuteButton();
            if (!muted) {
                SoundGenerator.playClick();
            }
        });
        add(muteBtn);

        // Bottom-left scrolling battle log
        battleLogArea = new JTextArea();
        battleLogArea.setEditable(false);
        battleLogArea.setLineWrap(true);
        battleLogArea.setWrapStyleWord(true);
        battleLogArea.setFont(UITheme.FONT_LOG);
        battleLogArea.setBackground(new Color(10, 12, 22));
        battleLogArea.setForeground(UITheme.TEXT_PRIMARY);
        battleLogArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        logScrollPane = new JScrollPane(battleLogArea);
        logScrollPane.setBounds(22, 360, 528, 162);
        logScrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_STEEL, 3));
        logScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(logScrollPane);

        // Bottom-right command deck (CardLayout: ACTIONS <-> SKILLS)
        deckLayout = new CardLayout();
        commandDeckPanel = new JPanel(deckLayout);
        commandDeckPanel.setOpaque(false);
        commandDeckPanel.setBounds(572, 360, 366, 162);
        add(commandDeckPanel);

        JPanel mainActionsPanel = new JPanel(null);
        mainActionsPanel.setOpaque(false);

        attackBtn = new UITheme.PixelButton("ATTACK", UITheme.BTN_ATTACK);
        attackBtn.setBounds(0, 0, 178, 48);
        attackBtn.addActionListener(e -> handlePlayerAction(BattleSystem.PlayerAction.ATTACK, null));
        mainActionsPanel.add(attackBtn);

        defendBtn = new UITheme.PixelButton("DEFEND", UITheme.BTN_DEFEND);
        defendBtn.setBounds(188, 0, 178, 48);
        defendBtn.addActionListener(e -> handlePlayerAction(BattleSystem.PlayerAction.DEFEND, null));
        mainActionsPanel.add(defendBtn);

        healBtn = new UITheme.PixelButton("HEAL (2/2)", UITheme.BTN_HEAL);
        healBtn.setBounds(0, 56, 178, 48);
        healBtn.addActionListener(e -> handlePlayerAction(BattleSystem.PlayerAction.HEAL, null));
        mainActionsPanel.add(healBtn);

        buffBtn = new UITheme.PixelButton("BUFF (+30%)", UITheme.BTN_BUFF);
        buffBtn.setBounds(188, 56, 178, 48);
        buffBtn.addActionListener(e -> handlePlayerAction(BattleSystem.PlayerAction.BUFF, null));
        mainActionsPanel.add(buffBtn);

        skillsMenuBtn = new UITheme.PixelButton("SKILLS", UITheme.BTN_SKILL);
        skillsMenuBtn.setBounds(0, 112, 366, 48);
        skillsMenuBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            rebuildSkillsList();
            deckLayout.show(commandDeckPanel, "SKILLS");
        });
        mainActionsPanel.add(skillsMenuBtn);

        commandDeckPanel.add(mainActionsPanel, "ACTIONS");

        // Skills sub-panel
        JPanel skillsContainer = new JPanel(null);
        skillsContainer.setOpaque(false);

        skillsListPanel = new JPanel();
        skillsListPanel.setLayout(new BoxLayout(skillsListPanel, BoxLayout.Y_AXIS));
        skillsListPanel.setBackground(new Color(18, 22, 36));

        JScrollPane skillScroll = new JScrollPane(skillsListPanel);
        skillScroll.setBounds(0, 0, 366, 116);
        skillScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_STEEL, 2));
        skillScroll.getVerticalScrollBar().setUnitIncrement(12);
        skillsContainer.add(skillScroll);

        UITheme.PixelButton backToActionsBtn = new UITheme.PixelButton("< BACK TO ACTIONS", UITheme.BTN_NEUTRAL);
        backToActionsBtn.setBounds(0, 122, 366, 38);
        backToActionsBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            deckLayout.show(commandDeckPanel, "ACTIONS");
        });
        skillsContainer.add(backToActionsBtn);

        commandDeckPanel.add(skillsContainer, "SKILLS");

        // ~60 FPS procedural animation timer (idle breathing, squash/stretch, lunge, shake, defeat fade, popups)
        Timer animTimer = new Timer(16, e -> {
            if (!isShowing() || battleSystem == null) {
                return;
            }
            animTick++;
            updateAnimations();
            repaint();
        });
        animTimer.start();

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHoverState(e.getPoint());
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveringPlayer || hoveringEnemy) {
                    hoveringPlayer = false;
                    hoveringEnemy = false;
                    setCursor(Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });
    }

    private void updateHoverState(Point pt) {
        if (battleSystem == null) {
            return;
        }
        boolean overPlayer = playerHoverBounds.contains(pt);
        boolean overEnemy = enemyHoverBounds.contains(pt);
        if (overPlayer != hoveringPlayer || overEnemy != hoveringEnemy) {
            hoveringPlayer = overPlayer;
            hoveringEnemy = overEnemy;
            setCursor((overPlayer || overEnemy)
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            repaint();
        }
    }

    /**
     * Initializes UI state for the active {@link BattleSystem} in {@link GameManager}.
     */
    public void startBattle() {
        stopPendingTurnTimer();
        GameManager gm = frame.getGameManager();
        this.battleSystem = gm.getCurrentBattle();
        if (battleSystem == null) {
            return;
        }

        PlayerMonster player = battleSystem.getPlayer();
        Enemy enemy = battleSystem.getEnemy();

        this.playerSprite = SpriteGenerator.getMonsterSprite(player.getName(), 112);
        this.playerFlashSprite = SpriteGenerator.createHitFlashSprite(playerSprite);

        int enemySize = enemy.isBoss() ? 136 : 112;
        this.enemySprite = SpriteGenerator.getMonsterSprite(enemy.getName(), enemySize);
        this.enemyFlashSprite = SpriteGenerator.createHitFlashSprite(enemySprite);

        this.displayedPlayerHp = player.getCurrentHp();
        this.displayedPlayerMp = player.getCurrentMp();
        this.displayedEnemyHp = enemy.getCurrentHp();

        this.playerFlashFrames = 0;
        this.enemyFlashFrames = 0;
        this.playerLungeFrames = 0;
        this.enemyLungeFrames = 0;
        this.playerDefeatProgress = 0f;
        this.enemyDefeatProgress = 0f;
        this.popups.clear();
        this.attackEffects.clear();
        this.healEffects.clear();

        battleLogArea.setText("");
        appendLog(String.format("=== %s ===", gm.getProgressLabel()));
        if (enemy.isBoss()) {
            appendLog("WARNING! BOSS ENCOUNTER: " + enemy.getName().toUpperCase() + "!");
        } else {
            appendLog("A wild " + enemy.getName() + " (" + enemy.getElement().getDisplayName() + ") appears!");
        }
        appendLog("Your turn! Choose an action.");

        deckLayout.show(commandDeckPanel, "ACTIONS");
        syncMuteButton();
        setButtonsLocked(false);
        repaint();
    }

    /**
     * Syncs sound toggle button label.
     */
    public void syncMuteButton() {
        boolean muted = SoundGenerator.isMuted();
        muteBtn.setText(muted ? "SFX: OFF" : "SFX: ON");
        muteBtn.setBaseColor(muted ? UITheme.BTN_NEUTRAL : UITheme.BTN_HEAL);
    }

    private void handlePlayerAction(BattleSystem.PlayerAction action, ActiveSkill skill) {
        if (actionLocked || battleSystem == null || battleSystem.isBattleOver()) {
            return;
        }

        setButtonsLocked(true);
        deckLayout.show(commandDeckPanel, "ACTIONS");

        BattleActionResult result = battleSystem.executePlayerAction(action, skill);
        if (!result.isExecuted()) {
            for (String msg : result.getLogMessages()) {
                appendLog(msg);
            }
            setButtonsLocked(false);
            return;
        }

        // Audio & visual feedback for player's action
        playActionSound(action, skill, result);
        int enemyLaneY = 186;
        int playerLaneY = 186;
        if (result.getDamageDealt() > 0) {
            playerLungeFrames = 18;
            enemyFlashFrames = 14;
            Element atkElem = (action == BattleSystem.PlayerAction.SKILL && skill != null)
                    ? skill.resolveElement(battleSystem.getPlayer())
                    : battleSystem.getPlayer().getElement();
            attackEffects.add(new AttackEffect(atkElem, ENEMY_CENTER_X, 188, 18));
            enemyLaneY = spawnDamagePopup(result, atkElem, ENEMY_CENTER_X, enemyLaneY);
        }
        if (result.getInflictedStatus() != null) {
            spawnStatusPopup(result.getInflictedStatus(), ENEMY_CENTER_X, enemyLaneY);
        }
        if (result.getHpHealed() > 0) {
            healEffects.add(new HealEffect(PLAYER_CENTER_X, 210, 26));
            popups.add(new FloatingPopup("+" + result.getHpHealed() + " HP", UITheme.HP_GREEN, PLAYER_CENTER_X, playerLaneY, 46));
            playerLaneY += 24;
        }
        if (action == BattleSystem.PlayerAction.DEFEND) {
            popups.add(new FloatingPopup("SHIELD UP!", UITheme.MP_CYAN, PLAYER_CENTER_X, playerLaneY, 40));
        } else if (action == BattleSystem.PlayerAction.BUFF) {
            popups.add(new FloatingPopup("ATK +30%!", UITheme.BORDER_GOLD, PLAYER_CENTER_X, playerLaneY, 40));
        }

        for (String line : result.getLogMessages()) {
            appendLog(line);
        }

        // Strict Turn Order delay using Swing Timer (never Thread.sleep!)
        scheduleSequenceTimer(680, () -> {
            if (battleSystem == null) {
                return;
            }
            if (battleSystem.isBattleOver()) {
                SoundGenerator.playVictory();
                appendLog(battleSystem.getEnemy().getName() + " was defeated!");
                scheduleSequenceTimer(550, frame::handleBattleVictory);
            } else {
                executeEnemyPhase();
            }
        });
    }

    private void executeEnemyPhase() {
        BattleActionResult enemyResult = battleSystem.executeEnemyTurn();
        if (!enemyResult.isExecuted()) {
            setButtonsLocked(false);
            return;
        }

        int playerLaneY = 186;
        int enemyLaneY = 186;
        if (enemyResult.getDamageDealt() > 0) {
            if (enemyResult.isCritical()) {
                SoundGenerator.playCrit();
            } else {
                SoundGenerator.playAttack();
            }
            enemyLungeFrames = 18;
            playerFlashFrames = 14;
            Element enemyAtkElem = battleSystem.getEnemy().getElement();
            attackEffects.add(new AttackEffect(enemyAtkElem, PLAYER_CENTER_X, 210, 18));
            playerLaneY = spawnDamagePopup(enemyResult, enemyAtkElem, PLAYER_CENTER_X, playerLaneY);
        } else if ("Defend".equals(enemyResult.getActionName())) {
            SoundGenerator.playDefend();
            popups.add(new FloatingPopup("GUARD!", UITheme.MP_CYAN, ENEMY_CENTER_X, enemyLaneY, 40));
            enemyLaneY += 24;
        } else {
            SoundGenerator.playBuff();
            popups.add(new FloatingPopup("POWER UP!", UITheme.BORDER_GOLD, ENEMY_CENTER_X, enemyLaneY, 40));
            enemyLaneY += 24;
        }

        if (enemyResult.isSecondWindTriggered()) {
            SoundGenerator.playHeal();
            popups.add(new FloatingPopup("SECOND WIND!", UITheme.BORDER_GOLD, PLAYER_CENTER_X, playerLaneY, 50));
            playerLaneY += 24;
        }
        if (enemyResult.getInflictedStatus() != null) {
            spawnStatusPopup(enemyResult.getInflictedStatus(), PLAYER_CENTER_X, playerLaneY);
            playerLaneY += 24;
        }
        if (enemyResult.getStatusDamageToEnemy() > 0) {
            enemyFlashFrames = Math.max(enemyFlashFrames, 5);
            popups.add(new FloatingPopup("DOT -" + enemyResult.getStatusDamageToEnemy(),
                    new Color(255, 136, 44), ENEMY_CENTER_X, enemyLaneY, 72));
        }
        if (enemyResult.getStatusDamageToPlayer() > 0) {
            playerFlashFrames = Math.max(playerFlashFrames, 5);
            popups.add(new FloatingPopup("DOT -" + enemyResult.getStatusDamageToPlayer(),
                    new Color(255, 136, 44), PLAYER_CENTER_X, playerLaneY, 72));
            playerLaneY += 24;
        }
        if (enemyResult.getHpHealed() > 0) {
            healEffects.add(new HealEffect(PLAYER_CENTER_X, 210, 26));
            popups.add(new FloatingPopup("+" + enemyResult.getHpHealed() + " HP (REGEN)",
                    UITheme.HP_GREEN, PLAYER_CENTER_X, playerLaneY, 72));
        }

        for (String line : enemyResult.getLogMessages()) {
            appendLog(line);
        }

        scheduleSequenceTimer(680, () -> {
            if (battleSystem == null) {
                return;
            }
            if (!battleSystem.getPlayer().isAlive()) {
                SoundGenerator.playDefeat();
                appendLog(battleSystem.getPlayer().getName() + " collapsed...");
                scheduleSequenceTimer(550, frame::handleBattleDefeat);
            } else if (!battleSystem.getEnemy().isAlive() || battleSystem.isBattleOver()) {
                SoundGenerator.playVictory();
                appendLog(battleSystem.getEnemy().getName() + " succumbed to affliction!");
                scheduleSequenceTimer(550, frame::handleBattleVictory);
            } else {
                appendLog("-- Turn " + battleSystem.getTurnManager().getTurnNumber() + " --");
                setButtonsLocked(false);
            }
        });
    }

    private void playActionSound(BattleSystem.PlayerAction action, ActiveSkill skill, BattleActionResult result) {
        switch (action) {
            case ATTACK -> {
                if (result.isCritical()) {
                    SoundGenerator.playCrit();
                } else {
                    SoundGenerator.playAttack();
                }
            }
            case DEFEND -> SoundGenerator.playDefend();
            case HEAL -> SoundGenerator.playHeal();
            case BUFF -> SoundGenerator.playBuff();
            case SKILL -> SoundGenerator.playSkill(skill != null
                    ? skill.resolveElement(battleSystem.getPlayer())
                    : battleSystem.getPlayer().getElement());
        }
    }

    private int spawnDamagePopup(BattleActionResult result, Element attackElement, double centerX, double startY) {
        double nextY = startY;
        boolean isCrit = result.isCritical();
        boolean isSuper = result.getEffectivenessMessage() != null
                && result.getEffectivenessMessage().contains("SUPER");

        String label = "-" + result.getDamageDealt();
        if (isCrit) {
            label = "CRIT! " + label;
        }

        Color dmgColor;
        boolean shimmer = false;
        if (isCrit && isSuper) {
            // Special Radiant Magenta-Gold shimmer for Critical + Super Effective!
            dmgColor = new Color(255, 72, 232);
            shimmer = true;
        } else if (isCrit) {
            dmgColor = new Color(255, 224, 48); // Yellow for Critical Hit
        } else if (isSuper) {
            dmgColor = getSuperEffectiveColor(attackElement); // Element color for Super Effective
        } else {
            dmgColor = Color.WHITE; // White for 1.0x Neutral or Not Very Effective
        }

        popups.add(new FloatingPopup(label, dmgColor, centerX, nextY, 74, shimmer));
        nextY += 24;

        if (result.getEffectivenessMessage() != null && !result.getEffectivenessMessage().isEmpty()) {
            Color effColor = isSuper
                    ? (isCrit ? new Color(255, 72, 232) : getSuperEffectiveColor(attackElement))
                    : Color.WHITE;
            popups.add(new FloatingPopup(result.getEffectivenessMessage(), effColor, centerX, nextY, 74, shimmer));
            nextY += 24;
        }
        return (int) nextY;
    }

    private Color getSuperEffectiveColor(Element element) {
        if (element == null) {
            return Color.WHITE;
        }
        return switch (element) {
            case FIRE -> new Color(255, 62, 52);
            case WATER -> new Color(64, 196, 255);
            case GRASS -> new Color(82, 235, 108);
            case NEUTRAL -> new Color(200, 168, 255);
        };
    }

    private void spawnStatusPopup(StatusEffect status, double centerX, double y) {
        switch (status) {
            case BURN -> popups.add(new FloatingPopup("BURNED! 7% HP", new Color(255, 118, 36), centerX, y, 76));
            case POISON -> popups.add(new FloatingPopup("POISONED! -20% DEF", new Color(192, 98, 255), centerX, y, 76));
            case CHILL -> popups.add(new FloatingPopup("CHILLED! -20% ATK", new Color(88, 224, 255), centerX, y, 76));
        }
    }

    private void scheduleSequenceTimer(int delayMs, Runnable task) {
        stopPendingTurnTimer();
        pendingSequenceTimer = new Timer(delayMs, e -> task.run());
        pendingSequenceTimer.setRepeats(false);
        pendingSequenceTimer.start();
    }

    private void stopPendingTurnTimer() {
        if (pendingSequenceTimer != null && pendingSequenceTimer.isRunning()) {
            pendingSequenceTimer.stop();
        }
    }

    private void setButtonsLocked(boolean locked) {
        this.actionLocked = locked;
        if (locked || battleSystem == null) {
            attackBtn.setEnabled(false);
            defendBtn.setEnabled(false);
            healBtn.setEnabled(false);
            buffBtn.setEnabled(false);
            skillsMenuBtn.setEnabled(false);
            return;
        }

        PlayerMonster player = battleSystem.getPlayer();
        attackBtn.setEnabled(true);
        defendBtn.setEnabled(true);

        int healsLeft = player.getHealUsesRemaining();
        healBtn.setText(String.format("HEAL +%d (%d/%d)", Constants.HEAL_ACTION_AMOUNT, healsLeft, Constants.MAX_HEAL_USES_PER_BATTLE));
        healBtn.setEnabled(player.canUseHeal() && player.getCurrentHp() < player.getMaxHp());

        if (player.hasAttackBuff()) {
            buffBtn.setText(String.format("BUFFED (%dt)", player.getAttackBuffTurns()));
            buffBtn.setEnabled(false);
        } else {
            buffBtn.setText("BUFF (+30%)");
            buffBtn.setEnabled(true);
        }

        skillsMenuBtn.setText("SKILLS (" + player.getAllUsableActiveSkills().size() + ")");
        skillsMenuBtn.setEnabled(true);
    }

    private void rebuildSkillsList() {
        skillsListPanel.removeAll();
        if (battleSystem == null) {
            return;
        }
        PlayerMonster player = battleSystem.getPlayer();
        List<ActiveSkill> skills = player.getAllUsableActiveSkills();

        JPanel grid = new JPanel(new GridLayout(skills.size(), 1, 0, 6));
        grid.setBackground(new Color(18, 22, 36));
        grid.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        for (ActiveSkill skill : skills) {
            Color elemColor = SpriteGenerator.getElementColor(skill.resolveElement(player));
            Color btnColor = new Color(
                    Math.max(40, elemColor.getRed() / 2 + 25),
                    Math.max(40, elemColor.getGreen() / 2 + 25),
                    Math.max(40, elemColor.getBlue() / 2 + 25)
            );
            String label = String.format("%s (%d MP) - %s",
                    skill.getName(),
                    skill.getMpCost(),
                    skill.resolveElement(player).getDisplayName());
            UITheme.PixelButton btn = new UITheme.PixelButton(label, btnColor);
            btn.setPreferredSize(new Dimension(334, 34));
            btn.setToolTipText(skill.getDescription());
            btn.setEnabled(!actionLocked && player.hasEnoughMp(skill.getMpCost()));
            btn.addActionListener(e -> handlePlayerAction(BattleSystem.PlayerAction.SKILL, skill));
            grid.add(btn);
        }

        skillsListPanel.add(grid);
        skillsListPanel.revalidate();
        skillsListPanel.repaint();
    }

    private void updateAnimations() {
        PlayerMonster player = battleSystem.getPlayer();
        Enemy enemy = battleSystem.getEnemy();

        displayedPlayerHp += (player.getCurrentHp() - displayedPlayerHp) * 0.22;
        if (Math.abs(player.getCurrentHp() - displayedPlayerHp) < 0.5) {
            displayedPlayerHp = player.getCurrentHp();
        }
        displayedPlayerMp += (player.getCurrentMp() - displayedPlayerMp) * 0.22;
        if (Math.abs(player.getCurrentMp() - displayedPlayerMp) < 0.5) {
            displayedPlayerMp = player.getCurrentMp();
        }
        displayedEnemyHp += (enemy.getCurrentHp() - displayedEnemyHp) * 0.22;
        if (Math.abs(enemy.getCurrentHp() - displayedEnemyHp) < 0.5) {
            displayedEnemyHp = enemy.getCurrentHp();
        }

        if (playerFlashFrames > 0) {
            playerFlashFrames--;
        }
        if (enemyFlashFrames > 0) {
            enemyFlashFrames--;
        }
        if (playerLungeFrames > 0) {
            playerLungeFrames--;
        }
        if (enemyLungeFrames > 0) {
            enemyLungeFrames--;
        }
        if (!player.isAlive() && playerDefeatProgress < 1.0f) {
            playerDefeatProgress = Math.min(1.0f, playerDefeatProgress + 0.04f);
        }
        if (!enemy.isAlive() && enemyDefeatProgress < 1.0f) {
            enemyDefeatProgress = Math.min(1.0f, enemyDefeatProgress + 0.04f);
        }

        Iterator<FloatingPopup> it = popups.iterator();
        while (it.hasNext()) {
            FloatingPopup p = it.next();
            p.y = Math.max(162, p.y - 0.36);
            p.life--;
            if (p.life <= 0) {
                it.remove();
            }
        }

        Iterator<AttackEffect> fxIt = attackEffects.iterator();
        while (fxIt.hasNext()) {
            AttackEffect fx = fxIt.next();
            fx.life--;
            if (fx.life <= 0) {
                fxIt.remove();
            }
        }

        Iterator<HealEffect> healIt = healEffects.iterator();
        while (healIt.hasNext()) {
            HealEffect hx = healIt.next();
            hx.life--;
            if (hx.life <= 0) {
                healIt.remove();
            }
        }
    }

    private void appendLog(String line) {
        if (battleLogArea.getDocument().getLength() > 0) {
            battleLogArea.append("\n");
        }
        battleLogArea.append("> " + line);
        battleLogArea.setCaretPosition(battleLogArea.getDocument().getLength());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.applyRetroHints(g2);

        int w = getWidth();
        int h = getHeight();
        GameManager gm = frame.getGameManager();

        // Arena backdrop
        int stage = gm.getStageManager().getCurrentStage();
        SpriteGenerator.drawStageBackdrop(g2, stage, w, 348);

        // Top Header Bar (solid flat 8-bit bar with thick white border)
        g2.setColor(UITheme.PANEL_MID);
        g2.fillRect(0, 0, w, 44);
        g2.setColor(UITheme.BORDER_STEEL);
        g2.fillRect(0, 42, w, 3);

        g2.setFont(UITheme.FONT_HEADING);
        g2.setColor(UITheme.BORDER_GOLD);
        g2.drawString(gm.getProgressLabel(), 18, 28);

        if (battleSystem != null) {
            PlayerMonster player = battleSystem.getPlayer();
            Enemy enemy = battleSystem.getEnemy();

            // Passive skill summary strip in header
            List<PassiveSkill> passives = player.getPassiveSkills();
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(passives.isEmpty() ? UITheme.TEXT_MUTED : UITheme.HP_GREEN);
            g2.drawString("PASSIVES: " + passives.size() + " | TURN: " + battleSystem.getTurnManager().getTurnNumber(),
                    580, 27);

            // Player Status Card (top-left)
            drawCombatantCard(g2, 24, 58, 344, 98, player.getName(), player.getRoleTitle(),
                    player.getElement(), displayedPlayerHp, player.getMaxHp(),
                    displayedPlayerMp, player.getMaxMp(), true,
                    player.isDefending(), player.hasAttackBuff(), player.hasDefenseBuff(),
                    player.getBurnTurns(), player.getPoisonTurns(), player.getChillTurns(), false);

            // Enemy Status Card (top-right)
            boolean enraged = enemy instanceof Boss boss && boss.isEnraged();
            drawCombatantCard(g2, w - 368, 58, 344, 90, enemy.getName(), enemy.getRoleTitle(),
                    enemy.getElement(), displayedEnemyHp, enemy.getMaxHp(),
                    0, 0, false,
                    enemy.isDefending(), enemy.hasAttackBuff(), enemy.hasDefenseBuff(),
                    enemy.getBurnTurns(), enemy.getPoisonTurns(), enemy.getChillTurns(), enraged);

            // Elemental wheel reference between Player & Enemy HP cards
            UITheme.drawPixelFrame(g2, w / 2 - 74, 54, 148, 100, new Color(18, 22, 40, 220), UITheme.BORDER_STEEL);
            UITheme.drawElementalWheelLogo(g2, w / 2, 108);

            // Procedural 60 FPS animations: Idle Sine + Squash & Stretch, Attack Lunge, Damage Shake, Defeat Fade+Sink
            int pFrame = (animTick / 22) % 2;
            int eFrame = ((animTick + 11) / 22) % 2;
            int enemySize = enemy.isBoss() ? 136 : 112;

            double pWave = Math.sin(animTick * 0.08);
            double eWave = Math.sin(animTick * 0.08 + 2.2);

            double pLungeOffset = playerLungeFrames > 0
                    ? Math.sin((1.0 - playerLungeFrames / 18.0) * Math.PI) * 52.0
                    : 0.0;
            double eLungeOffset = enemyLungeFrames > 0
                    ? -Math.sin((1.0 - enemyLungeFrames / 18.0) * Math.PI) * 52.0
                    : 0.0;

            double pShake = playerFlashFrames > 0 ? Math.sin(playerFlashFrames * 1.8) * 7.0 : 0.0;
            double eShake = enemyFlashFrames > 0 ? Math.sin(enemyFlashFrames * 1.8) * 7.0 : 0.0;

            BufferedImage pImg = (playerFlashFrames > 0 && playerFlashFrames % 4 >= 2)
                    ? playerFlashSprite
                    : SpriteGenerator.getMonsterSprite(player.getName(), 112, pFrame);
            BufferedImage eImg = (enemyFlashFrames > 0 && enemyFlashFrames % 4 >= 2)
                    ? enemyFlashSprite
                    : SpriteGenerator.getMonsterSprite(enemy.getName(), enemySize, eFrame);

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            if (pImg != null && playerDefeatProgress < 1.0f) {
                playerHoverBounds.setBounds(149, 155, pImg.getWidth(), pImg.getHeight());
                drawAnimatedCombatant(g2, pImg,
                        149 + (int) Math.round(pLungeOffset + pShake),
                        155,
                        266,
                        pWave,
                        playerDefeatProgress,
                        player.hasBurn(), player.hasPoison(), player.hasChill());
            }
            if (eImg != null && enemyDefeatProgress < 1.0f) {
                int baseEx = enemy.isBoss() ? w - 268 : w - 256;
                int baseEy = enemy.isBoss() ? 110 : 132;
                int groundY = enemy.isBoss() ? 246 : 244;
                enemyHoverBounds.setBounds(baseEx, baseEy, eImg.getWidth(), eImg.getHeight());
                drawAnimatedCombatant(g2, eImg,
                        baseEx + (int) Math.round(eLungeOffset + eShake),
                        baseEy,
                        groundY,
                        eWave,
                        enemyDefeatProgress,
                        enemy.hasBurn(), enemy.hasPoison(), enemy.hasChill());
            }
        }

        // Elemental attack VFX & Heal aura VFX
        drawAttackEffects(g2);
        drawHealEffects(g2);

        // Center-aligned & screen-clamped floating damage / status popups
        g2.setFont(UITheme.FONT_DAMAGE);
        FontMetrics pfm = g2.getFontMetrics();
        for (FloatingPopup p : popups) {
            float alpha = Math.max(0f, Math.min(1f, p.life / (float) p.maxLife));
            int textW = pfm.stringWidth(p.text);
            int drawX = (int) Math.round(p.anchorCenterX - textW / 2.0);
            drawX = Math.max(16, Math.min(w - textW - 16, drawX));
            int drawY = (int) Math.round(p.y);
            Color renderColor = p.shimmer && ((animTick / 4) % 2 == 0)
                    ? new Color(255, 224, 68)
                    : p.color;
            g2.setColor(new Color(0, 0, 0, (int) (alpha * 220)));
            g2.drawString(p.text, drawX + 2, drawY + 2);
            g2.setColor(new Color(renderColor.getRed(), renderColor.getGreen(), renderColor.getBlue(), (int) (alpha * 255)));
            g2.drawString(p.text, drawX, drawY);
        }

        if (battleSystem != null) {
            if (hoveringPlayer) {
                drawCharacterStatTooltip(g2, battleSystem.getPlayer(), 280, 168);
            } else if (hoveringEnemy) {
                drawCharacterStatTooltip(g2, battleSystem.getEnemy(), 456, 162);
            }
        }

        // Bottom HUD background frame
        g2.setColor(UITheme.BG_DEEP);
        g2.fillRect(0, 348, w, h - 348);
        UITheme.drawPixelFrame(g2, 10, 352, w - 20, h - 360, UITheme.PANEL_DARK, UITheme.BORDER_STEEL);

        g2.dispose();
    }

    private void drawAnimatedCombatant(
            Graphics2D g2,
            BufferedImage img,
            int baseX,
            int baseY,
            int groundShadowY,
            double wave,
            float defeatProgress,
            boolean burning,
            boolean poisoned,
            boolean chilled) {
        int baseW = img.getWidth();
        int baseH = img.getHeight();
        float alpha = Math.max(0.0f, 1.0f - defeatProgress);
        int sinkY = (int) Math.round(defeatProgress * 26.0);

        // Idle squash & stretch (~4% height, ~2.5% width) anchored to feet
        double scaleY = 1.0 + wave * 0.04;
        double scaleX = 1.0 - wave * 0.025;
        int drawW = Math.max(1, (int) Math.round(baseW * scaleX));
        int drawH = Math.max(1, (int) Math.round(baseH * scaleY));
        int bobY = (int) Math.round(wave * 3.5);

        int drawX = baseX + (baseW - drawW) / 2;
        int drawY = baseY + (baseH - drawH) + bobY + sinkY;

        // Single flat pixelated oval shadow under feet (snapped to 2px steps)
        int shadowBaseW = Math.max(36, baseW - 26);
        int shadowW = (((int) Math.round(shadowBaseW * (1.0 - wave * 0.06))) / 2) * 2;
        int shadowH = 14;
        int shadowX = baseX + (baseW - shadowW) / 2;
        int shadowY = groundShadowY - shadowH / 2;
        int shadowAlpha = (int) Math.round(alpha * 190);
        g2.setColor(new Color(8, 10, 18, Math.max(0, Math.min(255, shadowAlpha))));
        g2.fillRect(shadowX + 8, shadowY, Math.max(4, shadowW - 16), shadowH);
        g2.fillRect(shadowX + 2, shadowY + 3, Math.max(4, shadowW - 4), shadowH - 6);
        g2.fillRect(shadowX, shadowY + 5, shadowW, shadowH - 10);

        Composite oldComposite = g2.getComposite();
        if (alpha < 1.0f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }
        g2.drawImage(img, drawX, drawY, drawW, drawH, null);
        if (alpha > 0.25f) {
            drawStatusParticles(g2, drawX, drawY, drawW, drawH, burning, poisoned, chilled);
        }
        g2.setComposite(oldComposite);
    }

    private void drawCharacterStatTooltip(
            Graphics2D g, com.monsterarena.model.Character character, int x, int y) {
        int cardW = 228;
        int cardH = character instanceof PlayerMonster ? 146 : 128;
        Color elemColor = SpriteGenerator.getElementColor(character.getElement());
        UITheme.drawPixelFrame(g, x, y, cardW, cardH, new Color(16, 19, 34, 242), elemColor);

        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.BORDER_GOLD);
        g.drawString(character.getName() + " [" + character.getElement().getDisplayName() + "]", x + 12, y + 22);

        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.TEXT_MUTED);
        g.drawString(character.getRoleTitle(), x + 12, y + 38);

        g.setColor(UITheme.HP_GREEN);
        g.drawString(String.format("HP:  %d / %d", character.getCurrentHp(), character.getMaxHp()), x + 12, y + 58);

        int nextY = y + 74;
        if (character instanceof PlayerMonster pm) {
            g.setColor(UITheme.MP_CYAN);
            g.drawString(String.format("MP:  %d / %d", pm.getCurrentMp(), pm.getMaxMp()), x + 12, nextY);
            nextY += 16;
        }

        g.setColor(new Color(246, 134, 88));
        g.drawString(String.format("ATK: %d  (Base %d)", character.getEffectiveAttack(), character.getBaseAttack()),
                x + 12, nextY);
        nextY += 16;

        g.setColor(new Color(114, 186, 255));
        g.drawString(String.format("DEF: %d  (Base %d)", character.getEffectiveDefense(), character.getBaseDefense()),
                x + 12, nextY);
        nextY += 16;

        if (character instanceof PlayerMonster pm) {
            g.setColor(UITheme.BORDER_GOLD);
            g.drawString(String.format("CRIT: %.0f%%  |  Passives: %d",
                    pm.getCritChance() * 100, pm.getPassiveSkills().size()), x + 12, nextY);
        } else if (character instanceof Boss boss && boss.isEnraged()) {
            g.setColor(UITheme.HP_RED);
            g.drawString("STATUS: ENRAGED (<50% HP)", x + 12, nextY);
        }
    }

    private void drawAttackEffects(Graphics2D g) {
        for (AttackEffect fx : attackEffects) {
            double progress = 1.0 - (fx.life / (double) fx.maxLife);
            float alpha = Math.max(0f, Math.min(1f, fx.life / (float) fx.maxLife));
            int r = (int) (18 + progress * 44);
            Color base = SpriteGenerator.getElementColor(fx.element);

            // Slash arc across target
            g.setStroke(new BasicStroke(4f));
            g.setColor(new Color(255, 255, 255, (int) (alpha * 230)));
            int sx1 = fx.centerX - 38 + (int) (progress * 18);
            int sy1 = fx.centerY - 34 + (int) (progress * 14);
            int sx2 = fx.centerX + 38;
            int sy2 = fx.centerY + 34;
            g.drawLine(sx1, sy1, sx2, sy2);

            g.setStroke(new BasicStroke(2.5f));
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (alpha * 220)));
            g.drawOval(fx.centerX - r, fx.centerY - r, r * 2, r * 2);

            // Elemental burst particles (fireballs, water drops, leaf blades, or impact sparks)
            for (int i = 0; i < 8; i++) {
                double angle = (Math.PI * 2.0 * i) / 8.0 + progress * 0.8;
                int px = fx.centerX + (int) Math.round(Math.cos(angle) * r);
                int py = fx.centerY + (int) Math.round(Math.sin(angle) * r);
                if (fx.element == Element.FIRE) {
                    g.setColor(new Color(255, i % 2 == 0 ? 118 : 214, 36, (int) (alpha * 235)));
                    g.fillOval(px - 5, py - 5, 10, 10);
                } else if (fx.element == Element.WATER) {
                    g.setColor(new Color(86, 212, 255, (int) (alpha * 235)));
                    g.fillOval(px - 4, py - 4, 8, 10);
                } else if (fx.element == Element.GRASS) {
                    g.setColor(new Color(102, 232, 92, (int) (alpha * 235)));
                    g.fillPolygon(
                            new int[]{px, px + 7, px, px - 5},
                            new int[]{py - 6, py, py + 6, py},
                            4
                    );
                } else {
                    g.setColor(new Color(255, 224, 128, (int) (alpha * 235)));
                    g.fillRect(px - 3, py - 3, 6, 6);
                }
            }
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void drawHealEffects(Graphics2D g) {
        for (HealEffect hx : healEffects) {
            double progress = 1.0 - (hx.life / (double) hx.maxLife);
            float alpha = Math.max(0f, Math.min(1f, hx.life / (float) hx.maxLife));

            // Expanding soft green healing ring
            int ringW = (int) (46 + progress * 40);
            g.setColor(new Color(72, 224, 118, (int) (alpha * 180)));
            g.setStroke(new BasicStroke(2.5f));
            g.drawOval(hx.centerX - ringW / 2, hx.centerY + 26 - ringW / 5, ringW, ringW / 3);

            // Rising pixel '+' heal crosses around the monster
            for (int i = 0; i < 6; i++) {
                int cx = hx.centerX - 36 + (i * 14);
                int cy = hx.centerY + 18 - (int) (progress * 54) - (i % 2) * 14;
                g.setColor(new Color(92, 244, 132, (int) (alpha * 240)));
                g.fillRect(cx - 1, cy - 5, 3, 11);
                g.fillRect(cx - 5, cy - 1, 11, 3);
                g.setColor(new Color(220, 255, 228, (int) (alpha * 220)));
                g.fillRect(cx, cy - 2, 1, 5);
            }
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void drawStatusParticles(
            Graphics2D g, int x, int y, int w, int h,
            boolean burning, boolean poisoned, boolean chilled) {
        if (burning) {
            Color[] flameColors = {new Color(255, 92, 24, 210), new Color(255, 196, 48, 220)};
            for (int i = 0; i < 6; i++) {
                int phase = (animTick + i * 7) % 24;
                int fx = x + 12 + ((i * 19 + (animTick / 4) * 5) % Math.max(20, w - 24));
                int fy = y + h - 18 - phase * 2;
                g.setColor(flameColors[i % 2]);
                g.fillRect(fx, fy, 6, 8);
                g.setColor(new Color(255, 240, 140, 210));
                g.fillRect(fx + 1, fy + 2, 3, 4);
            }
        }
        if (poisoned) {
            for (int i = 0; i < 5; i++) {
                int phase = (animTick + i * 9) % 22;
                int px = x + 14 + ((i * 21) % Math.max(20, w - 28));
                int py = y + h - 22 - phase * 2;
                g.setColor(new Color(178, 72, 245, 210));
                g.fillOval(px, py, 6, 7);
            }
        }
        if (chilled) {
            for (int i = 0; i < 6; i++) {
                int phase = (animTick + i * 8) % 26;
                int cx = x + 10 + ((i * 18) % Math.max(20, w - 20));
                int cy = y + 8 + phase * 2;
                g.setColor(new Color(120, 232, 255, 220));
                g.fillRect(cx, cy, 4, 4);
                g.setColor(Color.WHITE);
                g.fillRect(cx + 1, cy + 1, 2, 2);
            }
        }
    }

    private void drawCombatantCard(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            String name,
            String role,
            com.monsterarena.model.Element element,
            double dispHp,
            int maxHp,
            double dispMp,
            int maxMp,
            boolean showMp,
            boolean defending,
            boolean atkBuff,
            boolean defBuff,
            int burnTurns,
            int poisonTurns,
            int chillTurns,
            boolean enraged) {
        Color border = enraged ? UITheme.HP_RED : UITheme.BORDER_STEEL;
        UITheme.drawPixelFrame(g, x, y, w, h, UITheme.PANEL_DARK, border);

        g.setFont(UITheme.FONT_HEADING);
        g.setColor(UITheme.TEXT_PRIMARY);
        g.drawString(name, x + 12, y + 22);

        UITheme.drawElementTag(g, x + w - 96, y + 8, element);

        // Status badges & icons row
        g.setFont(UITheme.FONT_SMALL);
        int badgeX = x + 12;
        g.setColor(enraged ? UITheme.HP_RED : UITheme.TEXT_MUTED);
        String roleStr = enraged ? "ENRAGED!" : role;
        g.drawString(roleStr, badgeX, y + 38);
        badgeX += g.getFontMetrics().stringWidth(roleStr) + 8;

        if (defending) {
            g.setColor(UITheme.MP_CYAN);
            g.drawString("[DEF]", badgeX, y + 38);
            badgeX += 38;
        }
        if (atkBuff) {
            g.setColor(UITheme.BORDER_GOLD);
            g.drawString("[+ATK]", badgeX, y + 38);
            badgeX += 44;
        }
        if (defBuff) {
            g.setColor(UITheme.HP_GREEN);
            g.drawString("[+DEF]", badgeX, y + 38);
            badgeX += 44;
        }
        if (burnTurns > 0) {
            UITheme.drawStatusIcon(g, StatusEffect.BURN, badgeX, y + 26);
            g.setColor(new Color(255, 148, 56));
            g.drawString(burnTurns + "t", badgeX + 16, y + 38);
            badgeX += 34;
        }
        if (poisonTurns > 0) {
            UITheme.drawStatusIcon(g, StatusEffect.POISON, badgeX, y + 26);
            g.setColor(new Color(196, 114, 255));
            g.drawString(poisonTurns + "t", badgeX + 16, y + 38);
            badgeX += 34;
        }
        if (chillTurns > 0) {
            UITheme.drawStatusIcon(g, StatusEffect.CHILL, badgeX, y + 26);
            g.setColor(new Color(110, 232, 255));
            g.drawString(chillTurns + "t", badgeX + 16, y + 38);
        }

        // HP bar
        double ratio = maxHp > 0 ? dispHp / maxHp : 0;
        UITheme.drawStatBar(g, x + 12, y + 46, w - 24, 18, dispHp, maxHp,
                UITheme.getDynamicHpColor(ratio),
                String.format("HP %d / %d", Math.max(0, (int) Math.round(dispHp)), maxHp));

        if (showMp) {
            UITheme.drawStatBar(g, x + 12, y + 68, w - 24, 16, dispMp, maxMp,
                    UITheme.MP_CYAN,
                    String.format("MP %d / %d", Math.max(0, (int) Math.round(dispMp)), maxMp));
        }
    }
}
