/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

final class LogPanel
extends JComponent {
    private static final int MAX = 400;
    private final List<String> lines = new ArrayList<String>();
    private final List<Integer> kinds = new ArrayList<Integer>();
    private int scroll;

    LogPanel() {
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(340, 400));
    }

    void add(String string) {
        this.lines.add(string);
        this.kinds.add(LogPanel.classify(string));
        if (this.lines.size() > 400) {
            this.lines.remove(0);
            this.kinds.remove(0);
        }
        this.repaint();
    }

    void clear() {
        this.lines.clear();
        this.kinds.clear();
        this.scroll = 0;
        this.repaint();
    }

    void scrollBy(int n) {
        this.scroll = Math.max(0, Math.min(Math.max(0, this.lines.size() - 4), this.scroll + n));
        this.repaint();
    }

    private static int classify(String string) {
        if (string.startsWith("==") || string.startsWith("##")) {
            return 0;
        }
        if (string.startsWith(">>")) {
            return 1;
        }
        if (string.startsWith("  \u2605") || string.contains("\u89e6\u53d1\u3010")) {
            return 2;
        }
        if (string.startsWith("  \u2192") || string.startsWith("!!")) {
            return 3;
        }
        if (string.startsWith("----")) {
            return 4;
        }
        if (string.trim().isEmpty()) {
            return 5;
        }
        return 6;
    }

    private static Color colorOf(int n) {
        switch (n) {
            case 0: {
                return Theme.GOLD;
            }
            case 1: {
                return Theme.TEXT;
            }
            case 2: {
                return new Color(16762967);
            }
            case 3: {
                return Theme.TEXT_FAINT;
            }
            case 4: {
                return Theme.mix(Theme.PLAYER, Theme.TEXT_DIM, 0.4);
            }
            case 5: {
                return Theme.TEXT_FAINT;
            }
        }
        return Theme.TEXT_DIM;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        Theme.roundFill(graphics2D, 0, 0, n, n2, 16, Theme.alpha(Theme.PANEL, 226));
        Theme.roundOutline(graphics2D, 0, 0, n - 1, n2 - 1, 16, Theme.BORDER_SOFT, 1.0f);
        Theme.text(graphics2D, "\u6218\u6597\u8bb0\u5f55", 18, 28, Theme.bold(15), Theme.TEXT_DIM);
        graphics2D.setColor(Theme.BORDER_SOFT);
        graphics2D.fillRect(16, 40, n - 32, 1);
        Font font = Theme.plain(13);
        int n3 = 19;
        int n4 = 56;
        int n5 = n2 - 12;
        int n6 = (n5 - n4) / n3;
        int n7 = this.lines.size() - this.scroll;
        int n8 = Math.max(0, n7 - n6);
        int n9 = n4 + 12;
        graphics2D.setClip(0, 44, n, n2 - 56);
        block0: for (int i = n8; i < n7 && i < this.lines.size(); ++i) {
            String string = this.lines.get(i);
            List<String> list = Theme.wrap(graphics2D, string, font, n - 36);
            int n10 = this.kinds.get(i);
            for (int j = 0; j < list.size(); ++j) {
                Theme.text(graphics2D, list.get(j), 18, n9, font, LogPanel.colorOf(n10));
                if ((n9 += n3) > n5 + n3) continue block0;
            }
        }
        graphics2D.setClip(null);
        graphics2D.dispose();
    }
}

