/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardView;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

final class CardSprite {
    CardSprite() {
    }

    static BufferedImage make(Card card, String string, float f) {
        int n = 148;
        int n2 = 244;
        CardView cardView = new CardView(card);
        if (string != null) {
            cardView.setBadge(string);
        }
        cardView.setSize(n, n2);
        BufferedImage bufferedImage = new BufferedImage(n, n2, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        Theme.aa(graphics2D);
        cardView.paint(graphics2D);
        graphics2D.dispose();
        if (f > 0.0f) {
            BufferedImage bufferedImage2 = new BufferedImage(n, n2, 2);
            Graphics2D graphics2D2 = bufferedImage2.createGraphics();
            graphics2D2.drawImage((Image)bufferedImage, 0, 0, null);
            graphics2D2.setComposite(AlphaComposite.getInstance(10, f));
            graphics2D2.setColor(new Color(0xFF5252));
            graphics2D2.fillRect(0, 0, n, n2);
            graphics2D2.dispose();
            return bufferedImage2;
        }
        return bufferedImage;
    }
}

