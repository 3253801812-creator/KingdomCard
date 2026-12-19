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

    private static void paintUncached(Graphics2D canvas, Card card, int x, int y, int w, int h) {
        Graphics2D g=(Graphics2D)canvas.create();g.translate(x,y);g.scale(w/148.0,h/200.0);
        Color color=Theme.typeColor(card.type),rarity=Theme.rarityColor(CardLibrary.rarity(card));
        Shape shape=Theme.pixelBox(1,1,146,198);
        g.setColor(new Color(0,0,0,100));g.translate(2,3);g.fill(shape);g.translate(-2,-3);
        g.setColor(new Color(0x18222e));g.fill(shape);
        g.setStroke(new BasicStroke(2));g.setColor(Theme.mix(color,new Color(0x6e7989),.35));g.draw(shape);
        g.setStroke(new BasicStroke(1));g.setColor(Theme.mix(color,Color.WHITE,.40));g.drawLine(5,3,142,3);g.drawLine(3,5,3,194);
        g.setColor(new Color(0x101924));g.fillRect(7,7,134,96);
        Shape clip=g.getClip();g.clipRect(7,7,134,96);PixelCardArt.paint(g,card,7,-12,134,134);g.setClip(clip);
        g.setColor(Theme.mix(color,Color.BLACK,.25));g.drawLine(7,104,141,104);
        Font title=Theme.font(Font.BOLD,14);while(title.getSize()>9 && g.getFontMetrics(title).stringWidth(card.name)>126)title=title.deriveFont((float)title.getSize()-1);
        Theme.textCenter(g,card.name,74,119,title,INK);
        g.setColor(Theme.alpha(color,100));g.fillRect(49,124,50,13);
        Theme.textCenter(g,card.type.cn,74,134,Theme.plain(10),INK);
        g.setColor(rarity);g.fill(polygon(10,9,16,15,10,21,4,15));
        paintRules(g,card);
        Theme.text(g,(card.id.isEmpty()?"":"#"+card.id)+(card.battleTemporary?" 临时":""),10,193,Theme.plain(8),Theme.TEXT_FAINT);
        Theme.textRight(g,CardLibrary.rarity(card).cn,138,193,Theme.plain(8),rarity);
        g.dispose();
    }

    private static void paintRules(Graphics2D graphics2D, Card card) {
        int n;
        int n2;
        List<String> list;
        Font font;
        int n3 = 138;
        int n4 = 185;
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
        int maxLines=Math.max(1,(n4-n3)/n2);
        if(list.size()>maxLines){list=new java.util.ArrayList<String>(list.subList(0,maxLines));list.set(maxLines-1,"… 悬停查看完整说明");}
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

