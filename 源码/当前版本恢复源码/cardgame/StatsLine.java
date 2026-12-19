/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Theme;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

final class StatsLine
extends JComponent {
    private String text = "";
    private Color color = Theme.TEXT_DIM;

    StatsLine() {
    }

    void setText(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string;
        if (!string2.equals(this.text)) {
            this.text = string2;
            this.repaint();
        }
    }

    String getText() {
        return this.text;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        if (!this.text.isEmpty()) {
            Theme.roundFill(graphics2D, 0, 0, n, n2, n2 / 2, Theme.alpha(Theme.PANEL_HI, 135));
            Theme.roundOutline(graphics2D, 0, 0, n - 1, n2 - 1, n2 / 2, Theme.alpha(Theme.BORDER, 120), 1.0f);
            Theme.textCenter(graphics2D, this.text, n / 2, n2 / 2 + 5, Theme.plain(14), this.color);
        }
        graphics2D.dispose();
    }
}

