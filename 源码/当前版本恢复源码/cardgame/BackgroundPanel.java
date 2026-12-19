/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.NightBackground;
import cardgame.SceneArt;
import cardgame.Theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

class BackgroundPanel
extends JPanel {
    private static boolean versionTag = true;

    BackgroundPanel(LayoutManager layoutManager) {
        super(layoutManager);
        this.setOpaque(true);
        NightBackground.watch(this);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        SceneArt.paint(graphics2D, "gate", n, n2);
        graphics2D.dispose();
    }

    static void suppressVersionTagForTest(boolean bl) {
        versionTag = !bl;
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (!versionTag) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        Theme.drawVersionTag(graphics2D, this.getWidth(), this.getHeight());
        graphics2D.dispose();
    }
}

