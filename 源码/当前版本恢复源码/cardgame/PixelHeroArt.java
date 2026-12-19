/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.CardBook;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

final class PixelHeroArt {
    private static final Map<String, BufferedImage> SPRITES = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> GROUNDED = new HashMap<String, BufferedImage>();

    private PixelHeroArt() {
    }

    static synchronized BufferedImage sprite(String string) {
        BufferedImage bufferedImage = SPRITES.get(string);
        if (bufferedImage == null) {
            bufferedImage = ArtAssets.load("heroes/" + PixelHeroArt.assetName(string) + ".png");
            if (bufferedImage == null) {
                bufferedImage = PixelHeroArt.draw(string);
            }
            SPRITES.put(string, bufferedImage);
        }
        return bufferedImage;
    }

    static void paint(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        int n5;
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        BufferedImage bufferedImage = PixelHeroArt.sprite(string);
        double d = Math.min((double)n3 / (double)bufferedImage.getWidth(), (double)n4 / (double)bufferedImage.getHeight());
        int n6 = Math.max(1, (int)((double)bufferedImage.getWidth() * d));
        String string2 = string + ":" + n6 + "x" + (n5 = Math.max(1, (int)((double)bufferedImage.getHeight() * d)));
        BufferedImage bufferedImage2 = SCALED.get(string2);
        if (bufferedImage2 == null) {
            bufferedImage2 = bufferedImage;
            while (bufferedImage2.getWidth() / 2 >= n6 && bufferedImage2.getHeight() / 2 >= n5) {
                bufferedImage2 = PixelHeroArt.resize(bufferedImage2, bufferedImage2.getWidth() / 2, bufferedImage2.getHeight() / 2);
            }
            if (bufferedImage2.getWidth() != n6 || bufferedImage2.getHeight() != n5) {
                bufferedImage2 = PixelHeroArt.resize(bufferedImage2, n6, n5);
            }
            SCALED.put(string2, bufferedImage2);
        }
        graphics2D2.drawImage((Image)bufferedImage2, n + (n3 - n6) / 2, n2 + (n4 - n5) / 2, null);
        graphics2D2.dispose();
    }

    static void paintGrounded(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        int n5;
        int n6;
        BufferedImage bufferedImage = GROUNDED.get(string);
        if (bufferedImage == null) {
            BufferedImage bufferedImage2 = PixelHeroArt.sprite(string);
            int n7 = bufferedImage2.getWidth();
            n6 = bufferedImage2.getHeight();
            n5 = -1;
            int n8 = -1;
            for (int i = 0; i < bufferedImage2.getHeight(); ++i) {
                for (int j = 0; j < bufferedImage2.getWidth(); ++j) {
                    if (bufferedImage2.getRGB(j, i) >>> 24 <= 48) continue;
                    n7 = Math.min(n7, j);
                    n6 = Math.min(n6, i);
                    n5 = Math.max(n5, j);
                    n8 = Math.max(n8, i);
                }
            }
            bufferedImage = n5 < n7 ? bufferedImage2 : bufferedImage2.getSubimage(n7, n6, n5 - n7 + 1, n8 - n6 + 1);
            GROUNDED.put(string, bufferedImage);
        }
        double d = Math.min((double)n3 / (double)bufferedImage.getWidth(), (double)n4 / (double)bufferedImage.getHeight());
        n6 = Math.max(1, (int)((double)bufferedImage.getWidth() * d));
        String string2 = "ground:" + string + ":" + n6 + "x" + (n5 = Math.max(1, (int)((double)bufferedImage.getHeight() * d)));
        BufferedImage bufferedImage3 = SCALED.get(string2);
        if (bufferedImage3 == null) {
            bufferedImage3 = PixelHeroArt.resize(bufferedImage, n6, n5);
            SCALED.put(string2, bufferedImage3);
        }
        graphics2D.drawImage((Image)bufferedImage3, n + (n3 - n6) / 2, n2 + n4 - n5, null);
    }

    private static BufferedImage resize(BufferedImage bufferedImage, int n, int n2) {
        BufferedImage bufferedImage2 = new BufferedImage(n, n2, 2);
        Graphics2D graphics2D = bufferedImage2.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2D.drawImage(bufferedImage, 0, 0, n, n2, null);
        graphics2D.dispose();
        return bufferedImage2;
    }

    private static String assetName(String string) {
        if ("\u5bcc\u5546".equals(string)) {
            return "magnate";
        }
        if ("\u9a91\u58eb".equals(string)) {
            return "knight";
        }
        if ("\u4e5e\u4e10".equals(string)) {
            return "beggar";
        }
        if ("\u9886\u5934\u7f8a".equals(string)) {
            return "bellwether";
        }
        if ("\u5927\u796d\u53f8".equals(string)) {
            return "high-priest";
        }
        return "unknown";
    }

    private static void p(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        graphics2D.setColor(new Color(n));
        graphics2D.fillRect(n2, n3, n4, n5);
    }

    private static BufferedImage draw(String string) {
        BufferedImage bufferedImage = new BufferedImage(32, 40, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        boolean bl = "\u9a91\u58eb".equals(string);
        boolean bl2 = "\u5bcc\u5546".equals(string);
        boolean bl3 = "\u5927\u796d\u53f8".equals(string);
        boolean bl4 = "\u9886\u5934\u7f8a".equals(string);
        int n = bl ? 7968942 : (bl2 ? 9258338 : (bl3 ? 7099288 : (bl4 ? 4230535 : 8095571)));
        int n2 = 2369080;
        int n3 = 15910555;
        graphics2D.setColor(new Color(10, 15, 24, 110));
        graphics2D.fillRect(6, 37, 23, 2);
        PixelHeroArt.p(graphics2D, n2, 9, 29, 6, 8);
        PixelHeroArt.p(graphics2D, n2, 18, 29, 6, 8);
        PixelHeroArt.p(graphics2D, 6575175, 10, 31, 4, 5);
        PixelHeroArt.p(graphics2D, 6575175, 19, 31, 4, 5);
        PixelHeroArt.p(graphics2D, n2, 7, 20, 20, 12);
        PixelHeroArt.p(graphics2D, n, 8, 21, 18, 10);
        PixelHeroArt.p(graphics2D, n, 6, 25, 22, 6);
        PixelHeroArt.p(graphics2D, n2, 11, 29, 12, 2);
        PixelHeroArt.p(graphics2D, 13938807, 16, 28, 3, 3);
        PixelHeroArt.p(graphics2D, n2, 3, 22, 5, 7);
        PixelHeroArt.p(graphics2D, n3, 4, 23, 4, 5);
        PixelHeroArt.p(graphics2D, n2, 26, 22, 5, 7);
        PixelHeroArt.p(graphics2D, n3, 26, 23, 4, 5);
        PixelHeroArt.p(graphics2D, n2, 8, 7, 18, 15);
        PixelHeroArt.p(graphics2D, n3, 9, 8, 16, 12);
        PixelHeroArt.p(graphics2D, 13077868, 10, 18, 14, 3);
        PixelHeroArt.p(graphics2D, 4076864, 12, 14, 2, 3);
        PixelHeroArt.p(graphics2D, 4076864, 20, 14, 2, 3);
        PixelHeroArt.p(graphics2D, 0xFFFFFF, 12, 14, 1, 1);
        PixelHeroArt.p(graphics2D, 0xFFFFFF, 20, 14, 1, 1);
        PixelHeroArt.p(graphics2D, 8672080, 16, 18, 3, 1);
        if (bl) {
            PixelHeroArt.p(graphics2D, n2, 7, 6, 20, 9);
            PixelHeroArt.p(graphics2D, 11125964, 8, 7, 18, 7);
            PixelHeroArt.p(graphics2D, 14739930, 9, 7, 14, 2);
            PixelHeroArt.p(graphics2D, 5399928, 8, 12, 18, 4);
            PixelHeroArt.p(graphics2D, 0x232B3B, 10, 13, 14, 2);
            PixelHeroArt.p(graphics2D, 13730917, 16, 6, 2, 13);
            PixelHeroArt.p(graphics2D, 11750998, 15, 2, 6, 4);
            PixelHeroArt.p(graphics2D, 14975609, 18, 1, 5, 2);
            PixelHeroArt.p(graphics2D, 12637911, 28, 14, 2, 12);
            PixelHeroArt.p(graphics2D, 0xE6EDDD, 28, 14, 1, 9);
            PixelHeroArt.p(graphics2D, 12952170, 26, 25, 6, 2);
            PixelHeroArt.p(graphics2D, n2, 0, 24, 8, 10);
            PixelHeroArt.p(graphics2D, 6847633, 1, 25, 6, 7);
            PixelHeroArt.p(graphics2D, 14597494, 3, 25, 2, 7);
            PixelHeroArt.p(graphics2D, 12177104, 11, 22, 12, 4);
        } else if (bl2) {
            PixelHeroArt.p(graphics2D, n2, 9, 2, 16, 7);
            PixelHeroArt.p(graphics2D, 6832464, 10, 3, 14, 5);
            PixelHeroArt.p(graphics2D, 14268003, 10, 6, 14, 2);
            PixelHeroArt.p(graphics2D, n2, 6, 8, 23, 3);
            PixelHeroArt.p(graphics2D, 6767431, 12, 18, 5, 2);
            PixelHeroArt.p(graphics2D, 6767431, 18, 18, 5, 2);
            PixelHeroArt.p(graphics2D, 15386231, 14, 22, 6, 3);
            PixelHeroArt.p(graphics2D, 16112023, 17, 22, 2, 7);
            PixelHeroArt.p(graphics2D, n2, 1, 27, 8, 8);
            PixelHeroArt.p(graphics2D, 12028999, 2, 28, 6, 6);
            PixelHeroArt.p(graphics2D, 16045175, 3, 29, 3, 3);
            PixelHeroArt.p(graphics2D, 14724947, 28, 21, 3, 2);
        } else if (bl3) {
            PixelHeroArt.p(graphics2D, n2, 7, 3, 21, 18);
            PixelHeroArt.p(graphics2D, 7099288, 8, 4, 19, 15);
            PixelHeroArt.p(graphics2D, 9139641, 11, 4, 11, 3);
            PixelHeroArt.p(graphics2D, 3288137, 11, 10, 13, 10);
            PixelHeroArt.p(graphics2D, 9757647, 13, 14, 2, 2);
            PixelHeroArt.p(graphics2D, 9757647, 20, 14, 2, 2);
            PixelHeroArt.p(graphics2D, 7823782, 10, 25, 15, 10);
            PixelHeroArt.p(graphics2D, 14140314, 16, 24, 2, 11);
            PixelHeroArt.p(graphics2D, 7888456, 28, 13, 2, 22);
            PixelHeroArt.p(graphics2D, 11047265, 28, 14, 1, 20);
            PixelHeroArt.p(graphics2D, 4340054, 26, 7, 6, 8);
            PixelHeroArt.p(graphics2D, 7916991, 27, 8, 4, 6);
            PixelHeroArt.p(graphics2D, 13301470, 28, 9, 2, 3);
        } else if (bl4) {
            PixelHeroArt.p(graphics2D, n2, 7, 4, 20, 8);
            PixelHeroArt.p(graphics2D, 4423543, 8, 5, 18, 7);
            PixelHeroArt.p(graphics2D, 15127979, 7, 2, 3, 6);
            PixelHeroArt.p(graphics2D, 15127979, 24, 2, 3, 6);
            PixelHeroArt.p(graphics2D, 14020041, 9, 2, 2, 2);
            PixelHeroArt.p(graphics2D, 14020041, 23, 2, 2, 2);
            PixelHeroArt.p(graphics2D, 14996652, 10, 21, 15, 3);
            PixelHeroArt.p(graphics2D, 14996652, 21, 24, 3, 7);
            PixelHeroArt.p(graphics2D, 10339493, 11, 25, 3, 4);
            PixelHeroArt.p(graphics2D, 10321232, 29, 9, 2, 26);
            PixelHeroArt.p(graphics2D, 15186789, 23, 9, 7, 8);
            PixelHeroArt.p(graphics2D, 10251081, 24, 11, 3, 3);
        } else {
            PixelHeroArt.p(graphics2D, n2, 7, 5, 20, 7);
            PixelHeroArt.p(graphics2D, 8095571, 8, 6, 18, 6);
            PixelHeroArt.p(graphics2D, 11580282, 10, 7, 5, 2);
            PixelHeroArt.p(graphics2D, 5331004, 23, 9, 3, 9);
            PixelHeroArt.p(graphics2D, 11643255, 9, 24, 4, 4);
            PixelHeroArt.p(graphics2D, 5332547, 20, 27, 5, 4);
            PixelHeroArt.p(graphics2D, 13878688, 10, 24, 1, 4);
            PixelHeroArt.p(graphics2D, 5718834, 28, 17, 3, 20);
            PixelHeroArt.p(graphics2D, 10586209, 28, 17, 1, 18);
            PixelHeroArt.p(graphics2D, 10720365, 3, 30, 5, 4);
        }
        graphics2D.dispose();
        return bufferedImage;
    }

    static void gallery(Graphics2D graphics2D, int n, int n2, int n3, boolean bl) {
        String[] stringArray = CardBook.heroNames();
        int n4 = n3 + 30;
        int n5 = (n - stringArray.length * n4 + 30) / 2;
        for (int i = 0; i < stringArray.length; ++i) {
            PixelHeroArt.paint(graphics2D, stringArray[i], n5 + i * n4, n2, n3, n3 * 5 / 4);
            if (!bl) continue;
            Theme.textCenter(graphics2D, stringArray[i], n5 + i * n4 + n3 / 2, n2 + n3 * 5 / 4 + 20, Theme.bold(14), new Color(15785914));
        }
    }
}

