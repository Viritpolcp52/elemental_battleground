package com.monsterarena.ui;

import com.monsterarena.game.GameManager;
import com.monsterarena.model.ActiveSkill;
import com.monsterarena.model.PassiveSkill;
import com.monsterarena.model.PlayerMonster;
import com.monsterarena.model.Skill;
import com.monsterarena.model.SkillType;
import com.monsterarena.util.Constants;
import com.monsterarena.util.SoundGenerator;
import com.monsterarena.util.SpriteGenerator;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Post-wave reward screen presenting up to 3 non-duplicate Active or Passive skill cards
 * after clearing Waves 1-8.
 */
public class RewardPanel extends JPanel {

    private final GameFrame frame;
    private final List<UITheme.PixelButton> cardButtons;
    private List<Skill> currentChoices;

    /**
     * Creates the Skill Reward panel.
     *
     * @param frame parent {@link GameFrame}
     */
    public RewardPanel(GameFrame frame) {
        this.frame = frame;
        this.cardButtons = new ArrayList<>();
        this.currentChoices = List.of();

        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setLayout(null);
    }

    /**
     * Populates the screen with the current wave's 3 non-duplicate skill choices.
     *
     * @param choices reward skill list from {@link GameManager#getPendingRewards()}
     */
    public void loadRewards(List<Skill> choices) {
        for (UITheme.PixelButton btn : cardButtons) {
            remove(btn);
        }
        cardButtons.clear();
        this.currentChoices = choices != null ? choices : List.of();

        if (currentChoices.isEmpty()) {
            UITheme.PixelButton continueBtn = new UITheme.PixelButton("NEXT BATTLE", UITheme.BTN_HEAL);
            continueBtn.setBounds((Constants.WINDOW_WIDTH - 200) / 2, 430, 200, 44);
            continueBtn.addActionListener(e -> {
                SoundGenerator.playClick();
                frame.chooseRewardAndAdvance(null);
            });
            cardButtons.add(continueBtn);
            add(continueBtn);
        } else {
            int count = currentChoices.size();
            int cardW = 274;
            int gap = 24;
            int startX = (Constants.WINDOW_WIDTH - (count * cardW + (count - 1) * gap)) / 2;

            for (int i = 0; i < count; i++) {
                Skill skill = currentChoices.get(i);
                int cx = startX + i * (cardW + gap);
                Color btnColor = skill.getType() == SkillType.ACTIVE ? UITheme.BTN_SKILL : UITheme.BTN_HEAL;

                UITheme.PixelButton pickBtn = new UITheme.PixelButton("UNLOCK SKILL", btnColor);
                pickBtn.setBounds(cx + 32, 422, cardW - 64, 40);
                pickBtn.addActionListener(e -> {
                    SoundGenerator.playBuff();
                    frame.chooseRewardAndAdvance(skill);
                });
                cardButtons.add(pickBtn);
                add(pickBtn);
            }
        }

        revalidate();
        repaint();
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

        GameManager gm = frame.getGameManager();
        PlayerMonster player = gm.getPlayer();

        // Title banner
        g2.setFont(UITheme.FONT_SUBTITLE);
        String title = "WAVE CLEARED! CHOOSE A SKILL REWARD";
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(UITheme.BORDER_GOLD);
        g2.drawString(title, (w - fm.stringWidth(title)) / 2, 46);

        if (player != null) {
            String hpBonus = gm.getWaveManager().isBossWave() ? " (+25% HP Stage Bonus)" : " (+10% HP)";
            String status = String.format("%s  |  HP: %d/%d%s  |  MP: %d/%d (+%d MP)  |  %s",
                    player.getName(),
                    player.getCurrentHp(), player.getMaxHp(), hpBonus,
                    player.getCurrentMp(), player.getMaxMp(),
                    Constants.WAVE_WIN_MP_RESTORE,
                    gm.getProgressLabel());
            g2.setFont(UITheme.FONT_SMALL);
            FontMetrics sfm = g2.getFontMetrics();
            g2.setColor(UITheme.MP_CYAN);
            g2.drawString(status, (w - sfm.stringWidth(status)) / 2, 74);
        }

        if (currentChoices.isEmpty()) {
            g2.setFont(UITheme.FONT_HEADING);
            String msg = "All available reward skills have been mastered!";
            FontMetrics mfm = g2.getFontMetrics();
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString(msg, (w - mfm.stringWidth(msg)) / 2, 260);
            g2.dispose();
            return;
        }

        int count = currentChoices.size();
        int cardW = 274;
        int cardH = 368;
        int gap = 24;
        int startX = (w - (count * cardW + (count - 1) * gap)) / 2;

        for (int i = 0; i < count; i++) {
            Skill skill = currentChoices.get(i);
            int cx = startX + i * (cardW + gap);
            int cy = 108;

            boolean isActive = skill.getType() == SkillType.ACTIVE;
            Color accent = isActive
                    ? SpriteGenerator.getElementColor(skill.getElement())
                    : UITheme.BORDER_GOLD;

            UITheme.drawPixelFrame(g2, cx, cy, cardW, cardH, UITheme.PANEL_DARK, accent);

            // Type badge
            String typeLabel = isActive ? "ACTIVE SKILL" : "PASSIVE SKILL";
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45));
            g2.fillRect(cx + 16, cy + 16, 114, 22);
            g2.setColor(accent);
            g2.drawRect(cx + 16, cy + 16, 113, 21);
            g2.setFont(UITheme.FONT_SMALL);
            g2.drawString(typeLabel, cx + 24, cy + 31);

            if (isActive) {
                ActiveSkill active = (ActiveSkill) skill;
                String elemText = active.isUsesUserElement()
                        ? "ADAPTIVE"
                        : active.getElement().getDisplayName().toUpperCase();
                UITheme.drawElementIcon(g2, active.getElement(), cx + 136, cy + 20);
                g2.setColor(UITheme.MP_CYAN);
                g2.drawString(active.getMpCost() + " MP | " + elemText, cx + 154, cy + 31);
            } else {
                g2.setColor(UITheme.HP_GREEN);
                g2.drawString("PERMANENT", cx + 150, cy + 31);
            }

            // Skill icon / emblem box (Sword for Attack, Plus for Heal, Diamond for Stat Passives)
            UITheme.drawPixelFrame(g2, cx + 82, cy + 56, 110, 86, UITheme.PANEL_MID, accent);
            drawSkillEmblem(g2, skill, cx + 82, cy + 56, 110, 86, accent);

            // Skill name
            g2.setFont(UITheme.FONT_HEADING);
            g2.setColor(UITheme.TEXT_PRIMARY);
            FontMetrics nfm = g2.getFontMetrics();
            String sName = skill.getName();
            g2.drawString(sName, cx + (cardW - nfm.stringWidth(sName)) / 2, cy + 174);

            // Description box
            UITheme.drawPixelFrame(g2, cx + 16, cy + 194, cardW - 32, 102, new Color(18, 20, 32), UITheme.BORDER_STEEL);
            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.TEXT_PRIMARY);
            CharacterSelectionPanel.drawWrappedText(g2, skill.getDescription(), cx + 26, cy + 218, cardW - 52, 18);
        }

        g2.dispose();
    }

    private void drawSkillEmblem(
            Graphics2D g, Skill skill, int boxX, int boxY, int boxW, int boxH, Color accent) {
        int centerX = boxX + boxW / 2;
        int centerY = boxY + boxH / 2;

        boolean isAttack = skill instanceof ActiveSkill active && active.getPowerMultiplier() > 0;
        boolean isHeal = !isAttack && (
                (skill instanceof ActiveSkill active && active.getHealAmount() > 0)
                || (skill instanceof PassiveSkill passive
                && passive.getEffectType() == PassiveSkill.EffectType.REGENERATION)
        );

        if (isHeal) {
            // Crisp pixel-art '+' healing emblem
            Color plusColor = UITheme.HP_GREEN;
            g.setColor(new Color(14, 18, 28));
            g.fillRect(centerX - 8, centerY - 22, 16, 44);
            g.fillRect(centerX - 22, centerY - 8, 44, 16);

            g.setColor(plusColor);
            g.fillRect(centerX - 6, centerY - 20, 12, 40);
            g.fillRect(centerX - 20, centerY - 6, 40, 12);

            g.setColor(new Color(196, 255, 208));
            g.fillRect(centerX - 3, centerY - 17, 6, 34);
            g.fillRect(centerX - 17, centerY - 3, 34, 6);
        } else if (isAttack) {
            // Crisp diagonal pixel-art sword emblem tinted with skill element accent
            int s = 3; // 3px pixel block size
            int ox = centerX - 24;
            int oy = centerY - 24;
            Color bladeLight = new Color(235, 244, 255);
            Color bladeEdge = accent;
            Color hiltGold = UITheme.BORDER_GOLD;
            Color gripBrown = new Color(118, 74, 42);

            // Blade diagonal (top-right to bottom-left)
            for (int i = 0; i < 9; i++) {
                int bx = ox + (13 - i) * s;
                int by = oy + (2 + i) * s;
                g.setColor(new Color(18, 16, 26));
                g.fillRect(bx - 1, by - 1, s * 2 + 2, s * 2 + 2);
                g.setColor(bladeEdge);
                g.fillRect(bx, by, s * 2, s * 2);
                g.setColor(bladeLight);
                g.fillRect(bx, by, s, s);
            }
            // Crossguard
            g.setColor(hiltGold);
            g.fillRect(ox + 3 * s, oy + 9 * s, s * 2, s * 2);
            g.fillRect(ox + 4 * s, oy + 10 * s, s * 2, s * 2);
            g.fillRect(ox + 5 * s, oy + 11 * s, s * 2, s * 2);
            g.fillRect(ox + 6 * s, oy + 12 * s, s * 2, s * 2);
            // Grip & pommel
            g.setColor(gripBrown);
            g.fillRect(ox + 3 * s, oy + 11 * s, s * 2, s * 2);
            g.fillRect(ox + 2 * s, oy + 12 * s, s * 2, s * 2);
            g.setColor(hiltGold);
            g.fillRect(ox + s, oy + 13 * s, s * 2, s * 2);
        } else {
            // Stat / Passive boost: crisp 8-bit upward upgrade arrow
            int s = 4;
            int ox = centerX - 20;
            int oy = cyOffset(boxY, boxH) - 22;

            // Dark outline
            g.setColor(new Color(14, 16, 28));
            g.fillRect(ox + 3 * s - 2, oy - 2, 4 * s + 4, 2 * s + 4);
            g.fillRect(ox + s - 2, oy + 2 * s - 2, 8 * s + 4, 3 * s + 4);
            g.fillRect(ox + 3 * s - 2, oy + 5 * s - 2, 4 * s + 4, 6 * s + 4);

            // Arrowhead (upward gold arrow)
            g.setColor(accent);
            g.fillRect(ox + 4 * s, oy, 2 * s, s);
            g.fillRect(ox + 3 * s, oy + s, 4 * s, s);
            g.fillRect(ox + 2 * s, oy + 2 * s, 6 * s, s);
            g.fillRect(ox + s, oy + 3 * s, 8 * s, 2 * s);
            // Arrow shaft
            g.fillRect(ox + 3 * s, oy + 5 * s, 4 * s, 6 * s);

            // Bright inner highlight
            g.setColor(new Color(255, 246, 176));
            g.fillRect(ox + 4 * s, oy + s, s, 9 * s);
        }
    }

    private static int cyOffset(int boxY, int boxH) {
        return boxY + boxH / 2;
    }
}
