/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.PixelHeroArt;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

final class BattlePortraitArt {
    private static final Map<String, BufferedImage> SOURCES = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> GHOSTS = new HashMap<String, BufferedImage>();

    private BattlePortraitArt() {
    }

    static String enemyAsset(String string) {
        if ("\u6e38\u8361\u8005".equals(string)) {
            return "wanderer";
        }
        if ("\u62fe\u8352\u8005".equals(string)) {
            return "scavenger";
        }
        if ("\u6bd2\u86db".equals(string)) {
            return "venom-spider";
        }
        if ("\u94c1\u536b".equals(string)) {
            return "iron-guard";
        }
        if ("\u6df1\u6e0a\u4e4b\u4e3b".equals(string)) {
            return "abyss-lord";
        }
        if ("\u57ce\u5916\u6d41\u5bc7".equals(string)) {
            return "outlaw";
        }
        if ("\u9965\u997f\u91ce\u72ac".equals(string)) {
            return "hound";
        }
        if ("\u8150\u56ca\u866b".equals(string)) {
            return "carrion_bug";
        }
        if ("\u6301\u76fe\u9003\u5175".equals(string)) {
            return "deserter";
        }
        if ("\u7f1a\u5492\u4fe1\u5f92".equals(string)) {
            return "cultist";
        }
        if ("\u5e9f\u589f\u5f29\u624b".equals(string)) {
            return "crossbowman";
        }
        if ("\u94c1\u7532\u5904\u5211\u8005".equals(string)) {
            return "executioner";
        }
        if ("\u75ab\u75c5\u533b\u5e08".equals(string)) {
            return "plague_doctor";
        }
        if ("\u9965\u997f\u517d\u738b".equals(string)) {
            return "beast_king";
        }
        return null;
    }

    static synchronized BufferedImage portrait(String string, boolean bl) {
        String string2 = (bl ? "hero:" : "enemy:") + string;
        BufferedImage bufferedImage = SOURCES.get(string2);
        if (bufferedImage != null) {
            return bufferedImage;
        }
        if (bl) {
            BufferedImage bufferedImage2 = PixelHeroArt.sprite(string);
            int n = 190;
            int n2 = 35;
            int n3 = 180;
            if ("\u9a91\u58eb".equals(string)) {
                n = 205;
                n2 = 45;
                n3 = 185;
            } else if ("\u4e5e\u4e10".equals(string)) {
                n = 190;
                n2 = 15;
                n3 = 185;
            } else if ("\u9886\u5934\u7f8a".equals(string)) {
                n = 205;
                n2 = 20;
            } else if ("\u5927\u796d\u53f8".equals(string)) {
                n = 200;
                n2 = 35;
            }
            bufferedImage = bufferedImage2.getWidth() == 512 && bufferedImage2.getHeight() == 768 ? bufferedImage2.getSubimage(n, n2, n3, n3) : bufferedImage2.getSubimage(0, 0, bufferedImage2.getWidth(), Math.max(1, bufferedImage2.getHeight() / 3));
        } else {
            String string3 = BattlePortraitArt.enemyAsset(string);
            if (string3 != null) {
                bufferedImage = ArtAssets.load("enemies/" + string3 + ".png");
            }
        }
        if (bufferedImage != null) {
            SOURCES.put(string2, bufferedImage);
        }
        return bufferedImage;
    }

    static void paint(Graphics2D graphics2D, String string, boolean bl, int n, int n2, int n3) {
        BufferedImage bufferedImage = BattlePortraitArt.portrait(string, bl);
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.roundVGradient(graphics2D2, n, n2, n3, n3, 6, new Color(3420459), new Color(1514272));
        if (bufferedImage != null) {
            String string2 = (bl ? "h:" : "e:") + string + ":" + n3;
            BufferedImage bufferedImage2 = SCALED.get(string2);
            if (bufferedImage2 == null) {
                bufferedImage2 = bufferedImage;
                while (bufferedImage2.getWidth() / 2 >= n3 && bufferedImage2.getHeight() / 2 >= n3) {
                    bufferedImage2 = BattlePortraitArt.resize(bufferedImage2, bufferedImage2.getWidth() / 2, bufferedImage2.getHeight() / 2);
                }
                bufferedImage2 = BattlePortraitArt.resize(bufferedImage2, n3, n3);
                SCALED.put(string2, bufferedImage2);
            }
            graphics2D2.setClip(Theme.pixelBox(n + 1, n2 + 1, n3 - 2, n3 - 2));
            graphics2D2.drawImage((Image)bufferedImage2, n, n2, null);
            graphics2D2.setClip(null);
        }
        Theme.roundOutline(graphics2D2, n, n2, n3, n3, 6, Theme.alpha(Theme.BORDER, 200), 1.0f);
        graphics2D2.dispose();
    }

    private static BufferedImage resize(BufferedImage bufferedImage, int n, int n2) {
        BufferedImage bufferedImage2 = new BufferedImage(n, n2, 2);
        Graphics2D graphics2D = bufferedImage2.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2D.drawImage(bufferedImage, 0, 0, n, n2, null);
        graphics2D.dispose();
        return bufferedImage2;
    }

    static void paintGhost(Graphics2D graphics2D, String string, boolean bl, int n, int n2, int n3) {
        String string2 = (bl ? "h:" : "e:") + string + ":" + n3;
        BufferedImage bufferedImage = GHOSTS.get(string2);
        if (bufferedImage == null) {
            BufferedImage bufferedImage2 = BattlePortraitArt.portrait(string, bl);
            if (bufferedImage2 == null) {
                return;
            }
            bufferedImage = BattlePortraitArt.resize(bufferedImage2, n3, n3);
            for (int i = 0; i < n3; ++i) {
                for (int j = 0; j < n3; ++j) {
                    int n4 = bufferedImage.getRGB(j, i);
                    int n5 = n4 >>> 24;
                    double d = (double)Math.min(Math.min(j, n3 - 1 - j), Math.min(i, n3 - 1 - i)) / ((double)n3 * 0.19);
                    d = Math.max(0.0, Math.min(1.0, d));
                    d = d * d * (3.0 - 2.0 * d);
                    int n6 = (int)(110.0 + ((double)(n4 >> 16 & 0xFF) * 0.2126 + (double)(n4 >> 8 & 0xFF) * 0.7152 + (double)(n4 & 0xFF) * 0.0722 - 110.0) * 0.55);
                    int n7 = Math.min(255, (int)((double)n6 * 1.06));
                    int n8 = (int)((double)n6 * 0.9);
                    bufferedImage.setRGB(j, i, (int)((double)n5 * d) << 24 | n7 << 16 | n6 << 8 | n8);
                }
            }
            GHOSTS.put(string2, bufferedImage);
        }
        graphics2D.drawImage((Image)bufferedImage, n, n2, null);
    }
}

