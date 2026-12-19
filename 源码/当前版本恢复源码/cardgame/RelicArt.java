/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.Relic;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

final class RelicArt {
    private static final int MASTER_SIZE = 160;
    private static final Map<Relic, BufferedImage> MASTERS = new HashMap<Relic, BufferedImage>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();

    private RelicArt() {
    }

    static BufferedImage image(Relic relic, int n) {
        BufferedImage bufferedImage;
        if (relic == null || n <= 0) {
            return null;
        }
        String string = relic.id + ":" + n;
        BufferedImage bufferedImage2 = SCALED.get(string);
        if (bufferedImage2 != null) {
            return bufferedImage2;
        }
        BufferedImage bufferedImage3 = MASTERS.get((Object)relic);
        if (bufferedImage3 == null) {
            bufferedImage = ArtAssets.load("relics/" + relic.id + ".png");
            if (bufferedImage == null) {
                return null;
            }
            bufferedImage3 = RelicArt.scale(bufferedImage, 160);
            MASTERS.put(relic, bufferedImage3);
        }
        bufferedImage = n == 160 ? bufferedImage3 : RelicArt.scale(bufferedImage3, n);
        SCALED.put(string, bufferedImage);
        return bufferedImage;
    }

    private static BufferedImage scale(BufferedImage bufferedImage, int n) {
        BufferedImage bufferedImage2 = new BufferedImage(n, n, 2);
        Graphics2D graphics2D = bufferedImage2.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2D.drawImage(bufferedImage, 0, 0, n, n, null);
        graphics2D.dispose();
        return bufferedImage2;
    }
}

