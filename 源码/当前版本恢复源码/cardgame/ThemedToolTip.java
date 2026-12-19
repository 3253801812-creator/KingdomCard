/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JToolTip;

final class ThemedToolTip
extends JToolTip {
    private static final int WIDTH = 310;
    private static final int PAD = 12;

    ThemedToolTip() {
        this.setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        String[] stringArray = this.parts();
        BufferedImage bufferedImage = new BufferedImage(1, 1, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        Theme.aa(graphics2D);
        FontMetrics fontMetrics = graphics2D.getFontMetrics(Theme.plain(14));
        List<String> list = Theme.wrap(graphics2D, stringArray[1], Theme.plain(14), 286);
        int n = stringArray[0].isEmpty() ? 0 : graphics2D.getFontMetrics(Theme.bold(15)).getHeight() + 5;
        int n2 = 24 + n + Math.max(1, list.size()) * fontMetrics.getHeight();
        graphics2D.dispose();
        bufferedImage.flush();
        return new Dimension(310, Math.max(48, n2));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        Theme.roundVGradient(graphics2D, 0, 0, n - 1, n2 - 1, 10, new Color(4797227), new Color(2366233));
        Theme.roundOutline(graphics2D, 0, 0, n - 1, n2 - 1, 10, new Color(12683861), 1.4f);
        String[] stringArray = this.parts();
        int n3 = 12;
        if (!stringArray[0].isEmpty()) {
            graphics2D.setFont(Theme.bold(15));
            Theme.text(graphics2D, stringArray[0], 12, n3 += graphics2D.getFontMetrics().getAscent(), Theme.bold(15), Theme.GOLD);
            n3 += 5;
        }
        List<String> list = Theme.wrap(graphics2D, stringArray[1], Theme.plain(14), n - 24);
        graphics2D.setFont(Theme.plain(14));
        for (String string : list) {
            Theme.text(graphics2D, string, 12, n3 += graphics2D.getFontMetrics().getAscent(), Theme.plain(14), Theme.TEXT);
            n3 += graphics2D.getFontMetrics().getDescent() + 2;
        }
        graphics2D.dispose();
    }

    private String[] parts() {
        String string = this.getTipText() == null ? "" : this.getTipText();
        int n = string.indexOf(10);
        if (n < 0) {
            return new String[]{"", string};
        }
        return new String[]{string.substring(0, n), string.substring(n + 1)};
    }
}

