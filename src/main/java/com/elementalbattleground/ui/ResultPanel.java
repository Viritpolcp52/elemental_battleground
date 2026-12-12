package com.elementalbattleground.ui;

import com.elementalbattleground.game.GameManager;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.model.Skill;
import com.elementalbattleground.util.Constants;
import com.elementalbattleground.util.SoundGenerator;
import com.elementalbattleground.util.SpriteGenerator;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * End-of-run screen displaying either VICTORY (CLEAR GAME) or GAME OVER,
 * along with campaign statistics and learned skills summary.
 */
public class ResultPanel extends JPanel {

    private final GameFrame frame;
    private boolean victory;

    /**
     * Creates the Result panel.
     *
     * @param frame parent {@link GameFrame}
     */
    public ResultPanel(GameFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setLayout(null);

        UITheme.PixelButton playAgainBtn = new UITheme.PixelButton("PLAY AGAIN", UITheme.BTN_HEAL);
        playAgainBtn.setBounds(270, 444, 190, 44);
        playAgainBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            frame.showCharacterSelection();
        });
        add(playAgainBtn);

        UITheme.PixelButton menuBtn = new UITheme.PixelButton("MAIN MENU", UITheme.BTN_DEFEND);
        menuBtn.setBounds(500, 444, 190, 44);
        menuBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            frame.showMainMenu();
        });
        add(menuBtn);
    }

    /**
     * Configures whether this panel presents Victory or Game Over.
     *
     * @param victory {@code true} for Victory (Clear Game), {@code false} for Game Over
     */
    public void setResult(boolean victory) {
        this.victory = victory;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.applyRetroHints(g2);

        int w = getWidth();
        int h = getHeight();
        Color flatBg = victory ? new Color(14, 24, 20) : new Color(28, 12, 16);
        Color accent = victory ? UITheme.BORDER_GOLD : UITheme.HP_RED;

        g2.setColor(flatBg);
        g2.fillRect(0, 0, w, h);

        UITheme.drawPixelFrame(g2, 160, 26, w - 320, 90, UITheme.PANEL_DARK, accent);
        g2.setFont(UITheme.FONT_TITLE);
        String headline = victory ? "CLEAR GAME!" : "GAME OVER";
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.BLACK);
        g2.drawString(headline, (w - fm.stringWidth(headline)) / 2 + 2, 82);
        g2.setColor(accent);
        g2.drawString(headline, (w - fm.stringWidth(headline)) / 2, 80);

        g2.setFont(UITheme.FONT_SMALL);
        String sub = victory
                ? "ALL 3 REALMS CONQUERED! THE ABYSS KING HAS FALLEN!"
                : "YOUR MONSTER FELL IN BATTLE. RISE AGAIN, CHALLENGER!";
        FontMetrics sfm = g2.getFontMetrics();
        g2.setColor(UITheme.TEXT_PRIMARY);
        g2.drawString(sub, (w - sfm.stringWidth(sub)) / 2, 104);

        UITheme.drawPixelFrame(g2, 120, 136, w - 240, 280, UITheme.PANEL_DARK, accent);

        GameManager gm = frame.getGameManager();
        PlayerMonster player = gm.getPlayer();
        if (player != null) {
            BufferedImage sprite = SpriteGenerator.getMonsterSprite(player.getName(), 112);
            g2.drawImage(sprite, 158, 174, null);

            int infoX = 300;
            g2.setFont(UITheme.FONT_SUBTITLE);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString(player.getName() + "  (" + player.getElement().getDisplayName() + ")", infoX, 178);

            g2.setFont(UITheme.FONT_BODY_BOLD);
            g2.setColor(UITheme.BORDER_GOLD);
            g2.drawString("Waves Cleared: " + gm.getWaveManager().getTotalWavesCleared()
                    + " / " + Constants.TOTAL_BATTLES, infoX, 208);

            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString(String.format("Final Stats:  HP %d/%d   |   ATK %d   |   DEF %d   |   Crit %.0f%%",
                    player.getCurrentHp(), player.getMaxHp(),
                    player.getEffectiveAttack(), player.getEffectiveDefense(),
                    player.getCritChance() * 100), infoX, 236);

            List<Skill> learned = new ArrayList<>();
            learned.addAll(player.getActiveSkills());
            learned.addAll(player.getPassiveSkills());

            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.MP_CYAN);
            g2.drawString("UNLOCKED SKILLS (" + learned.size() + "):", infoX, 268);

            StringBuilder skillLine = new StringBuilder();
            if (learned.isEmpty()) {
                skillLine.append("None");
            } else {
                for (int i = 0; i < learned.size(); i++) {
                    if (i > 0) {
                        skillLine.append(", ");
                    }
                    skillLine.append(learned.get(i).getName());
                }
            }
            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.TEXT_MUTED);
            CharacterSelectionPanel.drawWrappedText(g2, skillLine.toString(), infoX, 290, 500, 18);
        }

        g2.dispose();
    }
}
