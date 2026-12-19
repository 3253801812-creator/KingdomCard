/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.PixelHeroArt;
import java.awt.Graphics2D;

final class SelectionSizeArt {
    SelectionSizeArt() {
    }

    static void paint(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        int n5 = (int)Math.round((double)n4 * 0.64);
        PixelHeroArt.paintGrounded(graphics2D, string, n, n2 + n4 - n5, n3, n5);
    }
}

