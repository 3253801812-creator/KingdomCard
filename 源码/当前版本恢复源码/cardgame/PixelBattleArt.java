/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.BattlePortraitArt;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

final class PixelBattleArt {
    private static final Map<String, BufferedImage> IMAGES = new HashMap<String, BufferedImage>();

    PixelBattleArt() {
    }

    private static String heroId(String string) {
        switch (string) {
            case "\u5bcc\u5546": {
                return "magnate";
            }
            case "\u9a91\u58eb": {
                return "knight";
            }
            case "\u4e5e\u4e10": {
                return "beggar";
            }
            case "\u9886\u5934\u7f8a": {
                return "bellwether";
            }
            case "\u5927\u796d\u53f8": {
                return "high-priest";
            }
        }
        return "knight";
    }

    static BufferedImage portrait(String string, boolean bl) {
        String string2 = "portraits/" + (bl ? PixelBattleArt.heroId(string) : BattlePortraitArt.enemyAsset(string));
        if (!IMAGES.containsKey(string2)) {
            IMAGES.put(string2, ArtAssets.load(string2 + ".png"));
        }
        return IMAGES.get(string2);
    }

    static void paint(Object object, Graphics2D graphics2D) {
    }
}

