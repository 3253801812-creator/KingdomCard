/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.UIResource;

final class PanelFrame
extends AbstractBorder
implements UIResource {
    private final Style style;

    PanelFrame(Style style) {
        this.style = style;
    }

    @Override
    public Insets getBorderInsets(Component component) {
        return new Insets(5, 7, 5, 7);
    }

    @Override
    public void paintBorder(Component component, Graphics graphics, int n, int n2, int n3, int n4) {
        PanelFrame.paint((Graphics2D)graphics, n, n2, n3 - 1, n4 - 1, Theme.BORDER, this.style);
    }

    static Style forColor(Color color) {
        if ((double)color.getBlue() > (double)color.getRed() * 1.12) {
            return Style.RUNE;
        }
        if ((double)color.getRed() > (double)color.getGreen() * 1.35) {
            return Style.BLADE;
        }
        if ((double)color.getRed() > (double)color.getBlue() * 1.6 && (double)color.getGreen() > (double)color.getRed() * 0.6) {
            return Style.GOLD;
        }
        return Style.STONE;
    }

    static void paint(Graphics2D graphics,int x,int y,int w,int h,Color color,Style style) {
        if(w < 16 || h < 16)return;
        Graphics2D g=(Graphics2D)graphics.create();Theme.aa(g);
        g.setStroke(new BasicStroke(3f));g.setColor(new Color(0,0,0,15));
        g.draw(Theme.pixelBox(x+1,y+3,w-2,h-2));
        g.setStroke(new BasicStroke(.8f));g.setColor(Theme.alpha(Theme.mix(color,Theme.BORDER_SOFT,.65),85));
        g.draw(Theme.pixelBox(x,y,w,h));
        g.setColor(new Color(255,255,255,32));g.drawLine(x+4,y+1,x+w-4,y+1);
        g.setColor(new Color(255,255,255,17));g.drawLine(x+1,y+4,x+1,y+h-4);
        g.setColor(new Color(0,0,0,55));g.drawLine(x+4,y+h-1,x+w-4,y+h-1);
        g.dispose();
    }

    static enum Style {
        STONE,
        STEEL,
        RUNE,
        BLADE,
        GOLD;

    }
}

