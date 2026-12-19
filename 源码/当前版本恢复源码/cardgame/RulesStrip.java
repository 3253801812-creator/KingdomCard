/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Settings;
import cardgame.Theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

final class RulesStrip
extends JComponent {
    RulesStrip() {
        this.setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        Theme.roundFill(graphics2D, 0, 0, n, n2, 14, Theme.PANEL);
        Theme.roundOutline(graphics2D, 0, 0, n, n2, 14, Theme.BORDER, 2.0f);
        String[] stringArray = new String[]{"\u62bd\u724c\u4e0e\u7559\u724c", "\u51fa\u724c\u4e0e\u88c5\u5907", "\u5192\u9669\u8def\u7ebf"};
        String[] stringArray2 = new String[]{"\u5f00\u5c40 3 \u5f20\uff0c\u9996\u56de\u5408\u4e0d\u518d\u6478\u724c\u3002\u4e4b\u540e\u6bcf\u56de\u5408\u6478 3 \u5f20\uff08tv1.32 \u4ece 2 \u5f20\u63d0\u4e0a\u6765\uff09\uff0c\u7ed3\u675f\u65f6\u4fdd\u7559\u81f3\u591a 4 \u5f20\uff08\u89d2\u8272\u6280\u80fd\u53e6\u8ba1\uff09\u3002", "\u6bcf\u56de\u5408\u57fa\u7840\u653b\u51fb 2 \u6b21\u3001\u529f\u80fd 2 \u6b21\u3002\u88c5\u5907\u4e0d\u5360\u69fd\u4f4d\uff1b\u6b66\u5668\u4e0e\u76d4\u7532\u5404\u4e00\u683c\u3002", Settings.mapMode ? "\u542f\u7a0b\u795d\u798f\u540e\u63a2\u7d22 12 \u4e2a\u8282\u70b9\uff0c\u9009\u62e9\u8def\u7ebf\u3001\u83b7\u5f97\u5956\u52b1\uff0c\u6700\u540e\u6311\u6218\u9996\u9886\u3002" : "\u8fde\u7eed\u6311\u6218 5 \u5173\uff0c\u6bcf 2 \u5173\u9009\u62e9\u4e00\u6b21\u5c40\u5916\u589e\u76ca\u3002"};
        for (int i = 0; i < stringArray.length; ++i) {
            int n3 = 24 + i * 29;
            Theme.text(graphics2D, stringArray[i], 20, n3, Theme.bold(14), Theme.TEXT);
            Theme.text(graphics2D, stringArray2[i], 128, n3, Theme.plain(14), Theme.TEXT_DIM);
        }
        graphics2D.dispose();
    }
}

