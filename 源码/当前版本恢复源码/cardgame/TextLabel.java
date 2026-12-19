/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Theme;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JComponent;

final class TextLabel
extends JComponent {
    private String text;
    private Font font;
    private Color color;
    private Align align = Align.LEFT;

    TextLabel(String string, Font font, Color color, Align align) {
        this.text = string;
        this.font = font;
        this.color = color;
        this.align = align;
        this.setOpaque(false);
        this.setToolTipText(string);
    }

    void setText(String string) {
        if (string == null ? this.text != null : !string.equals(this.text)) {
            this.text = string;
            this.setToolTipText(string);
            this.repaint();
        }
    }

    String getText() {
        return this.text;
    }

    Font fitFont() {
        String string = this.text == null ? "" : this.text;
        Font font = this.font;
        if (this.getWidth() <= 0 || string.isEmpty()) {
            return font;
        }
        int n = this.font.getSize();
        FontMetrics fontMetrics = this.getFontMetrics(font);
        while (n > 11 && fontMetrics.stringWidth(string) > this.getWidth()) {
            font = this.font.deriveFont((float)(--n));
            fontMetrics = this.getFontMetrics(font);
        }
        return font;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        if (this.text != null && !this.text.isEmpty()) {
            if (this.getHeight() >= 38 && graphics2D.getFontMetrics(this.font).stringWidth(this.text) > this.getWidth()) {
                Font font = this.font.deriveFont(13.0f);
                List<String> list = Theme.wrap(graphics2D, this.text, font, this.getWidth());
                int n = 16;
                for (String string : list) {
                    if (n > this.getHeight() - 3) break;
                    Theme.text(graphics2D, string, 0, n, font, this.color);
                    n += 18;
                }
                graphics2D.dispose();
                return;
            }
            Font font = this.fitFont();
            int n = this.getHeight() / 2 + graphics2D.getFontMetrics(font).getAscent() / 2 - 2;
            if (this.align == Align.LEFT) {
                Theme.text(graphics2D, this.text, 0, n, font, this.color);
            } else if (this.align == Align.CENTER) {
                Theme.textCenter(graphics2D, this.text, this.getWidth() / 2, n, font, this.color);
            } else {
                Theme.textRight(graphics2D, this.text, this.getWidth(), n, font, this.color);
            }
        }
        graphics2D.dispose();
    }

    static enum Align {
        LEFT,
        CENTER,
        RIGHT;

    }
}

