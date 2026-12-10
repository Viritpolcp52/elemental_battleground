package com.monsterarena.util;

import com.monsterarena.model.Element;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Programmatic 24x24 2-frame pixel-art sprite, elemental color, and stage backdrop generator.
 * Renders sculpted, shaded RPG sprites with dark pixel outlines and nearest-neighbor scaling
 * so no external image assets are required.
 */
public final class SpriteGenerator {

    private static final Set<String> RESOURCE_SPRITES = Set.of("ignis", "aqua", "terra");
    private static final Map<String, BufferedImage> SPRITE_CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> RAW_RESOURCE_CACHE = new HashMap<>();

    private SpriteGenerator() {
        // Utility class
    }

    /**
     * Generates (or retrieves from cache) frame 0 of a creature's pixel-art sprite.
     *
     * @param monsterName creature name
     * @param size        target square pixel dimensions
     * @return rendered {@link BufferedImage} with transparency
     */
    public static BufferedImage getMonsterSprite(String monsterName, int size) {
        return getMonsterSprite(monsterName, size, 0);
    }

    /**
     * Generates (or retrieves from cache) an animated frame ({@code 0} or {@code 1}) of a creature's
     * sculpted 24x24 pixel-art model scaled cleanly with nearest-neighbor interpolation.
     *
     * @param monsterName creature name
     * @param size        target square pixel dimensions
     * @param frame       animation frame index (0 or 1)
     * @return rendered {@link BufferedImage}
     */
    public static BufferedImage getMonsterSprite(String monsterName, int size, int frame) {
        int animFrame = Math.abs(frame) % 2;
        String cleanName = monsterName == null ? "unknown" : monsterName.trim().toLowerCase();
        String key = cleanName + "_" + size + "_f" + animFrame;
        if (SPRITE_CACHE.containsKey(key)) {
            return SPRITE_CACHE.get(key);
        }
        BufferedImage img = loadResourceSprite(cleanName, size);
        if (img == null) {
            img = buildSculptedSprite(cleanName, size, animFrame);
        }
        SPRITE_CACHE.put(key, img);
        return img;
    }

    private static BufferedImage loadResourceSprite(String cleanName, int size) {
        if (!RESOURCE_SPRITES.contains(cleanName)) {
            return null;
        }
        try {
            BufferedImage trimmed = RAW_RESOURCE_CACHE.get(cleanName);
            if (trimmed == null) {
                try (InputStream stream = SpriteGenerator.class.getResourceAsStream("/sprites/" + cleanName + ".png")) {
                    if (stream == null) {
                        return null;
                    }
                    BufferedImage raw = ImageIO.read(stream);
                    if (raw == null) {
                        return null;
                    }
                    trimmed = trimTransparentBounds(raw);
                    RAW_RESOURCE_CACHE.put(cleanName, trimmed);
                }
            }

            double scale = Math.min(size / (double) trimmed.getWidth(), size / (double) trimmed.getHeight());
            int drawW = Math.max(1, (int) Math.round(trimmed.getWidth() * scale));
            int drawH = Math.max(1, (int) Math.round(trimmed.getHeight() * scale));
            int drawX = (size - drawW) / 2;
            int drawY = size - drawH; // Align feet to bottom edge

            BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(trimmed, drawX, drawY, drawW, drawH, null);
            g.dispose();
            return scaled;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static BufferedImage trimTransparentBounds(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 10) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            return img;
        }
        return img.getSubimage(minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
    }

    /**
     * Generates a white-tinted hit-flash copy of a sprite for combat damage feedback.
     *
     * @param source original sprite image
     * @return white silhouette flash image of matching dimensions
     */
    public static BufferedImage createHitFlashSprite(BufferedImage source) {
        BufferedImage flash = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = flash.createGraphics();
        g.drawImage(source, 0, 0, null);
        g.setComposite(AlphaComposite.SrcAtop);
        g.setColor(new Color(255, 255, 255, 215));
        g.fillRect(0, 0, source.getWidth(), source.getHeight());
        g.dispose();
        return flash;
    }

    /**
     * Paints a flat, chunky 8-bit pixelated battle arena backdrop for Stages 1-3
     * using a limited saturated retro palette (no gradients or anti-aliased curves).
     *
     * @param g      target graphics context
     * @param stage  stage number (1 = Enchanted Forest, 2 = Volcanic Land, 3 = Dark Realm)
     * @param width  canvas width
     * @param height canvas height
     */
    public static void drawStageBackdrop(Graphics2D g, int stage, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        Color skyMain;
        Color skyBand;
        Color terrainDark;
        Color terrainMid;
        Color groundMain;
        Color groundTile;
        Color padFill;
        Color padBorder;

        switch (stage) {
            case 1 -> {
                // Stage 1: Enchanted Forest (8-bit saturated greens & retro sky blue)
                skyMain = new Color(36, 112, 168);
                skyBand = new Color(56, 144, 196);
                terrainDark = new Color(24, 72, 36);
                terrainMid = new Color(40, 128, 56);
                groundMain = new Color(48, 136, 56);
                groundTile = new Color(36, 108, 44);
                padFill = new Color(28, 84, 36);
                padBorder = new Color(112, 224, 96);
            }
            case 2 -> {
                // Stage 2: Volcanic Land (8-bit crimson sky, obsidian peaks & lava tiles)
                skyMain = new Color(88, 24, 32);
                skyBand = new Color(132, 40, 32);
                terrainDark = new Color(40, 20, 24);
                terrainMid = new Color(68, 32, 32);
                groundMain = new Color(64, 28, 24);
                groundTile = new Color(184, 68, 24);
                padFill = new Color(40, 16, 16);
                padBorder = new Color(248, 136, 40);
            }
            default -> {
                // Stage 3: Dark Realm (8-bit midnight purple, void spires & neon rim)
                skyMain = new Color(16, 12, 40);
                skyBand = new Color(32, 20, 68);
                terrainDark = new Color(24, 16, 48);
                terrainMid = new Color(52, 28, 88);
                groundMain = new Color(28, 20, 52);
                groundTile = new Color(44, 28, 76);
                padFill = new Color(16, 12, 32);
                padBorder = new Color(176, 104, 248);
            }
        }

        int horizonY = (int) (height * 0.58);
        int px = 8; // 8px chunky pixel grid

        // Flat banded retro sky
        g.setColor(skyMain);
        g.fillRect(0, 0, width, horizonY);
        g.setColor(skyBand);
        g.fillRect(0, horizonY - 48, width, 48);

        // Stepped pixel clouds / embers / stars in sky
        g.setColor(stage == 1 ? new Color(232, 244, 252) : (stage == 2 ? new Color(248, 184, 56) : new Color(216, 192, 255)));
        for (int i = 0; i < 6; i++) {
            int cx = 64 + i * 156;
            int cy = 58 + (i % 3) * 20;
            if (stage == 1) {
                g.fillRect(cx, cy, 48, 12);
                g.fillRect(cx + 12, cy - 8, 24, 8);
            } else {
                g.fillRect(cx, cy, px, px);
                g.fillRect(cx + 40, cy + 16, 4, 4);
            }
        }

        // Chunky pixel-stepped trees (Stage 1) or mountains/spires (Stage 2 & 3)
        for (int x = 0; x < width; x += 64) {
            if (stage == 1) {
                int treeH = 40 + ((x * 5) % 24);
                g.setColor(terrainDark);
                g.fillRect(x + 24, horizonY - 16, 16, 16);
                g.fillRect(x + 8, horizonY - treeH, 48, treeH - 12);
                g.setColor(terrainMid);
                g.fillRect(x + 12, horizonY - treeH - 8, 40, 16);
                g.fillRect(x + 20, horizonY - treeH - 16, 24, 8);
            } else {
                int peakH = 48 + ((x * 7) % 32);
                g.setColor(terrainDark);
                g.fillRect(x + 4, horizonY - peakH + 24, 56, peakH - 24);
                g.setColor(terrainMid);
                g.fillRect(x + 14, horizonY - peakH + 12, 36, 16);
                g.fillRect(x + 24, horizonY - peakH, 16, 12);
            }
        }

        // Flat pixelated ground plane + blocky retro tile pattern
        g.setColor(groundMain);
        g.fillRect(0, horizonY, width, height - horizonY);

        g.setColor(groundTile);
        for (int gx = 0; gx < width; gx += 32) {
            for (int gy = horizonY + 8; gy < height; gy += 24) {
                if (((gx / 32) + (gy / 24)) % 2 == 0) {
                    g.fillRect(gx, gy, 24, 8);
                }
            }
        }

        // Thick pixel horizon line
        g.setColor(padBorder);
        g.fillRect(0, horizonY - 4, width, 4);

        // Stepped 8-bit pixel battle pads (left player, right enemy)
        drawPixelPlatform(g, 110, horizonY + 42, 190, 44, padFill, padBorder);
        drawPixelPlatform(g, width - 300, horizonY + 18, 200, 48, padFill, padBorder);
    }

    private static void drawPixelPlatform(
            Graphics2D g, int x, int y, int w, int h, Color fill, Color border) {
        g.setColor(border);
        g.fillRect(x + 16, y, w - 32, h);
        g.fillRect(x + 6, y + 6, w - 12, h - 12);
        g.fillRect(x, y + 12, w, h - 24);

        g.setColor(fill);
        g.fillRect(x + 18, y + 4, w - 36, h - 8);
        g.fillRect(x + 10, y + 10, w - 20, h - 20);
        g.fillRect(x + 4, y + 14, w - 8, h - 28);
    }

    /**
     * Returns an accent color matching an {@link Element}.
     *
     * @param element elemental affinity
     * @return element theme color
     */
    public static Color getElementColor(Element element) {
        if (element == null) {
            return new Color(170, 175, 195);
        }
        return switch (element) {
            case FIRE -> new Color(255, 102, 51);
            case WATER -> new Color(56, 178, 255);
            case GRASS -> new Color(76, 209, 106);
            case NEUTRAL -> new Color(184, 148, 255);
        };
    }

    private static BufferedImage buildSculptedSprite(String name, int size, int frame) {
        Map<Character, Color> p = new HashMap<>();
        p.put('.', new Color(0, 0, 0, 0));
        p.put('K', new Color(18, 16, 26)); // Crisp dark pixel outline
        p.put('W', new Color(255, 252, 244));

        String[] grid = switch (name) {
            case "ignis" -> buildIgnisGrid(p, frame);
            case "aqua" -> buildAquaGrid(p, frame);
            case "terra" -> buildTerraGrid(p, frame);
            case "forest slime" -> buildForestSlimeGrid(p, frame);
            case "thorn beast" -> buildThornBeastGrid(p, frame);
            case "ancient treant" -> buildAncientTreantGrid(p, frame);
            case "fire bat" -> buildFireBatGrid(p, frame);
            case "lava golem" -> buildLavaGolemGrid(p, frame);
            case "inferno dragon" -> buildInfernoDragonGrid(p, frame);
            case "shadow wolf" -> buildShadowWolfGrid(p, frame);
            case "dark knight" -> buildDarkKnightGrid(p, frame);
            default -> buildAbyssKingGrid(p, frame);
        };

        int h = grid.length;
        int w = grid[0].length();
        BufferedImage raw = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            String row = grid[y];
            for (int x = 0; x < w; x++) {
                char c = x < row.length() ? row.charAt(x) : '.';
                Color col = p.getOrDefault(c, p.get('.'));
                raw.setRGB(x, y, col.getRGB());
            }
        }

        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(raw, 0, 0, size, size, null);
        g.dispose();
        return scaled;
    }

    /** IGNIS (24x24): Horned Flame Drake with shaded scales, fiery crest & blazing tail. */
    private static String[] buildIgnisGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(138, 24, 28));
        p.put('R', new Color(216, 50, 36));
        p.put('O', new Color(255, 134, 34));
        p.put('Y', new Color(255, 220, 88));
        p.put('C', new Color(242, 224, 186));
        if (f == 0) {
            return new String[]{
                    "....K...........K.......",
                    "...KCK...KOY...KCK......",
                    "...KCK..KOOYK.KCK.......",
                    "....KRKKRRRRKKRK........",
                    "....KRRRRRRRRRRK........",
                    "...KRRRRWKRWKRRRK.......",
                    "...KRRRRRRRRRRRRRK......",
                    "....KRRROYYYYORRK.......",
                    "..KY.KDRROOOORRDK.......",
                    ".KOYK.KDRRRRRRRK........",
                    ".KOY.KDRRYYYYRRRK.......",
                    "KOYYKDRRYYYYYYRRDK......",
                    ".KORKDRRYYOOYYRRDKW.....",
                    "..KDKDRRYYYYYYRRDK......",
                    "...KKDRRROOOORRDK.......",
                    "....KDRRRRRRRRRDK.......",
                    "....KDRRKK..KKRDK.......",
                    "....KDRK......KRDK......",
                    "....KDRK......KRDK......",
                    "...KCCCK......KCCCK.....",
                    "...KKKKK......KKKKK.....",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "..........Y.............",
                "...KCK...KOY...KCK......",
                "...KCK..KOOYK.KCK.......",
                "....KRKKRRRRKKRK........",
                "....KRRRRRRRRRRK........",
                "...KRRRRWKRWKRRRK.......",
                "...KRRRRRRRRRRRRRK......",
                "....KRRROYYYYORRK.......",
                ".KY..KDRROOOORRDK.......",
                "KOYK..KDRRRRRRRK........",
                "KOYK.KDRRYYYYRRRK.......",
                ".KOYKDRRYYYYYYRRDK......",
                ".KORKDRRYYOOYYRRDKW.....",
                "..KDKDRRYYYYYYRRDK......",
                "...KKDRRROOOORRDK.......",
                "....KDRRRRRRRRRDK.......",
                "....KDRRKK..KKRDK.......",
                "....KDRK......KRDK......",
                "....KDRK......KRDK......",
                "...KCCCK......KCCCK.....",
                "...KKKKK......KKKKK.....",
                "........................",
                "........................",
                "........................"
        };
    }

    /** AQUA (24x24): Sleek Sea-Serpent Guardian with fin ears, forehead pearl & curling wave tail. */
    private static String[] buildAquaGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(22, 68, 148));
        p.put('B', new Color(46, 138, 228));
        p.put('C', new Color(96, 214, 255));
        p.put('L', new Color(204, 246, 255));
        p.put('G', new Color(255, 228, 114));
        if (f == 0) {
            return new String[]{
                    "........KKKKKK..........",
                    "......KKCCCCCCKK........",
                    "....KKCCBBBBBBCCKK......",
                    "...KCBBBBGGGGGBBBBCK....",
                    "..KCBLLBBBBBBBBLLBBCK...",
                    "..KCBWKBWBBBBBWKBWCK....",
                    "...KCBBBBBBBBBBBBBCK....",
                    "....KDBBCCCCCCBBBDK.....",
                    "....KDBBLLLLLLBBBDK.....",
                    "..KK.KDBBLLCCLLBBDK.KK..",
                    ".KCKKDBBBLLCCLLBBBDKKCK.",
                    ".KCKKDBBBLLLLLLBBBDKKCK.",
                    "KCCK.KDBBBBBBBBBBDK.KCCK",
                    "KCK..KDBBBCCCCBBBDK..KK.",
                    "KBK..KDBBCCCCCCBBDK.....",
                    ".KDK.KDBBBBBBBBBBDK.....",
                    "..KDK.KDBBKKKKBBDK......",
                    "...KK.KDBK....KBDK......",
                    "......KDBK....KBDK......",
                    ".....KCCCK....KCCCK.....",
                    ".....KKKKK....KKKKK.....",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                "........KKKKKK..........",
                "......KKCCCCCCKK........",
                "....KKCCBBBBBBCCKK......",
                "...KCBBBBGGGGGBBBBCK....",
                "..KCBLLBBBBBBBBLLBBCK...",
                "..KCBWKBWBBBBBWKBWCK....",
                "...KCBBBBBBBBBBBBBCK....",
                "....KDBBCCCCCCBBBDK.....",
                ".KK..KDBBLLLLLLBBBDK....",
                "KCCKKDBBBLLCCLLBBBDKK...",
                "KCK.KDBBBLLCCLLBBBDKCK..",
                ".KDK.KDBBBBBBBBBBDKKCK..",
                "..KDK.KDBBBCCCCBBBDK.K..",
                "...KK.KDBBCCCCCCBBDK....",
                "......KDBBBBBBBBBBDK....",
                "......KDBBKKKKBBDK......",
                "......KDBK....KBDK......",
                "......KDBK....KBDK......",
                ".....KCCCK....KCCCK.....",
                ".....KKKKK....KKKKK.....",
                "........................",
                "........................",
                "........................"
        };
    }

    /** TERRA (24x24): Mossy Forest Titan with rounded leaf crown, bark armor & emerald rune core. */
    private static String[] buildTerraGrid(Map<Character, Color> p, int f) {
        p.put('T', new Color(112, 74, 44));
        p.put('B', new Color(66, 42, 24));
        p.put('D', new Color(34, 108, 52));
        p.put('G', new Color(76, 194, 88));
        p.put('L', new Color(162, 242, 118));
        p.put('Y', new Color(255, 222, 88));
        if (f == 0) {
            return new String[]{
                    ".......KKKKKKKK.........",
                    ".....KKLLLLLLLLKK.......",
                    "....KLGGGGGGGGGGGK......",
                    "...KLGGGGGGGGGGGGDK.....",
                    "...KGGTTTTTTTTTTGGK.....",
                    "...KGTYYKTTTTKYYTGK.....",
                    "..KKGTTTTBBBBTTTTGKK....",
                    ".KGGKTTTTTTTTTTTTKGGK...",
                    "KLLGKDDDDGGGGDDDDKGLLK..",
                    "KGGGKTTTDGGGGDTTTKGGGK..",
                    "KDDGKTTTDGLLGDTTTKGGDK..",
                    ".KKBKTTTDGGGGDTTTKBKK...",
                    ".KTBKTTTDDDDDDTTTKBKTK..",
                    ".KTBKTTTTTTTTTTTTKBKTK..",
                    ".KBBKBBBBBBBBBBBBKBBKK..",
                    "..KK..KTTTKKTTTK..KK....",
                    "......KTTK..KTTK........",
                    "......KTTK..KTTK........",
                    "......KBBK..KBBK........",
                    ".....KBBBBKKBBBBK.......",
                    ".....KKKKKKKKKKKK.......",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                ".......KKKKKKKK.........",
                ".....KKLLLLLLLLKK.......",
                "....KLGGGGGGGGGGGK......",
                "...KLGGGGGGGGGGGGDK.....",
                "...KGGTTTTTTTTTTGGK.....",
                "...KGTYYKTTTTKYYTGK.....",
                "..KKGTTTTBBBBTTTTGKK....",
                ".KGGKTTTTTTTTTTTTKGGK...",
                "KLLGKDDDDGGGGDDDDKGLLK..",
                "KGGGKTTTDGLLGDTTTKGGGK..",
                "KDDGKTTTDGLLGDTTTKGGDK..",
                ".KKBKTTTDDDDDDTTTKBKK...",
                ".KTBKTTTTTTTTTTTTKBKTK..",
                ".KTBKBBBBBBBBBBBBKBKTK..",
                ".KBBK..KTTTKKTTTK.BBKK..",
                "..KK...KTTK..KTTK.......",
                ".......KTTK..KTTK.......",
                ".......KBBK..KBBK.......",
                "......KBBBBKKBBBBK......",
                "......KKKKKKKKKKKK......",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 1 Wave 1: Forest Slime — Organic glossy dome with leaf sprout & cute highlights. */
    private static String[] buildForestSlimeGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(28, 122, 56));
        p.put('G', new Color(72, 206, 98));
        p.put('L', new Color(164, 248, 148));
        if (f == 0) {
            return new String[]{
                    "........................",
                    "...........KK...........",
                    ".........KKLLKK.........",
                    "........KLGGGGLK........",
                    "..........KGGK..........",
                    "..........KDDK..........",
                    "........KKKKKKKK........",
                    "......KKLLLLLLLLKK......",
                    ".....KLGGGGGGGGGGGK.....",
                    "....KLGGWGGGGGGGGGGK....",
                    "...KLGGWWGGGGGGGGGGDK...",
                    "...KGGGGGGGGGGGGGGGGK...",
                    "..KGGGGKKGGGGGGKKGGGGK..",
                    "..KGGGGWKGGGGGGWKGGGGK..",
                    "..KGGGGKKGGGGGGKKGGGGK..",
                    "..KGGGGGGGGGGGGGGGGGDK..",
                    "..KDGGGGGGGGGGGGGGGGDK..",
                    "..KDDDDDDDDDDDDDDDDDDK..",
                    "...KKKKKKKKKKKKKKKKKK...",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                "........................",
                "...........KK...........",
                ".........KKLLKK.........",
                "........KLGGGGLK........",
                "..........KDDK..........",
                ".......KKKKKKKKKK.......",
                ".....KKLLLLLLLLLLKK.....",
                "....KLGGGGGGGGGGGGGK....",
                "...KLGGWGGGGGGGGGGGGK...",
                "..KLGGWWGGGGGGGGGGGGDK..",
                "..KGGGGGGGGGGGGGGGGGGK..",
                ".KGGGGKKGGGGGGGGKKGGGGK.",
                ".KGGGGWKGGGGGGGGWKGGGGK.",
                ".KGGGGKKGGGGGGGGKKGGGGK.",
                ".KGGGGGGGGGGGGGGGGGGGDK.",
                ".KDDDDDDDDDDDDDDDDDDDDK.",
                "..KKKKKKKKKKKKKKKKKKKK..",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 1 Wave 2: Thorn Beast — Crouched spiked briar hound with thorns & crimson eyes. */
    private static String[] buildThornBeastGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(36, 108, 52));
        p.put('G', new Color(68, 166, 78));
        p.put('T', new Color(108, 68, 38));
        p.put('Y', new Color(242, 206, 82));
        p.put('R', new Color(238, 58, 66));
        int s = f == 1 ? 1 : 0;
        String pad = s == 1 ? "." : "";
        return new String[]{
                "........................",
                "........K...K...K.......",
                ".......KYK.KYK.KYK......",
                "....KK.KGK.KGK.KGK......",
                "...KGGKKGKKGGGKKGK......",
                "..KGGGGGGGGGGGGGGGK.....",
                ".KGGDRGGGGGGGGGGGGGK....",
                "KGGGDRGGGGGGGGGGGGGDK...",
                "KTTTGGGGGGGGGGGGGGGGDK..",
                ".KWWKGGGGTTTTTTTTGGGDKK.",
                "..KKKDDDTTTTTTTTTTDDKK..",
                "....KTTK.KTTTTTTK.KTTK..",
                "....KTTK.KTTKKTTK.KTTK..",
                "....KDDK.KDDK.KDDKKDDK..",
                "....KYYK.KYYK.KYYKKYYK..",
                "....KKKK.KKKK.KKKKKKKK..",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 1 Boss: Ancient Treant — Gnarled oak trunk, reaching branch claws & leafy crown. */
    private static String[] buildAncientTreantGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(62, 38, 22));
        p.put('T', new Color(108, 68, 40));
        p.put('M', new Color(32, 114, 52));
        p.put('G', new Color(76, 186, 82));
        p.put('L', new Color(152, 232, 108));
        p.put('O', new Color(255, 174, 48));
        if (f == 0) {
            return new String[]{
                    ".....KKKKKKKKKKKK.......",
                    "...KKLLLLLLLLLLLLKK.....",
                    "..KLGGGGGGGGGGGGGGGK....",
                    ".KMGTTTTTTTTTTTTTTGMK...",
                    ".KMGGTTTTTTTTTTTTGGMK...",
                    "..KKTTTTTTTTTTTTTTKK....",
                    "....KTTTKKKKKKTTTK......",
                    ".KK.KTTKOOKKOOKTTK.KK...",
                    "KTTKKTTKKKKKKKKTTKKTTK..",
                    "KTKTTTTTKKKKKKTTTTTKTK..",
                    "KDK.KTTTKOOKKKTTTK.KDK..",
                    "KK..KTTTTTTTTTTTTK..KK..",
                    "....KTTTDDDDDDTTTK......",
                    "....KTTTDDDDDDTTTK......",
                    "...KTTTTDDDDDDTTTTK.....",
                    "..KTTTTKKTTTTKKTTTTK....",
                    ".KDDDDK..KDDK..KDDDDK...",
                    ".KKKKK...KKKK...KKKKK...",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "......KKKKKKKKKKKK......",
                "....KKLLLLLLLLLLLLKK....",
                "...KLGGGGGGGGGGGGGGGK...",
                "..KMGTTTTTTTTTTTTTTGMK..",
                "..KMGGTTTTTTTTTTTTGGMK..",
                "...KKTTTTTTTTTTTTTTKK...",
                "....KTTTKKKKKKTTTK......",
                "KK..KTTKOOKKOOKTTK..KK..",
                "KTTKKTTKKKKKKKKTTKKTTK..",
                "KTK.TTTTKKKKKKTTTT.KTK..",
                "KK..KTTTKOOKKKTTTK..KK..",
                "....KTTTTTTTTTTTTK......",
                "....KTTTDDDDDDTTTK......",
                "....KTTTDDDDDDTTTK......",
                "...KTTTTDDDDDDTTTTK.....",
                "..KTTTTKKTTTTKKTTTTK....",
                ".KDDDDK..KDDK..KDDDDK...",
                ".KKKKK...KKKK...KKKKK...",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 2 Wave 1: Fire Bat — Curved scalloped flame wings & ember tail. */
    private static String[] buildFireBatGrid(Map<Character, Color> p, int f) {
        p.put('P', new Color(112, 24, 46));
        p.put('R', new Color(218, 52, 38));
        p.put('O', new Color(255, 138, 34));
        p.put('Y', new Color(255, 224, 84));
        if (f == 0) {
            return new String[]{
                    "........................",
                    "..KK................KK..",
                    ".KPPKK............KKPPK.",
                    "KPRRPPKK..K..K..KKPPRRPK",
                    "KPRROPPPKKPKKPKKPPPORRPK",
                    "KPRRROPPPPPPPPPPPPRORPPK",
                    ".KPRRRPPPPPRRPPPPPRRRPK.",
                    "..KKPRPKPRRYKRYRPKPRPK..",
                    "....KK.KPRRRRRRRPK.KK...",
                    ".......KPRROOORPPK......",
                    "........KPRRORPPK.......",
                    ".........KKYYKK.........",
                    "..........KYYK..........",
                    "..........KOYK..........",
                    "...........KK...........",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                "........................",
                "..........K..K..........",
                ".........KPKKPK.........",
                ".......KKPPPPPPKK.......",
                ".....KKPPPRRRRPPPKK.....",
                "...KKPPRRPRRYKRYRRPPKK..",
                "..KPRROPPPRRRRRRPPPORPK.",
                ".KPRRPPPKPRROORPPKPPPRPK",
                ".KPPKK..KPRRORPPK..KKPPK",
                "..KK.....KKYYKK.....KK..",
                "..........KYYK..........",
                "..........KOYK..........",
                "...........KK...........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 2 Wave 2: Lava Golem — Craggy obsidian colossus with branching molten magma fissures. */
    private static String[] buildLavaGolemGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(48, 38, 46));
        p.put('M', new Color(92, 72, 76));
        p.put('O', new Color(255, 114, 28));
        p.put('Y', new Color(255, 220, 74));
        if (f == 0) {
            return new String[]{
                    ".......KKKKKKKK.........",
                    "......KMMMMMMMMK........",
                    ".....KMDDOYYOODMK.......",
                    "....KKDDDDDDDDDDKK......",
                    "..KKDDMMMMOOMMMMDDKK....",
                    ".KDDMMDOOOYYOOODMMDDK...",
                    "KDDMMDDMMOOOOOMMMDDMDK..",
                    "KMMDDDDDMMOOMMMDDDDMMK..",
                    "KDDMDDMDDDDODDDDMDMMDDK.",
                    "KDDODDKDMMMODMMDKDOODDK.",
                    ".KKDDK.KDDDDDDDK.KDDKK..",
                    ".......KDDKKKDDK........",
                    "......KDDK...KDDK.......",
                    "......KMMK...KMMK.......",
                    "......KDDK...KDDK.......",
                    ".....KDDDK...KDDDK......",
                    ".....KKKKK...KKKKK......",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                ".......KKKKKKKK.........",
                "......KMMMMMMMMK........",
                ".....KMDDOYYOODMK.......",
                "....KKDDDDDDDDDDKK......",
                "..KKDDMMMMOOMMMMDDKK....",
                ".KDDMMDOOOYYOOODMMDDK...",
                "KDDMMDDMMOOOOOMMMDDMDK..",
                "KMMDDDDDMMOOMMMDDDDMMK..",
                "KDDMDDMDDDDODDDDMDMMDDK.",
                "KDDODDKDMMMODMMDKDOODDK.",
                ".KKDDK.KDDDDDDDK.KDDKK..",
                ".......KDDKKKDDK........",
                "......KDDK...KDDK.......",
                "......KMMK...KMMK.......",
                ".....KDDDK...KDDDK......",
                ".....KKKKK...KKKKK......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 2 Boss: Inferno Dragon — Sweeping wings, horned crown & blazing inferno chest. */
    private static String[] buildInfernoDragonGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(124, 18, 26));
        p.put('R', new Color(218, 44, 34));
        p.put('O', new Color(255, 134, 34));
        p.put('Y', new Color(255, 224, 84));
        if (f == 0) {
            return new String[]{
                    ".K......K......K......K.",
                    "KYK....KYK....KYK....KYK",
                    "KROK..KDDK....KDDK..KORK",
                    "KRROKKDRRKKKKKKRRDKKORRK",
                    "KRRROORRRRRRRRRRRROORRRK",
                    "KDRROORRYYKRRKYYRROORRDK",
                    ".KDRROORRRRRRRRRROORRDK.",
                    ".KDRRRRRROYYYYORRRRRRDK.",
                    "..KKDRRRROOOOOORRRRDKK..",
                    "....KDRRYYYYYYYYRRDK....",
                    "....KDRRYYOOOOYYRRDK....",
                    "....KDRRYYYYYYYYRRDK....",
                    ".....KDRRRRRRRRRRDK.....",
                    ".....KDRRRKKKKRRRDK.....",
                    "....KDRRK......KRRDK....",
                    "....KDDK........KDDK....",
                    "...KYYYK........KYYYK...",
                    "...KKKKK........KKKKK...",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........K......K........",
                ".......KYK....KYK.......",
                ".KK...KDDK....KDDK...KK.",
                "KORK..DRRKKKKKKRRD..KROK",
                "KRROKKDRRRRRRRRRRDKKORRK",
                "KDRROORRYYKRRKYYRROORRDK",
                "KDRROORRRRRRRRRRRROORRDK",
                ".KDRRRRRROYYYYORRRRRRDK.",
                "..KKDRRRROOOOOORRRRDKK..",
                "....KDRRYYYYYYYYRRDK....",
                "....KDRRYYOOOOYYRRDK....",
                "....KDRRYYYYYYYYRRDK....",
                ".....KDRRRRRRRRRRDK.....",
                ".....KDRRRKKKKRRRDK.....",
                "....KDRRK......KRRDK....",
                "....KDDK........KDDK....",
                "...KYYYK........KYYYK...",
                "...KKKKK........KKKKK...",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 3 Wave 1: Shadow Wolf — Sleek phantom direwolf with crimson eyes & twin shadow tails. */
    private static String[] buildShadowWolfGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(36, 30, 56));
        p.put('P', new Color(88, 64, 142));
        p.put('L', new Color(162, 128, 224));
        p.put('R', new Color(255, 58, 96));
        if (f == 0) {
            return new String[]{
                    "........................",
                    "....K...K...............",
                    "...KPK.KPK..............",
                    "...KPPKPPK..........KK..",
                    "..KPPPPPPPK........KLLK.",
                    ".KPPPRKPPPK.......KPLPK.",
                    "KDDPPPPPPPPKKKKKKKPLPK..",
                    "KWWPPPPPPPPPPPPPPPLPK...",
                    ".KKDDDDPPPPPPPPPPDPK....",
                    "...KDDDDPPPPPPPPDDK.....",
                    "....KDDK.KDDDDK.KDDK....",
                    "....KPK..KPKKPK..KPK....",
                    "....KPK..KPKKPK..KPK....",
                    "...KLLK..KLLKKLLKKLLK...",
                    "...KKKK..KKKKKKKKKKKK...",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                "....K...K...............",
                "...KPK.KPK.........KK...",
                "...KPPKPPK........KLLK..",
                "..KPPPPPPPK......KPLPK..",
                ".KPPPRKPPPK......KPLPK..",
                "KDDPPPPPPPPKKKKKKPLPK...",
                "KWWPPPPPPPPPPPPPPPLK....",
                ".KKDDDDPPPPPPPPPPDPK....",
                "...KDDDDPPPPPPPPDDK.....",
                "....KDDK.KDDDDK.KDDK....",
                "....KPK..KPKKPK..KPK....",
                "....KPK..KPKKPK..KPK....",
                "...KLLK..KLLKKLLKKLLK...",
                "...KKKK..KKKKKKKKKKKK...",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 3 Wave 2: Dark Knight — Horned tideplate paladin with kite shield & cyan runeblade. */
    private static String[] buildDarkKnightGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(34, 46, 78));
        p.put('B', new Color(64, 114, 192));
        p.put('S', new Color(192, 206, 228));
        p.put('C', new Color(92, 224, 255));
        int dy = f == 1 ? 1 : 0;
        if (dy == 0) {
            return new String[]{
                    "...................K....",
                    "......K.....K.....KSK...",
                    ".....KSK...KSK....KCK...",
                    ".....KBBKKKBBK....KCK...",
                    "....KBBBBBBBBBK...KCK...",
                    "....KBCCCCCCCBK...KCK...",
                    ".....KBBBBBBBK....KCK...",
                    "...KKKDDDDDDDK....KCK...",
                    "..KBBKDBBSBBDK...KCCCK..",
                    ".KBSSKDBBSBBDK....KSK...",
                    ".KBSSKDBBSBBDK...KBBK...",
                    ".KBBBKDDDDDDDK..KBBK....",
                    "..KBBKBBBBBBBK.KDDK.....",
                    "...KK.KBBKKBBK..KK......",
                    "......KDDKKDDK..........",
                    "......KDDKKDDK..........",
                    ".....KSSSKKSSSK.........",
                    ".....KKKKKKKKKK.........",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                "...................K....",
                "......K.....K.....KSK...",
                ".....KSK...KSK....KCK...",
                ".....KBBKKKBBK....KCK...",
                "....KBBBBBBBBBK...KCK...",
                "....KBCCCCCCCBK...KCK...",
                ".....KBBBBBBBK....KCK...",
                "...KKKDDDDDDDK....KCK...",
                "..KBBKDBBSBBDK...KCCCK..",
                ".KBSSKDBBSBBDK....KSK...",
                ".KBSSKDBBSBBDK...KBBK...",
                ".KBBBKDDDDDDDK..KBBK....",
                "..KBBKBBBBBBBK.KDDK.....",
                "...KK.KBBKKBBK..KK......",
                "......KDDKKDDK..........",
                ".....KSSSKKSSSK.........",
                ".....KKKKKKKKKK.........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }

    /** Stage 3 Final Boss: Abyss King — Crowned Void Monarch with billowing cloak & void greatsword. */
    private static String[] buildAbyssKingGrid(Map<Character, Color> p, int f) {
        p.put('D', new Color(30, 20, 54));
        p.put('P', new Color(102, 42, 168));
        p.put('V', new Color(184, 108, 255));
        p.put('G', new Color(255, 208, 72));
        p.put('R', new Color(255, 54, 98));
        if (f == 0) {
            return new String[]{
                    ".......K...K...K.....K..",
                    "......KGK.KGK.KGK...KVK.",
                    "......KGGGGGGGGGK...KRK.",
                    ".......KDDDDDDDK....KRK.",
                    "......KDDPRRPRDDK...KRK.",
                    "......KDDDDDDDDDK...KRK.",
                    "..KKKKVVDDDDDDDDVVKKKRK.",
                    ".KVVPPDDDDDDDDDDPPVVKRK.",
                    "KVPDDDDDDDRWRDDDDDDPKRK.",
                    "KVPDDDDDDDRRRDDDDDDPKVK.",
                    ".KKPDDDDDDDDDDDDDPPKGGK.",
                    "..KPDDDDDDDDDDDDDDPKVK..",
                    "..KPDDDDDDDDDDDDDDPK....",
                    "...KPDDDDPPPPDDDDPK.....",
                    "...KPPDDP....PDDPPK.....",
                    "....KPPK......KPPK......",
                    ".....KK........KK.......",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................",
                    "........................"
            };
        }
        return new String[]{
                "........................",
                ".......K...K...K.....K..",
                "......KGK.KGK.KGK...KVK.",
                "......KGGGGGGGGGK...KRK.",
                ".......KDDDDDDDK....KRK.",
                "......KDDPRRPRDDK...KRK.",
                "..KKKKVVDDDDDDDDVVKKKRK.",
                ".KVVPPDDDDDDDDDDPPVVKRK.",
                "KVPDDDDDDDRWRDDDDDDPKRK.",
                "KVPDDDDDDDRRRDDDDDDPKVK.",
                ".KKPDDDDDDDDDDDDDPPKGGK.",
                "..KPDDDDDDDDDDDDDDPKVK..",
                "..KPDDDDDDDDDDDDDDPK....",
                "...KPDDDDPPPPDDDDPK.....",
                "...KPPDDP....PDDPPK.....",
                "....KPPK......KPPK......",
                ".....KK........KK.......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
    }
}
