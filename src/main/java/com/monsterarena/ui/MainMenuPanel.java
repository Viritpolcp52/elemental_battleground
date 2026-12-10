package com.monsterarena.ui;

import com.monsterarena.util.Constants;
import com.monsterarena.util.SoundGenerator;
import com.monsterarena.util.SpriteGenerator;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Animated retro Main Menu screen featuring pixel-art monster showcases,
 * floating particles driven by a {@link Timer}, sound toggle, and instructions dialog.
 */
public class MainMenuPanel extends JPanel {

    private static final class Particle {
        double x;
        double y;
        double speed;
        int size;
        Color color;
    }

    private final GameFrame frame;
    private final List<Particle> particles;
    private final BufferedImage ignisSprite;
    private final BufferedImage aquaSprite;
    private final BufferedImage terraSprite;
    private final UITheme.PixelButton soundButton;
    private int tickCounter;

    /**
     * Creates the Main Menu panel.
     *
     * @param frame parent {@link GameFrame} controller
     */
    public MainMenuPanel(GameFrame frame) {
        this.frame = frame;
        this.particles = new ArrayList<>();
        this.ignisSprite = SpriteGenerator.getMonsterSprite("IGNIS", 96);
        this.aquaSprite = SpriteGenerator.getMonsterSprite("AQUA", 96);
        this.terraSprite = SpriteGenerator.getMonsterSprite("TERRA", 96);

        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setLayout(null);

        Random rnd = new Random(7);
        Color[] palette = {
                new Color(255, 132, 64, 140),
                new Color(82, 194, 255, 140),
                new Color(102, 224, 128, 140),
                new Color(240, 200, 96, 120)
        };
        for (int i = 0; i < 42; i++) {
            Particle p = new Particle();
            p.x = rnd.nextInt(Constants.WINDOW_WIDTH);
            p.y = rnd.nextInt(Constants.WINDOW_HEIGHT);
            p.speed = 0.5 + rnd.nextDouble() * 1.1;
            p.size = 2 + rnd.nextInt(3);
            p.color = palette[i % palette.length];
            particles.add(p);
        }

        int btnW = 240;
        int btnH = 38;
        int centerX = (Constants.WINDOW_WIDTH - btnW) / 2;

        UITheme.PixelButton startBtn = new UITheme.PixelButton("START GAME", UITheme.BTN_ATTACK);
        startBtn.setBounds(centerX, 296, btnW, btnH);
        startBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            frame.showCharacterSelection();
        });
        add(startBtn);

        UITheme.PixelButton howToBtn = new UITheme.PixelButton("HOW TO PLAY", UITheme.BTN_DEFEND);
        howToBtn.setBounds(centerX, 342, btnW, btnH);
        howToBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            showHowToPlayDialog();
        });
        add(howToBtn);

        soundButton = new UITheme.PixelButton("SOUND: ON", UITheme.BTN_HEAL);
        soundButton.setBounds(centerX, 388, btnW, btnH);
        soundButton.addActionListener(e -> {
            boolean muted = SoundGenerator.toggleMute();
            soundButton.setText(muted ? "SOUND: OFF" : "SOUND: ON");
            soundButton.setBaseColor(muted ? UITheme.BTN_NEUTRAL : UITheme.BTN_HEAL);
            if (!muted) {
                SoundGenerator.playClick();
            }
        });
        add(soundButton);

        UITheme.PixelButton exitBtn = new UITheme.PixelButton("EXIT", UITheme.BTN_NEUTRAL);
        exitBtn.setBounds(centerX, 434, btnW, btnH);
        exitBtn.addActionListener(e -> {
            SoundGenerator.playClick();
            SoundGenerator.stopBgm();
            System.exit(0);
        });
        add(exitBtn);

        Timer animTimer = new Timer(33, e -> {
            if (!isShowing()) {
                return;
            }
            tickCounter++;
            for (Particle p : particles) {
                p.y -= p.speed;
                if (p.y < -6) {
                    p.y = Constants.WINDOW_HEIGHT + 4;
                }
            }
            repaint();
        });
        animTimer.start();
    }

    /**
     * Syncs the sound toggle label with {@link SoundGenerator#isMuted()}.
     */
    public void syncSoundLabel() {
        boolean muted = SoundGenerator.isMuted();
        soundButton.setText(muted ? "SOUND: OFF" : "SOUND: ON");
        soundButton.setBaseColor(muted ? UITheme.BTN_NEUTRAL : UITheme.BTN_HEAL);
    }

    private void showHowToPlayDialog() {
        String guide = """
                ELEMENTAL BATTLEGROUND - TACTICAL GUIDE

                1. CHOOSE YOUR MONSTER:
                   - IGNIS (Fire): High ATK striker (Flame Burst)
                   - AQUA (Water): Balanced bruiser (Aqua Wave + Heal)
                   - TERRA (Grass): Tanky guardian (Nature Guard + Shield + Cleanse)

                2. ELEMENTAL ADVANTAGE & STATUS EFFECTS:
                   - FIRE > GRASS > WATER > FIRE (1.5x Damage / 0.75x Weak)
                   - NEUTRAL deals & takes 1.0x against all elements.
                   - FIRE inflicts BURN (7% Max HP/turn for 2 turns).
                   - WATER inflicts CHILL (-20% ATK & 4% Max HP/turn for 2 turns).
                   - GRASS inflicts POISON (-20% DEF & 5% Max HP/turn for 2 turns).

                3. COMBAT ACTIONS:
                   - ATTACK: Basic hit (15% base Crit for 1.5x dmg).
                   - DEFEND: Reduces next incoming damage by 50%.
                   - HEAL: Restores +25 HP (max 2 uses per battle).
                   - BUFF: +30% ATK for 2 turns (non-stackable).
                   - SKILLS: Spend MP (20-35 MP) for powerful Active Skills.

                4. CAMPAIGN & REWARDS:
                   - Survive 3 Stages x 3 Waves (Wave 3 = Stage Boss!).
                   - Recover +20 MP & bonus HP after every wave victory.
                   - Pick 1 of 3 unique Active or Passive Skills after Waves 1-8!
                """;
        JOptionPane.showMessageDialog(frame, guide, "How To Play - Elemental Battleground", JOptionPane.INFORMATION_MESSAGE);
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

        // Retro 8-bit starfield / embers
        for (Particle p : particles) {
            g2.setColor(p.color);
            g2.fillRect((int) p.x, (int) p.y, p.size * 2, p.size * 2);
        }

        // Title banner frame (flat classic RPG blue + thick white border)
        UITheme.drawPixelFrame(g2, 90, 14, w - 180, 82, UITheme.PANEL_DARK, UITheme.BORDER_STEEL);

        g2.setFont(UITheme.FONT_TITLE);
        FontMetrics fm = g2.getFontMetrics();
        String title = "ELEMENTAL BATTLEGROUND";
        int tx = (w - fm.stringWidth(title)) / 2;
        g2.setColor(Color.BLACK);
        g2.drawString(title, tx + 3, 57);
        g2.setColor(UITheme.BORDER_GOLD);
        g2.drawString(title, tx, 54);

        g2.setFont(UITheme.FONT_SMALL);
        String subtitle = "ELEMENTAL TURN-BASED RPG  |  3 STAGES  |  9 WAVES";
        FontMetrics sfm = g2.getFontMetrics();
        int sx = (w - sfm.stringWidth(subtitle)) / 2;
        g2.setColor(UITheme.TEXT_MUTED);
        g2.drawString(subtitle, sx, 82);

        // Elemental wheel logo directly after the game title
        UITheme.drawElementalWheelLogo(g2, w / 2, 146);

        // Three bobbing & 2-frame animated starter monster sprites
        int frameIdx = (tickCounter / 12) % 2;
        int bob1 = (int) Math.round(Math.sin(tickCounter * 0.12) * 4);
        int bob2 = (int) Math.round(Math.sin(tickCounter * 0.12 + 2.0) * 4);
        int bob3 = (int) Math.round(Math.sin(tickCounter * 0.12 + 4.0) * 4);

        g2.drawImage(SpriteGenerator.getMonsterSprite("IGNIS", 76, frameIdx), 220, 192 + bob1, null);
        g2.drawImage(SpriteGenerator.getMonsterSprite("AQUA", 76, (frameIdx + 1) % 2), (w - 76) / 2, 192 + bob2, null);
        g2.drawImage(SpriteGenerator.getMonsterSprite("TERRA", 76, frameIdx), w - 296, 192 + bob3, null);

        g2.setFont(UITheme.FONT_SMALL);
        UITheme.drawElementIcon(g2, com.monsterarena.model.Element.FIRE, 224, 270);
        g2.setColor(SpriteGenerator.getElementColor(com.monsterarena.model.Element.FIRE));
        g2.drawString("IGNIS", 242, 282);
        UITheme.drawElementIcon(g2, com.monsterarena.model.Element.WATER, (w - 60) / 2, 270);
        g2.setColor(SpriteGenerator.getElementColor(com.monsterarena.model.Element.WATER));
        g2.drawString("AQUA", (w - 26) / 2, 282);
        UITheme.drawElementIcon(g2, com.monsterarena.model.Element.GRASS, w - 294, 270);
        g2.setColor(SpriteGenerator.getElementColor(com.monsterarena.model.Element.GRASS));
        g2.drawString("TERRA", w - 276, 282);

        g2.dispose();
    }
}
