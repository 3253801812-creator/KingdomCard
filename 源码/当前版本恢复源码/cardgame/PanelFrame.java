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

    static void paint(Graphics2D graphics2D, int n, int n2, int n3, int n4, Color color, Style style) {
        if (n3 < 16 || n4 < 16) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        graphics2D2.setStroke(new BasicStroke(3.0f));
        graphics2D2.setColor(new Color(0, 0, 0, 15));
        graphics2D2.draw(Theme.pixelBox(n + 1, n2 + 3, n3 - 2, n4 - 2));
        graphics2D2.setStroke(new BasicStroke(0.8f));
        graphics2D2.setColor(Theme.alpha(Theme.mix(color, Theme.BORDER_SOFT, 0.65), 85));
        graphics2D2.draw(Theme.pixelBox(n, n2, n3, n4));
        graphics2D2.setColor(new Color(255, 255, 255, 32));
        graphics2D2.drawLine(n + 4, n2 + 1, n + n3 - 4, n2 + 1);
        graphics2D2.setColor(new Color(255, 255, 255, 17));
        graphics2D2.drawLine(n + 1, n2 + 4, n + 1, n2 + n4 - 4);
        graphics2D2.setColor(new Color(0, 0, 0, 55));
        graphics2D2.drawLine(n + 4, n2 + n4 - 1, n + n3 - 4, n2 + n4 - 1);
        graphics2D2.dispose();
    }

    static enum Style {
        STONE,
        STEEL,
        RUNE,
        BLADE,
        GOLD;

    }
}

