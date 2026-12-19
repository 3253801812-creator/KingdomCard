/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.Potion;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

final class PotionArt {
    private static final Map<String, BufferedImage> TEXTURES = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> FALLBACK = new HashMap<String, BufferedImage>();

    private PotionArt() {
    }

    static synchronized BufferedImage texture(Potion potion) {
        if (potion == null) {
            return null;
        }
        if (!TEXTURES.containsKey(potion.id)) {
            TEXTURES.put(potion.id, ArtAssets.load("potions/" + potion.id + ".png"));
        }
        return TEXTURES.get(potion.id);
    }

    static synchronized BufferedImage image(Potion potion, int n) {
        String string;
        BufferedImage bufferedImage;
        if (potion == null || n <= 0) {
            return null;
        }
        BufferedImage bufferedImage2 = PotionArt.texture(potion);
        if (bufferedImage2 == null && (bufferedImage2 = FALLBACK.get(potion.id)) == null) {
            bufferedImage2 = PotionArt.fallback(potion);
            FALLBACK.put(potion.id, bufferedImage2);
        }
        if ((bufferedImage = SCALED.get(string = potion.id + ":" + n)) == null) {
            bufferedImage = new BufferedImage(n, n, 2);
            Graphics2D graphics2D = bufferedImage.createGraphics();
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics2D.drawImage(bufferedImage2, 0, 0, n, n, null);
            graphics2D.dispose();
            SCALED.put(string, bufferedImage);
        }
        return bufferedImage;
    }

    static ImageIcon icon(Potion potion, int n) {
        BufferedImage bufferedImage = PotionArt.image(potion, n);
        return bufferedImage == null ? null : new ImageIcon(bufferedImage);
    }

    private static BufferedImage fallback(Potion potion) {
        Color color;
        BufferedImage bufferedImage = new BufferedImage(128, 128, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        switch (potion.kind) {
            case HEAL: {
                color = new Color(14177378);
                break;
            }
            case BLOCK: {
                color = new Color(6658763);
                break;
            }
            case DRAW: {
                color = new Color(8237997);
                break;
            }
            case POISON: {
                color = new Color(8236635);
                break;
            }
            case STRENGTH: {
                color = new Color(0xD9944D);
                break;
            }
            default: {
                color = new Color(10521806);
            }
        }
        Path2D.Double double_ = new Path2D.Double();
        ((Path2D)double_).moveTo(47.0, 31.0);
        ((Path2D)double_).lineTo(81.0, 31.0);
        ((Path2D)double_).lineTo(81.0, 47.0);
        ((Path2D)double_).curveTo(101.0, 59.0, 104.0, 89.0, 91.0, 108.0);
        ((Path2D)double_).curveTo(79.0, 120.0, 49.0, 120.0, 37.0, 108.0);
        ((Path2D)double_).curveTo(24.0, 89.0, 27.0, 59.0, 47.0, 47.0);
        double_.closePath();
        graphics2D.setColor(new Color(164, 203, 213, 90));
        graphics2D.fill(double_);
        graphics2D.setClip(double_);
        graphics2D.setColor(color);
        graphics2D.fillRect(25, 64, 80, 60);
        graphics2D.setColor(new Color(255, 255, 255, 75));
        graphics2D.fillOval(37, 57, 54, 14);
        graphics2D.setClip(null);
        graphics2D.setColor(new Color(9681858));
        graphics2D.setStroke(new BasicStroke(5.0f));
        graphics2D.draw(double_);
        graphics2D.setColor(new Color(255, 255, 255, 115));
        graphics2D.setStroke(new BasicStroke(4.0f));
        graphics2D.drawLine(40, 60, 36, 83);
        graphics2D.setColor(new Color(7885113));
        graphics2D.fillRoundRect(43, 16, 42, 18, 6, 6);
        graphics2D.setColor(new Color(14134638));
        graphics2D.fillRoundRect(46, 13, 36, 7, 4, 4);
        graphics2D.dispose();
        return bufferedImage;
    }
}

