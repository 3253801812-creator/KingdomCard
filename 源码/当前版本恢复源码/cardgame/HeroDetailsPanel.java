/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Hero;
import cardgame.HeroKind;
import cardgame.HeroSelectPanel;
import cardgame.PanelFrame;
import cardgame.SkillInfo;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

final class HeroDetailsPanel
extends JComponent {
    private Hero hero;
    private HeroKind kind;

    HeroDetailsPanel() {
        this.setOpaque(false);
    }

    void setHero(HeroKind heroKind, Hero hero) {
        this.kind = heroKind;
        this.hero = hero;
        this.repaint();
    }

    HeroKind kindForTest() {
        return this.kind;
    }

    static String feature(HeroKind heroKind) {
        switch (heroKind) {
            case MAGNATE: {
                return "\u624b\u724c\u7ecf\u8425 \u00b7 \u7a33\u5b9a\u5468\u8f6c\n\u66f4\u591a\u7559\u724c\u7a7a\u95f4\uff0c\u7528\u8d22\u4ee4\u8c03\u6574\u624b\u724c\uff0c\u9002\u5408\u84c4\u724c\u540e\u96c6\u4e2d\u51fa\u51fb\u3002";
            }
            case KNIGHT: {
                return "\u5f3a\u5316\u653b\u51fb \u00b7 \u62b5\u5fa1\u8d1f\u9762\n\u653b\u51fb\u66f4\u6709\u529b\u3001\u8d1f\u9762\u53d7\u9650\uff1b\u7528\u5f03\u724c\u6362\u53d6\u653b\u51fb\u69fd\uff0c\u6ce8\u610f\u8f83\u5c11\u7684\u6478\u724c\u3002";
            }
            case BEGGAR: {
                return "\u7a7a\u624b\u7eed\u822a \u00b7 \u529f\u80fd\u8865\u7ed9\n\u6253\u7a7a\u624b\u724c\u4e5f\u80fd\u518d\u6478\u4e00\u5f20\uff0c\u51cf\u5c11\u56de\u5408\u672b\u7559\u724c\u53ef\u83b7\u5f97\u989d\u5916\u529f\u80fd\u724c\u3002";
            }
            case BELLWETHER: {
                return "\u9636\u6bb5\u53d6\u820d \u00b7 \u7075\u6d3b\u5e94\u53d8\n\u901a\u8fc7\u5de7\u53d8\u8df3\u8fc7\u9636\u6bb5\u6362\u53d6\u6536\u76ca\uff0c\u4f4e\u8840\u91cf\u65f6\u53ef\u4ee5\u66f4\u9891\u7e41\u5730\u53d1\u52a8\u3002";
            }
        }
        return "\u4f24\u5bb3\u56de\u8840 \u00b7 \u7a00\u6709\u70bc\u6210\n\u6301\u7eed\u8fdb\u653b\u7ef4\u6301\u751f\u547d\uff0c\u7528\u540c\u7a00\u6709\u5ea6\u6750\u6599\u6362\u53d6\u66f4\u9ad8\u7a00\u6709\u5ea6\u7684\u4e34\u65f6\u724c\u3002";
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        int n;
        if (this.hero == null) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n2 = this.getWidth();
        int n3 = this.getHeight();
        Color color = HeroSelectPanel.heroAccent(this.kind);
        Theme.roundFill(graphics2D, 0, 0, n2 - 1, n3 - 1, 12, new Color(12, 19, 29, 220));
        PanelFrame.paint(graphics2D, 0, 0, n2 - 1, n3 - 1, color, PanelFrame.Style.RUNE);
        Theme.text(graphics2D, "\u89d2\u8272\u6863\u6848", 22, 29, Theme.plain(12), Theme.TEXT_FAINT);
        Theme.text(graphics2D, this.kind.cn, 22, 73, Theme.bold(34), Theme.TEXT);
        Theme.text(graphics2D, "\u751f\u547d " + this.hero.maxHp + "    \u57fa\u7840\u724c\u7ec4 24 \u5f20", 24, 102, Theme.bold(14), color);
        for (n = 15; n > 12 && this.contentHeight(graphics2D, n, n2 - 48) > n3 - 132; --n) {
        }
        Font font = Theme.plain(n);
        int n4 = n + 7;
        int n5 = 132;
        Theme.text(graphics2D, "\u89d2\u8272\u7279\u70b9", 24, n5, Theme.bold(16), Theme.GOLD);
        n5 = this.paragraph(graphics2D, HeroDetailsPanel.feature(this.kind), font, 24, n5 + 13, n2 - 48, n4) + 20;
        for (SkillInfo skillInfo : this.hero.skills()) {
            graphics2D.setColor(Theme.alpha(color, 85));
            graphics2D.drawLine(24, n5 - 8, n2 - 24, n5 - 8);
            Theme.text(graphics2D, (skillInfo.active ? "\u4e3b\u52a8 \u00b7 " : "\u88ab\u52a8 \u00b7 ") + skillInfo.name, 24, n5 + 14, Theme.bold(16), skillInfo.active ? Theme.GOLD : color);
            n5 = this.paragraph(graphics2D, skillInfo.desc, font, 24, n5 + 25, n2 - 48, n4) + 20;
        }
        Theme.text(graphics2D, "\u57fa\u7840\u914d\u7f6e\uff1a12 \u653b\u51fb / 9 \u529f\u80fd / 3 \u88c5\u5907", 24, n3 - 20, Theme.plain(12), Theme.TEXT_FAINT);
        graphics2D.dispose();
    }

    int contentHeight(Graphics2D graphics2D, int n, int n2) {
        Font font = Theme.plain(n);
        int n3 = 36 + Theme.wrap(graphics2D, HeroDetailsPanel.feature(this.kind), font, n2).size() * (n + 7);
        for (SkillInfo skillInfo : this.hero.skills()) {
            n3 += 45 + Theme.wrap(graphics2D, skillInfo.desc, font, n2).size() * (n + 7);
        }
        return n3 + 26;
    }

    private int paragraph(Graphics2D graphics2D, String string, Font font, int n, int n2, int n3, int n4) {
        for (String string2 : Theme.wrap(graphics2D, string, font, n3)) {
            Theme.text(graphics2D, string2, n, n2 += n4, font, Theme.TEXT_DIM);
        }
        return n2;
    }
}

