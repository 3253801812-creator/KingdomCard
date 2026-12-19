/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.NodeIcon;
import cardgame.RouteStep;
import cardgame.RunMap;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.QuadCurve2D;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;

final class RouteMapPanel
extends JPanel {
    private final List<RouteStep> history;
    private final int reached;
    private final int unknown;
    private static final int ROW = 112;

    RouteMapPanel(RunMap runMap) {
        this.history = runMap.routeHistory();
        this.reached = runMap.index();
        this.unknown = this.history.isEmpty() ? this.reached : Math.max(0, this.history.get((int)0).number - 1);
        this.setPreferredSize(new Dimension(760, Math.max(490, (this.history.size() + 2) * 112 + 80)));
        this.setBackground(new Color(1121061));
    }

    int recordedCount() {
        return this.history.size();
    }

    int unknownCount() {
        return this.unknown;
    }

    private Point point(int n, int n2, int n3) {
        int n4 = n3 == 1 ? this.getWidth() / 2 : this.getWidth() / 2 + (n2 == 0 ? -135 : 135);
        return new Point(n4, this.getHeight() - 100 - (n + 1) * 112);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        for (int i = 16; i < this.getHeight(); i += 26) {
            graphics2D.setColor(new Color(173, 154, 113, 9));
            graphics2D.drawLine(24, i, this.getWidth() - 24, i);
        }
        Point point = new Point(this.getWidth() / 2, this.getHeight() - 68);
        Theme.textCenter(graphics2D, (String)(this.unknown > 0 ? "\u65e7\u6863\u7b2c1\uff5e" + this.unknown + "\u8282\u70b9\u672a\u8bb0\u5f55" : "\u542f\u7a0b"), point.x, point.y + 29, Theme.plain(14), Theme.TEXT_DIM);
        graphics2D.setColor(Theme.GOLD);
        graphics2D.fillOval(point.x - 6, point.y - 6, 12, 12);
        for (int i = 0; i < this.history.size(); ++i) {
            RouteStep routeStep = this.history.get(i);
            Point point2 = this.point(i, routeStep.selected, routeStep.options.size());
            for (int j = 0; j < routeStep.options.size(); ++j) {
                Point point3 = this.point(i, j, routeStep.options.size());
                boolean bl = j == routeStep.selected;
                graphics2D.setColor(bl ? new Color(211, 181, 112) : new Color(86, 99, 107));
                graphics2D.setStroke(bl ? new BasicStroke(3.0f, 1, 1) : new BasicStroke(1.5f, 1, 1, 1.0f, new float[]{3.0f, 7.0f}, 0.0f));
                graphics2D.draw(new QuadCurve2D.Double(point.x, point.y - 12, point.x, (double)(point.y + point3.y) / 2.0, point3.x, point3.y + 31));
                Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
                if (!bl) {
                    graphics2D2.setComposite(AlphaComposite.SrcOver.derive(0.32f));
                }
                graphics2D2.drawImage(NodeIcon.image(routeStep.options.get(j)), point3.x - 26, point3.y - 26, 52, 52, null);
                graphics2D2.dispose();
                if (bl) {
                    graphics2D.setStroke(new BasicStroke(routeStep.number == this.reached ? 3.5f : 1.5f));
                    graphics2D.setColor(routeStep.number == this.reached ? new Color(128, 217, 235) : Theme.GOLD);
                    graphics2D.drawOval(point3.x - 31, point3.y - 31, 62, 62);
                }
                Theme.textCenter(graphics2D, routeStep.options.get((int)j).cn + (bl ? " \u00b7 \u5df2\u8d70" : ""), point3.x, point3.y + 49, Theme.plain(14), bl ? Theme.TEXT : Theme.TEXT_FAINT);
            }
            Theme.text(graphics2D, String.format(Locale.ROOT, "%02d", routeStep.number), 35, point2.y + 5, Theme.bold(19), Theme.GOLD);
            point = point2;
        }
        if (!this.history.isEmpty()) {
            Theme.textCenter(graphics2D, "\u5f53\u524d\u4f4d\u7f6e \u00b7 \u7b2c" + this.reached + "\u8282\u70b9", point.x, point.y - 47, Theme.bold(16), new Color(128, 217, 235));
        } else {
            Theme.textCenter(graphics2D, this.reached == 0 ? "\u672c\u5c42\u5c1a\u672a\u8fdb\u5165\u8282\u70b9" : "\u4ece\u4e0b\u4e00\u4e2a\u8282\u70b9\u5f00\u59cb\u8bb0\u5f55\u5b9e\u9645\u8def\u7ebf", this.getWidth() / 2, 100, Theme.bold(18), Theme.TEXT_DIM);
        }
        graphics2D.dispose();
    }
}

