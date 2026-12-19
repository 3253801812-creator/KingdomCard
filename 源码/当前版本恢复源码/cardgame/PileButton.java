/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Sound;
import cardgame.Theme;
import cardgame.ThemedToolTip;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import javax.swing.JToolTip;

final class PileButton
extends JComponent {
    private final String title;
    private final Color accent;
    private Runnable action;
    private int count;
    private boolean hover;

    PileButton(String string, Color color, String string2) {
        this.title = string;
        this.accent = color;
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(112, 58));
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.setToolTipText(string + "\n" + string2);
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent mouseEvent) {
                PileButton.this.hover = true;
                PileButton.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                PileButton.this.hover = false;
                PileButton.this.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (PileButton.this.isEnabled() && PileButton.this.contains(mouseEvent.getPoint()) && PileButton.this.action != null) {
                    Sound.uiStone();
                    PileButton.this.action.run();
                }
            }
        });
    }

    void onClick(Runnable runnable) {
        this.action = runnable;
    }

    void setCount(int n) {
        this.count = n;
        this.repaint();
    }

    int count() {
        return this.count;
    }

    @Override
    public JToolTip createToolTip() {
        ThemedToolTip themedToolTip = new ThemedToolTip();
        themedToolTip.setComponent(this);
        return themedToolTip;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        Color color = this.hover ? new Color(4538682) : new Color(2566960);
        Theme.roundFill(graphics2D, 2, 3, n - 5, n2 - 6, 10, new Color(0, 0, 0, 90));
        Theme.roundVGradient(graphics2D, 0, 0, n - 5, n2 - 8, 10, Theme.mix(color, this.accent, 0.2), color);
        Theme.roundOutline(graphics2D, 0, 0, n - 6, n2 - 9, 10, Theme.alpha(this.accent, this.hover ? 235 : 150), this.hover ? 1.8f : 1.2f);
        int n3 = 10;
        int n4 = 11;
        for (int i = 2; i >= 0; --i) {
            int n5 = i * 3;
            int n6 = i * 2;
            Theme.roundFill(graphics2D, n3 + n5, n4 + n6, 27, 34, 4, i == 0 ? this.accent : new Color(8884378));
            Theme.roundOutline(graphics2D, n3 + n5, n4 + n6, 27, 34, 4, new Color(14143679), 1.0f);
            if (i != 0) continue;
            graphics2D.setColor(new Color(255, 255, 255, 85));
            graphics2D.drawLine(n3 + 7, n4 + 8, n3 + 22, n4 + 8);
            graphics2D.drawLine(n3 + 7, n4 + 12, n3 + 18, n4 + 12);
        }
        Theme.text(graphics2D, this.title, 51, 25, Theme.bold(13), Theme.TEXT_DIM);
        Theme.text(graphics2D, Integer.toString(this.count), 51, 45, Theme.bold(18), Theme.TEXT);
        graphics2D.dispose();
    }
}

