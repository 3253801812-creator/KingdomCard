/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardLibrary;
import cardgame.CardType;
import cardgame.PanelFrame;
import cardgame.PixelCardArt;
import cardgame.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class CardFace {
    private static final Color INK = new Color(15984590);
    private static final Map<FaceKey, BufferedImage> FACES = new LinkedHashMap<FaceKey, BufferedImage>(96, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<FaceKey, BufferedImage> entry) {
            return this.size() > 96;
        }
    };

    private CardFace() {
    }

    static void paint(Graphics2D graphics2D, Card card, int n, int n2, int n3, int n4) {
        if (n3 <= 0 || n4 <= 0) {
            return;
        }
        FaceKey faceKey = new FaceKey(card, n3, n4);
        BufferedImage bufferedImage = FACES.get(faceKey);
        if (bufferedImage == null) {
            bufferedImage = new BufferedImage(n3 + 4, n4 + 4, 3);
            Graphics2D graphics2D2 = bufferedImage.createGraphics();
            Theme.aa(graphics2D2);
            CardFace.paintUncached(graphics2D2, card, 0, 0, n3, n4);
            graphics2D2.dispose();
            FACES.put(faceKey, bufferedImage);
        }
        graphics2D.drawImage((Image)bufferedImage, n, n2, null);
    }

    private static void paintUncached(Graphics2D graphics2D, Card card, int n, int n2, int n3, int n4) {
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.translate(n, n2);
        graphics2D2.scale((double)n3 / 148.0, (double)n4 / 200.0);
        Color color = Theme.typeColor(card.type);
        Color color2 = Theme.rarityColor(CardLibrary.rarity(card));
        Color color3 = Theme.mix(color, new Color(5845305), 0.28);
        Polygon polygon = CardFace.polygon(5, 0, 143, 0, 148, 7, 148, 193, 142, 200, 6, 200, 0, 193, 0, 7);
        graphics2D2.setColor(new Color(0, 0, 0, 110));
        graphics2D2.translate(2, 3);
        graphics2D2.fill(polygon);
        graphics2D2.translate(-2, -3);
        graphics2D2.setPaint(new GradientPaint(0.0f, 0.0f, Theme.mix(color3, Color.WHITE, 0.2), 148.0f, 200.0f, Theme.mix(color3, Color.BLACK, 0.48)));
        graphics2D2.fill(polygon);
        graphics2D2.setColor(Theme.mix(color3, Color.WHITE, 0.38));
        graphics2D2.fill(CardFace.polygon(5, 4, 10, 10, 10, 188, 4, 195));
        graphics2D2.fill(CardFace.polygon(5, 4, 143, 4, 137, 10, 10, 10));
        graphics2D2.setColor(Theme.mix(color3, Color.BLACK, 0.48));
        graphics2D2.fill(CardFace.polygon(138, 10, 144, 5, 144, 195, 138, 189));
        graphics2D2.fill(CardFace.polygon(4, 195, 10, 188, 138, 188, 144, 195));
        PanelFrame.paint(graphics2D2, 0, 0, 147, 199, color, card.type == CardType.EQUIPMENT ? PanelFrame.Style.STEEL : PanelFrame.forColor(color));
        graphics2D2.setPaint(new GradientPaint(0.0f, 95.0f, new Color(5061947), 0.0f, 190.0f, new Color(3156526)));
        graphics2D2.fillRoundRect(10, 25, 128, 164, 5, 5);
        graphics2D2.setColor(Theme.mix(color3, new Color(14661536), 0.48));
        graphics2D2.setStroke(new BasicStroke(1.0f));
        graphics2D2.drawRoundRect(10, 25, 128, 164, 5, 5);
        Polygon polygon2 = CardFace.polygon(10, 26, 138, 26, 138, 91, 112, 101, 74, 111, 36, 101, 10, 91);
        Shape shape = graphics2D2.getClip();
        graphics2D2.clip(polygon2);
        PixelCardArt.paint(graphics2D2, card, 10, 6, 128, 128);
        graphics2D2.setClip(shape);
        graphics2D2.setColor(new Color(2762025));
        graphics2D2.setStroke(new BasicStroke(5.0f));
        graphics2D2.draw(polygon2);
        graphics2D2.setColor(new Color(0x939392));
        graphics2D2.setStroke(new BasicStroke(3.0f));
        graphics2D2.draw(polygon2);
        graphics2D2.setColor(new Color(13750211));
        graphics2D2.setStroke(new BasicStroke(1.0f));
        graphics2D2.drawPolyline(new int[]{11, 37, 74, 111, 137}, new int[]{92, 102, 112, 102, 92}, 5);
        graphics2D2.setColor(new Color(6449515));
        graphics2D2.fill(CardFace.polygon(8, 11, 2, 33, 18, 28, 25, 22));
        graphics2D2.fill(CardFace.polygon(140, 11, 146, 33, 130, 28, 123, 22));
        Polygon polygon3 = CardFace.polygon(11, 9, 37, 5, 111, 5, 137, 10, 135, 26, 111, 22, 37, 22, 13, 28);
        graphics2D2.setPaint(new GradientPaint(0.0f, 6.0f, new Color(13027518), 0.0f, 28.0f, new Color(8555145)));
        graphics2D2.fill(polygon3);
        graphics2D2.setColor(new Color(14802640));
        graphics2D2.setStroke(new BasicStroke(1.0f));
        graphics2D2.drawPolyline(new int[]{12, 37, 111, 136}, new int[]{10, 6, 6, 11}, 4);
        Font font = Theme.bold(15);
        while (font.getSize() > 10 && graphics2D2.getFontMetrics(font).stringWidth(card.name) > 103) {
            font = Theme.bold(font.getSize() - 1);
        }
        Theme.textCenter(graphics2D2, card.name, 77, 19, font, new Color(2370092));
        graphics2D2.setColor(new Color(3418667));
        graphics2D2.fillOval(2, 2, 21, 23);
        graphics2D2.setColor(new Color(12428410));
        graphics2D2.fillOval(4, 4, 17, 18);
        graphics2D2.setColor(Theme.mix(color2, Color.BLACK, 0.35));
        graphics2D2.fillOval(6, 6, 13, 14);
        graphics2D2.setColor(color2);
        graphics2D2.fill(CardFace.polygon(12, 6, 18, 12, 12, 19, 7, 12));
        graphics2D2.setColor(Theme.mix(color2, Color.WHITE, 0.6));
        graphics2D2.fill(CardFace.polygon(12, 7, 12, 12, 8, 12));
        Polygon polygon4 = CardFace.polygon(59, 105, 89, 105, 93, 110, 89, 116, 59, 116, 55, 110);
        graphics2D2.setColor(new Color(5922913));
        graphics2D2.translate(0, 1);
        graphics2D2.fill(polygon4);
        graphics2D2.translate(0, -1);
        graphics2D2.setPaint(new GradientPaint(0.0f, 105.0f, new Color(14013382), 0.0f, 116.0f, new Color(10133400)));
        graphics2D2.fill(polygon4);
        graphics2D2.setColor(new Color(15196624));
        graphics2D2.draw(polygon4);
        Theme.textCenter(graphics2D2, card.type.cn, 74, 113, Theme.bold(9), new Color(3422780));
        CardFace.paintRules(graphics2D2, card);
        Color color4 = new Color(0xC0AAA0);
        Theme.text(graphics2D2, (String)(card.id.isEmpty() ? "" : "#" + card.id) + (card.battleTemporary ? " \u4e34\u65f6" : ""), 16, 185, Theme.plain(8), color4);
        Theme.textRight(graphics2D2, CardLibrary.rarity((Card)card).cn, 132, 185, Theme.bold(8), Theme.mix(color2, INK, 0.38));
        graphics2D2.dispose();
    }

    private static void paintRules(Graphics2D graphics2D, Card card) {
        int n;
        int n2;
        List<String> list;
        Font font;
        int n3 = 121;
        int n4 = 177;
        int n5 = 12;
        while (true) {
            font = Theme.plain(n5);
            list = Theme.wrap(graphics2D, card.faceText(), font, 120);
            n2 = graphics2D.getFontMetrics(font).getHeight() + 1;
            if (list.size() * n2 <= n4 - n3 || n5 == 8) break;
            --n5;
        }
        if (list.size() == 2 && list.get(1).length() < 5) {
            String string = list.get(0) + list.get(1);
            n = (string.length() + 1) / 2;
            list.set(0, string.substring(0, n));
            list.set(1, string.substring(n));
        }
        int n6 = list.size() * n2;
        n = n3 + Math.max(0, (n4 - n3 - n6) / 2) + graphics2D.getFontMetrics(font).getAscent();
        for (String string : list) {
            Theme.textCenter(graphics2D, string, 74, n, font, INK);
            n += n2;
        }
    }

    private static Polygon polygon(int ... nArray) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < nArray.length; i += 2) {
            polygon.addPoint(nArray[i], nArray[i + 1]);
        }
        return polygon;
    }

    private static final class FaceKey {
        final Card card;
        final int w;
        final int h;

        FaceKey(Card card, int n, int n2) {
            this.card = card;
            this.w = n;
            this.h = n2;
        }

        public int hashCode() {
            return System.identityHashCode(this.card) * 31 + this.w * 7 + this.h;
        }

        public boolean equals(Object object) {
            if (!(object instanceof FaceKey)) {
                return false;
            }
            FaceKey faceKey = (FaceKey)object;
            return this.card == faceKey.card && this.w == faceKey.w && this.h == faceKey.h;
        }
    }
}

