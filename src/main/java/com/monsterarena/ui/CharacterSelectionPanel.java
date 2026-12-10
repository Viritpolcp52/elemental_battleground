package com.monsterarena.ui;

import com.monsterarena.factory.MonsterFactory;
import com.monsterarena.model.PlayerMonster;
import com.monsterarena.util.Constants;
import com.monsterarena.util.SoundGenerator;
import com.monsterarena.util.SpriteGenerator;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Character selection screen presenting IGNIS (Fire), AQUA (Water), and TERRA (Grass)
 * with base stats, elemental badges, pixel-art sprites, and signature skill details.
 */
public class CharacterSelectionPanel extends JPanel {

    private final GameFrame frame;
    private final List<PlayerMonster> starters;
    private final MonsterFactory.MonsterType[] starterTypes = {
            MonsterFactory.MonsterType.IGNIS,
            MonsterFactory.MonsterType.AQUA,
            MonsterFactory.MonsterType.TERRA
    };
    private int tick;

    /**
     * Creates the Character Selection panel.
     *
     * @param frame parent {@link GameFrame}
     */
    public CharacterSelectionPanel(GameFrame frame) {
        this.frame = frame;
        this.starters = MonsterFactory.createAllStarters();

        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setLayout(null);

        UITheme.PixelButton backBtn = new UITheme.PixelButton("< BACK", UITheme.BTN_NEUTRAL);
        backBtn.setBounds(24, 20, 110, 34);
        backBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            frame.showMainMenu();
        });
        add(backBtn);

        int cardW = 280;
        int gap = 28;
        int startX = (Constants.WINDOW_WIDTH - (3 * cardW + 2 * gap)) / 2;

        for (int i = 0; i < starters.size(); i++) {
            PlayerMonster monster = starters.get(i);
            MonsterFactory.MonsterType type = starterTypes[i];
            int cardX = startX + i * (cardW + gap);

            Color elemBtnColor = switch (monster.getElement()) {
                case FIRE -> UITheme.BTN_ATTACK;
                case WATER -> UITheme.BTN_DEFEND;
                case GRASS -> UITheme.BTN_HEAL;
                case NEUTRAL -> UITheme.BTN_NEUTRAL;
            };

            UITheme.PixelButton selectBtn = new UITheme.PixelButton("CHOOSE " + monster.getName(), elemBtnColor);
            selectBtn.setBounds(cardX + 30, 444, cardW - 60, 40);
            selectBtn.addActionListener(e -> {
                SoundGenerator.playClick();
                frame.startCampaignWithMonster(type);
            });
            add(selectBtn);
        }

        Timer bobTimer = new Timer(40, e -> {
            if (isShowing()) {
                tick++;
                repaint();
            }
        });
        bobTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.applyRetroHints(g2);

        int w = getWidth();
        int h = getHeight();
        g2.setColor(UITheme.BG_DEEP);
        g2.fillRect(0, 0, w, h);

        // Header
        g2.setFont(UITheme.FONT_SUBTITLE);
        String heading = "CHOOSE YOUR MONSTER";
        FontMetrics fm = g2.getFontMetrics();
        int hx = (w - fm.stringWidth(heading)) / 2;
        g2.setColor(UITheme.BORDER_GOLD);
        g2.drawString(heading, hx, 44);

        g2.setFont(UITheme.FONT_SMALL);
        String sub = "FIRE > GRASS > WATER > FIRE  (1.5x ADVANTAGE / 0.75x WEAK)";
        FontMetrics sfm = g2.getFontMetrics();
        g2.setColor(UITheme.TEXT_MUTED);
        g2.drawString(sub, (w - sfm.stringWidth(sub)) / 2, 66);

        int cardW = 280;
        int cardH = 414;
        int gap = 28;
        int startX = (w - (3 * cardW + 2 * gap)) / 2;

        for (int i = 0; i < starters.size(); i++) {
            PlayerMonster m = starters.get(i);
            int cx = startX + i * (cardW + gap);
            int cy = 86;
            Color elemColor = SpriteGenerator.getElementColor(m.getElement());

            UITheme.drawPixelFrame(g2, cx, cy, cardW, cardH, UITheme.PANEL_DARK, elemColor);

            // Title & role
            g2.setFont(UITheme.FONT_SUBTITLE);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString(m.getName(), cx + 18, cy + 32);

            UITheme.drawElementTag(g2, cx + cardW - 94, cy + 16, m.getElement());

            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(elemColor);
            g2.drawString(m.getRoleTitle().toUpperCase(), cx + 18, cy + 50);

            // Sprite box (2-frame animated 32x32 pixel model)
            int bob = (int) Math.round(Math.sin(tick * 0.14 + i * 1.5) * 4);
            int animFrame = ((tick + i * 6) / 11) % 2;
            BufferedImage sprite = SpriteGenerator.getMonsterSprite(m.getName(), 96, animFrame);
            g2.setColor(new Color(14, 16, 26));
            g2.fillRect(cx + 68, cy + 62, 144, 110);
            g2.setColor(new Color(elemColor.getRed(), elemColor.getGreen(), elemColor.getBlue(), 90));
            g2.drawRect(cx + 68, cy + 62, 144, 110);
            g2.drawImage(sprite, cx + 92, cy + 68 + bob, null);

            // Stat bars
            int statY = cy + 186;
            UITheme.drawStatBar(g2, cx + 18, statY, cardW - 36, 18, m.getMaxHp(), 150,
                    UITheme.HP_GREEN, "HP: " + m.getMaxHp());
            UITheme.drawStatBar(g2, cx + 18, statY + 24, cardW - 36, 18, m.getBaseAttack(), 25,
                    new Color(238, 112, 68), "ATK: " + m.getBaseAttack());
            UITheme.drawStatBar(g2, cx + 18, statY + 48, cardW - 36, 18, m.getBaseDefense(), 20,
                    UITheme.MP_CYAN, "DEF: " + m.getBaseDefense());

            // Signature skill box
            int skillBoxY = cy + 266;
            UITheme.drawPixelFrame(g2, cx + 14, skillBoxY, cardW - 28, 76, UITheme.PANEL_MID, UITheme.BORDER_STEEL);
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.BORDER_GOLD);
            g2.drawString("SPECIAL: " + m.getSignatureSkill().getName().toUpperCase()
                    + " (" + m.getSignatureSkill().getMpCost() + " MP)", cx + 22, skillBoxY + 20);

            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.TEXT_PRIMARY);
            drawWrappedText(g2, m.getSignatureSkill().getDescription(), cx + 22, skillBoxY + 38, cardW - 44, 16);
        }

        g2.dispose();
    }

    /**
     * Helper to wrap descriptive text cleanly inside card bounds.
     */
    static void drawWrappedText(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight) {
        if (text == null || text.isEmpty()) {
            return;
        }
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int curY = y;
        for (String word : words) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                g.drawString(line.toString(), x, curY);
                line = new StringBuilder(word);
                curY += lineHeight;
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            g.drawString(line.toString(), x, curY);
        }
    }
}
