package com.monsterarena.ui;

import com.monsterarena.model.Element;
import com.monsterarena.model.StatusEffect;
import com.monsterarena.util.SpriteGenerator;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Retro 8-bit RPG visual theme featuring flat blocky panels, thick white/black borders,
 * aliased pixel typography, segmented block HP/MP bars, and NES/SNES-style buttons.
 */
public final class UITheme {

    public static final Color BG_DEEP = new Color(10, 12, 24);
    public static final Color PANEL_DARK = new Color(16, 24, 68);
    public static final Color PANEL_MID = new Color(12, 16, 40);
    public static final Color BORDER_GOLD = new Color(248, 208, 56);
    public static final Color BORDER_STEEL = new Color(240, 244, 248);
    public static final Color TEXT_PRIMARY = new Color(248, 248, 248);
    public static final Color TEXT_MUTED = new Color(168, 176, 198);

    public static final Color HP_GREEN = new Color(56, 216, 80);
    public static final Color HP_YELLOW = new Color(248, 208, 48);
    public static final Color HP_RED = new Color(232, 56, 56);
    public static final Color MP_CYAN = new Color(56, 168, 248);

    public static final Color BTN_ATTACK = new Color(20, 32, 96);
    public static final Color BTN_DEFEND = new Color(20, 32, 96);
    public static final Color BTN_HEAL = new Color(20, 32, 96);
    public static final Color BTN_BUFF = new Color(20, 32, 96);
    public static final Color BTN_SKILL = new Color(20, 32, 96);
    public static final Color BTN_NEUTRAL = new Color(14, 16, 28);

    private static final String PIXEL_FONT_FAMILY = resolvePixelFontFamily();

    public static final Font FONT_TITLE = new Font(PIXEL_FONT_FAMILY, Font.BOLD, 34);
    public static final Font FONT_SUBTITLE = new Font(PIXEL_FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_HEADING = new Font(PIXEL_FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(PIXEL_FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = new Font(PIXEL_FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font(PIXEL_FONT_FAMILY, Font.BOLD, 11);
    public static final Font FONT_LOG = new Font(PIXEL_FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_DAMAGE = new Font(PIXEL_FONT_FAMILY, Font.BOLD, 20);

    private UITheme() {
        // Utility theme class
    }

    private static String resolvePixelFontFamily() {
        try {
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
            ));
            if (available.contains("Press Start 2P")) {
                return "Press Start 2P";
            }
            if (available.contains("Courier New")) {
                return "Courier New";
            }
        } catch (Exception ignored) {
            // Fallback in headless/restricted environments
        }
        return Font.MONOSPACED;
    }

    /**
     * Enables raw pixelated / aliased rendering hints for authentic 8-bit text and geometry.
     *
     * @param g2 target graphics context
     */
    public static void applyRetroHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    /**
     * Draws a flat blocky 8-bit RPG dialog frame with thick outer border and sharp 90-degree corners.
     *
     * @param g      target graphics context
     * @param x      left coordinate
     * @param y      top coordinate
     * @param w      width
     * @param h      height
     * @param fill   flat solid fill color
     * @param border thick outer border color
     */
    public static void drawPixelFrame(Graphics2D g, int x, int y, int w, int h, Color fill, Color border) {
        // Solid outer black frame
        g.setColor(Color.BLACK);
        g.fillRect(x, y, w, h);

        // Thick bright border (2px)
        g.setColor(border != null ? border : BORDER_STEEL);
        g.fillRect(x + 2, y + 2, w - 4, h - 4);

        // Inner black separator (2px)
        g.setColor(Color.BLACK);
        g.fillRect(x + 4, y + 4, w - 8, h - 8);

        // Flat solid interior fill
        g.setColor(fill != null ? fill : PANEL_DARK);
        g.fillRect(x + 6, y + 6, Math.max(0, w - 12), Math.max(0, h - 12));
    }

    /**
     * Draws a segmented 8-bit block HP or MP bar with thick borders and crisp aliased text.
     *
     * @param g        target graphics context
     * @param x        left coordinate
     * @param y        top coordinate
     * @param w        width
     * @param h        height
     * @param current  current displayed value
     * @param max      maximum value
     * @param barColor block fill color
     * @param label    text label rendered inside the bar
     */
    public static void drawStatBar(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            double current,
            int max,
            Color barColor,
            String label) {
        // Thick white/black pixel border
        g.setColor(BORDER_STEEL);
        g.fillRect(x, y, w, h);
        g.setColor(Color.BLACK);
        g.fillRect(x + 2, y + 2, w - 4, h - 4);

        int innerX = x + 3;
        int innerY = y + 3;
        int innerW = w - 6;
        int innerH = h - 6;

        // Segmented 8-bit blocks
        int totalBlocks = 16;
        int gap = 2;
        double ratio = max > 0 ? Math.max(0.0, Math.min(1.0, current / max)) : 0.0;
        int filledBlocks = (int) Math.ceil(ratio * totalBlocks);
        if (current <= 0) {
            filledBlocks = 0;
        }

        int blockW = Math.max(2, (innerW - (totalBlocks - 1) * gap) / totalBlocks);
        int usedW = totalBlocks * blockW + (totalBlocks - 1) * gap;
        int startX = innerX + Math.max(0, (innerW - usedW) / 2);

        for (int i = 0; i < totalBlocks; i++) {
            int bx = startX + i * (blockW + gap);
            g.setColor(i < filledBlocks ? barColor : new Color(34, 36, 52));
            g.fillRect(bx, innerY, blockW, innerH);
        }

        if (label != null && !label.isEmpty()) {
            g.setFont(FONT_SMALL);
            FontMetrics fm = g.getFontMetrics();
            int tx = x + (w - fm.stringWidth(label)) / 2;
            int ty = y + ((h - fm.getHeight()) / 2) + fm.getAscent();
            g.setColor(Color.BLACK);
            g.drawString(label, tx + 1, ty + 1);
            g.setColor(TEXT_PRIMARY);
            g.drawString(label, tx, ty);
        }
    }

    /**
     * Picks green, yellow, or red HP bar color dynamically based on remaining percentage.
     *
     * @param ratio HP fraction in {@code [0.0, 1.0]}
     * @return dynamic HP color
     */
    public static Color getDynamicHpColor(double ratio) {
        if (ratio > 0.50) {
            return HP_GREEN;
        }
        if (ratio > 0.25) {
            return HP_YELLOW;
        }
        return HP_RED;
    }

    /**
     * Draws a flat 8-bit elemental tag box with its pixel elemental icon.
     *
     * @param g       graphics context
     * @param x       left coordinate
     * @param y       top coordinate
     * @param element element to display
     */
    public static void drawElementTag(Graphics2D g, int x, int y, Element element) {
        Color color = SpriteGenerator.getElementColor(element);
        String text = element.getDisplayName().toUpperCase();
        g.setFont(FONT_SMALL);
        FontMetrics fm = g.getFontMetrics();
        int iconW = 14;
        int padW = iconW + fm.stringWidth(text) + 14;
        int tagH = 18;
        g.setColor(Color.BLACK);
        g.fillRect(x, y, padW, tagH);
        g.setColor(color);
        g.drawRect(x, y, padW - 1, tagH - 1);
        drawElementIcon(g, element, x + 4, y + 2);
        g.setColor(color);
        g.drawString(text, x + 20, y + 13);
    }

    /**
     * Draws a crisp 14x14 pixel-art elemental icon (Flame for Fire, Droplet for Water,
     * Leaf for Grass, and Star crystal for Neutral).
     *
     * @param g       graphics context
     * @param element elemental affinity
     * @param x       left coordinate
     * @param y       top coordinate
     */
    public static void drawElementIcon(Graphics2D g, Element element, int x, int y) {
        Element safe = element != null ? element : Element.NEUTRAL;
        switch (safe) {
            case FIRE -> {
                g.setColor(new Color(224, 58, 34));
                g.fillRect(x + 3, y + 5, 8, 7);
                g.fillRect(x + 5, y + 2, 4, 3);
                g.fillRect(x + 6, y + 1, 2, 1);
                g.setColor(new Color(255, 148, 36));
                g.fillRect(x + 4, y + 6, 6, 5);
                g.setColor(new Color(255, 228, 92));
                g.fillRect(x + 5, y + 8, 4, 3);
            }
            case WATER -> {
                g.setColor(new Color(44, 152, 245));
                g.fillRect(x + 6, y + 1, 2, 2);
                g.fillRect(x + 5, y + 3, 4, 2);
                g.fillRect(x + 3, y + 5, 8, 6);
                g.fillRect(x + 4, y + 11, 6, 2);
                g.setColor(new Color(180, 240, 255));
                g.fillRect(x + 4, y + 6, 2, 3);
            }
            case GRASS -> {
                g.setColor(new Color(52, 186, 82));
                g.fillRect(x + 4, y + 2, 7, 7);
                g.fillRect(x + 3, y + 4, 8, 5);
                g.setColor(new Color(148, 240, 114));
                g.fillRect(x + 5, y + 4, 4, 3);
                g.setColor(new Color(32, 118, 52));
                g.fillRect(x + 2, y + 9, 2, 3);
            }
            case NEUTRAL -> {
                g.setColor(new Color(184, 148, 255));
                g.fillRect(x + 6, y + 1, 2, 12);
                g.fillRect(x + 1, y + 6, 12, 2);
                g.fillRect(x + 4, y + 4, 6, 6);
                g.setColor(Color.WHITE);
                g.fillRect(x + 6, y + 6, 2, 2);
            }
        }
    }

    /**
     * Draws a retro 8-bit Elemental Wheel logo crest centered at {@code (centerX, centerY)}
     * showing FIRE -> GRASS -> WATER -> FIRE clockwise advantage arrows with NEUTRAL in the center,
     * using the existing pixel-art element icons.
     *
     * @param g       graphics context
     * @param centerX horizontal center of the crest
     * @param centerY vertical center of the crest
     */
    public static void drawElementalWheelLogo(Graphics2D g, int centerX, int centerY) {
        int fireX = centerX;
        int fireY = centerY - 34;
        int grassX = centerX + 46;
        int grassY = centerY + 24;
        int waterX = centerX - 46;
        int waterY = centerY + 24;
        int neutralX = centerX;
        int neutralY = centerY + 4;

        // Faint retro connecting ring behind arrows
        g.setColor(new Color(70, 86, 128, 120));
        g.drawOval(centerX - 44, centerY - 34, 88, 72);

        // Clockwise yellow advantage arrows: FIRE -> GRASS -> WATER -> FIRE
        Color arrowColor = new Color(255, 224, 64);
        drawPixelArrow(g, fireX + 18, fireY + 8, grassX - 6, grassY - 18, arrowColor);
        drawPixelArrow(g, grassX - 20, grassY + 2, waterX + 20, waterY + 2, arrowColor);
        drawPixelArrow(g, waterX + 6, waterY - 18, fireX - 18, fireY + 8, arrowColor);

        // Element badges using existing pixel-art element icons
        drawElementBadge(g, Element.FIRE, fireX, fireY, new Color(236, 78, 52));
        drawElementBadge(g, Element.GRASS, grassX, grassY, new Color(72, 204, 96));
        drawElementBadge(g, Element.WATER, waterX, waterY, new Color(64, 168, 255));
        drawElementBadge(g, Element.NEUTRAL, neutralX, neutralY, new Color(184, 148, 255));
    }

    private static void drawElementBadge(Graphics2D g, Element element, int cx, int cy, Color ringColor) {
        int r = 15;
        int d = r * 2;
        g.setColor(Color.BLACK);
        g.fillOval(cx - r - 2, cy - r - 2, d + 4, d + 4);
        g.setColor(ringColor);
        g.fillOval(cx - r, cy - r, d, d);
        g.setColor(new Color(14, 18, 34));
        g.fillOval(cx - r + 2, cy - r + 2, d - 4, d - 4);

        Graphics2D iconG = (Graphics2D) g.create();
        iconG.translate(cx - 10, cy - 10);
        iconG.scale(1.5, 1.5);
        drawElementIcon(iconG, element, 0, 0);
        iconG.dispose();
    }

    private static void drawPixelArrow(Graphics2D g, int x1, int y1, int x2, int y2, Color color) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int headLen = 8;
        double wing = 0.55;
        int ax1 = (int) Math.round(x2 - headLen * Math.cos(angle - wing));
        int ay1 = (int) Math.round(y2 - headLen * Math.sin(angle - wing));
        int ax2 = (int) Math.round(x2 - headLen * Math.cos(angle + wing));
        int ay2 = (int) Math.round(y2 - headLen * Math.sin(angle + wing));

        // 1px black shadow for crispness
        g.setColor(Color.BLACK);
        g.drawLine(x1 + 1, y1 + 1, x2 + 1, y2 + 1);
        g.drawLine(x2 + 1, y2 + 1, ax1 + 1, ay1 + 1);
        g.drawLine(x2 + 1, y2 + 1, ax2 + 1, ay2 + 1);

        g.setColor(color);
        g.drawLine(x1, y1, x2, y2);
        g.drawLine(x1, y1 + 1, x2, y2 + 1);
        g.drawLine(x2, y2, ax1, ay1);
        g.drawLine(x2, y2, ax2, ay2);
    }

    /**
     * Draws a crisp 14x14 pixel-art status icon: Flame for BURN, Purple Droplet for POISON,
     * and Snowflake for CHILL.
     *
     * @param g      graphics context
     * @param status status affliction
     * @param x      left coordinate
     * @param y      top coordinate
     */
    public static void drawStatusIcon(Graphics2D g, StatusEffect status, int x, int y) {
        if (status == null) {
            return;
        }
        switch (status) {
            case BURN -> drawElementIcon(g, Element.FIRE, x, y);
            case POISON -> {
                g.setColor(new Color(164, 54, 232));
                g.fillRect(x + 6, y + 1, 2, 2);
                g.fillRect(x + 5, y + 3, 4, 2);
                g.fillRect(x + 3, y + 5, 8, 6);
                g.fillRect(x + 4, y + 11, 6, 2);
                g.setColor(new Color(224, 168, 255));
                g.fillRect(x + 4, y + 6, 2, 3);
            }
            case CHILL -> {
                g.setColor(new Color(98, 228, 255));
                g.fillRect(x + 6, y + 1, 2, 12);
                g.fillRect(x + 1, y + 6, 12, 2);
                g.fillRect(x + 3, y + 3, 2, 2);
                g.fillRect(x + 9, y + 3, 2, 2);
                g.fillRect(x + 3, y + 9, 2, 2);
                g.fillRect(x + 9, y + 9, 2, 2);
                g.setColor(Color.WHITE);
                g.fillRect(x + 6, y + 6, 2, 2);
            }
        }
    }

    /**
     * Flat 8-bit RPG button with thick white/black borders and a pixel cursor triangle on hover/focus.
     */
    public static class PixelButton extends JButton {

        private Color baseColor;
        private boolean hovered;
        private boolean focused;
        private boolean pressed;

        /**
         * Creates a flat 8-bit {@code PixelButton}.
         *
         * @param text      button label
         * @param baseColor flat background color
         */
        public PixelButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setFont(FONT_BODY_BOLD);
            setForeground(TEXT_PRIMARY);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(140, 38));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setBaseColor(Color baseColor) {
            this.baseColor = baseColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            applyRetroHints(g2);

            int w = getWidth();
            int h = getHeight();
            int offsetY = pressed && isEnabled() ? 1 : 0;
            boolean activeHighlight = isEnabled() && hovered;

            Color fill;
            Color border;
            if (!isEnabled()) {
                fill = new Color(36, 38, 50);
                border = new Color(96, 100, 120);
            } else if (pressed) {
                fill = brighten(baseColor, 36);
                border = BORDER_GOLD;
            } else if (activeHighlight) {
                fill = brighten(baseColor, 26);
                border = TEXT_PRIMARY;
            } else {
                fill = baseColor;
                border = TEXT_PRIMARY;
            }

            drawPixelFrame(g2, 0, offsetY, w, h - offsetY, fill, border);

            // 8-bit pixel pointer triangle on hover or keyboard focus
            int px = 8;
            if (activeHighlight) {
                int cy = offsetY + (h - offsetY) / 2;
                g2.setColor(BORDER_GOLD);
                g2.fillRect(px, cy - 4, 2, 8);
                g2.fillRect(px + 2, cy - 3, 2, 6);
                g2.fillRect(px + 4, cy - 2, 2, 4);
                g2.fillRect(px + 6, cy - 1, 2, 2);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String label = getText();
            int tx = (w - fm.stringWidth(label)) / 2;
            if (activeHighlight) {
                tx = Math.max(px + 12, tx);
            }
            int ty = offsetY + ((h - offsetY - fm.getHeight()) / 2) + fm.getAscent();

            g2.setColor(Color.BLACK);
            g2.drawString(label, tx + 1, ty + 1);
            g2.setColor(isEnabled() ? getForeground() : TEXT_MUTED);
            g2.drawString(label, tx, ty);

            g2.dispose();
        }

        private static Color brighten(Color c, int delta) {
            return new Color(
                    Math.min(255, c.getRed() + delta),
                    Math.min(255, c.getGreen() + delta),
                    Math.min(255, c.getBlue() + delta)
            );
        }
    }
}
