/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

final class SelectionAudience {
    private static final BufferedImage SHEET = ArtAssets.load("selection-audience.png");
    private static final Map<String, BufferedImage> SCALED = new LinkedHashMap<String, BufferedImage>(32, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> entry) {
            return this.size() > 96;
        }
    };

    private SelectionAudience() {
    }

    static void paint(Graphics2D graphics2D, int n, boolean bl, int n2, int n3, int n4, int n5, float f) {
        if (SHEET == null || n4 <= 0 || n5 <= 0) {
            return;
        }
        int n6 = SHEET.getWidth() / 4;
        int n7 = SHEET.getHeight() / 2;
        int n8 = Math.floorMod(n, 4) * n6;
        int n9 = bl ? n7 : 0;
        boolean bl2 = Math.floorMod(n, 8) >= 4;
        String string = bl2 + ":" + n8 + ":" + n9 + ":" + n4 + ":" + n5 + ":" + f;
        BufferedImage bufferedImage = SCALED.get(string);
        if (bufferedImage == null) {
            bufferedImage = new BufferedImage(n4, n5, 3);
            Graphics2D graphics2D2 = bufferedImage.createGraphics();
            graphics2D2.setComposite(AlphaComposite.SrcOver.derive(f));
            graphics2D2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics2D2.drawImage(SHEET, bl2 ? n4 : 0, 0, bl2 ? 0 : n4, n5, n8, n9, n8 + n6, n9 + n7, null);
            graphics2D2.dispose();
            SCALED.put(string, bufferedImage);
        }
        graphics2D.drawImage((Image)bufferedImage, n2, n3, null);
    }
}

