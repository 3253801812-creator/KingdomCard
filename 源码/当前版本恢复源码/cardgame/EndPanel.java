/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Enemies;
import cardgame.FancyButton;
import cardgame.Hero;
import cardgame.RunStats;
import cardgame.StatsLine;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.JPanel;

final class EndPanel
extends JPanel {
    private final TextLabel title = new TextLabel("", Theme.bold(52), Theme.TEXT, TextLabel.Align.CENTER);
    private final TextLabel detail = new TextLabel("", Theme.plain(17), Theme.TEXT_DIM, TextLabel.Align.CENTER);
    private final TextLabel stats = new TextLabel("", Theme.plain(15), Theme.TEXT_FAINT, TextLabel.Align.CENTER);
    private final StatsLine runStats = new StatsLine();
    private Runnable restart = () -> {};

    EndPanel() {
        this.setOpaque(false);
        this.setLayout(new GridBagLayout());
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.setOpaque(false);
        jPanel.setPreferredSize(new Dimension(760, 300));
        this.title.setPreferredSize(new Dimension(100, 90));
        this.detail.setPreferredSize(new Dimension(100, 36));
        this.stats.setPreferredSize(new Dimension(100, 34));
        this.runStats.setPreferredSize(new Dimension(100, 28));
        jPanel.add((Component)this.title, "North");
        JPanel jPanel2 = new JPanel(new BorderLayout());
        jPanel2.setOpaque(false);
        jPanel2.add((Component)this.detail, "North");
        jPanel2.add((Component)this.stats, "Center");
        jPanel2.add((Component)this.runStats, "South");
        jPanel.add((Component)jPanel2, "Center");
        FancyButton fancyButton = new FancyButton("\u518d\u6765\u4e00\u5c40", FancyButton.Kind.GOLD);
        fancyButton.onClick(() -> this.restart.run());
        JPanel jPanel3 = new JPanel(new FlowLayout(1, 0, 8));
        jPanel3.setOpaque(false);
        jPanel3.add(fancyButton);
        jPanel.add((Component)jPanel3, "South");
        this.add(jPanel);
    }

    void setRestart(Runnable runnable) {
        this.restart = runnable;
    }

    void show(boolean bl, int n, Hero hero, int n2, long l) {
        this.show(bl, n, hero, n2, l, null);
    }

    void show(boolean bl, int n, Hero hero, int n2, long l, RunStats runStats) {
        boolean bl2;
        boolean bl3 = bl2 = n2 == 12;
        if (bl) {
            this.title.setText("\u901a\u5173");
            this.detail.setText(bl2 ? "\u4f60\u6253\u7a7f\u4e86\u4e00\u5c42\u5168\u90e8 " + n2 + " \u4e2a\u8282\u70b9" : "\u4f60\u6253\u7a7f\u4e86\u5168\u90e8 " + n2 + " \u5173");
            this.stats.setText(hero.name + " \u5269\u4f59\u751f\u547d " + hero.hp + "/" + hero.maxHp + "   \u00b7   \u968f\u673a\u79cd\u5b50 " + l);
        } else {
            this.title.setText("\u5012\u4e0b");
            this.detail.setText(bl2 ? "\u5728\u7b2c " + n + " \u4e2a\u8282\u70b9\u88ab\u51fb\u8d25" : "\u5728\u7b2c " + n + " \u5173\u88ab\u51fb\u8d25");
            this.stats.setText(hero.name + "  \u00b7   " + (bl2 ? "\u968f\u673a\u79cd\u5b50 " + l : EndPanel.enemyName(n) + "  \u00b7   \u968f\u673a\u79cd\u5b50 " + l));
        }
        this.runStats.setText(runStats == null ? "" : runStats.line(hero));
    }

    private static String enemyName(int n) {
        return Enemies.stageName(n);
    }
}

