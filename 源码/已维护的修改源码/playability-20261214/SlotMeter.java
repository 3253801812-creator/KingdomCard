/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Hero;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

final class SlotMeter
extends JComponent {
    private Hero hero;
    private String signature = "";

    SlotMeter() {
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(420, 64));
    }

    void setHero(Hero hero) {
        this.hero = hero;
        if (hero == null) {
            this.repaint();
            return;
        }
        String string = hero.effectiveAttackCap() - hero.playedAttacks + "/" + hero.effectiveAttackCap() + "," + (hero.effectiveFunctionCap() - hero.playedFunctions) + "/" + hero.effectiveFunctionCap()+":"+hero.freePlayThisTurn+":"+hero.hasEquipEffect(EquipEffect.HERMES_FEATHER);
        if (!string.equals(this.signature)) {
            this.signature = string;
            this.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        String string = hero!=null && hero.freePlayThisTurn ? "阿努比斯天平  ·  本回合免槽"
            : (hero!=null && hero.hasEquipEffect(EquipEffect.HERMES_FEATHER) ? "赫耳墨斯之羽  ·  攻击免槽，伤害减半" : "本回合剩余槽位");
        Theme.textCenter(graphics2D, string, n / 2, 15, Theme.plain(13), Theme.TEXT_FAINT);
        if (this.hero == null) {
            graphics2D.dispose();
            return;
        }
        int n2 = 2;
        int n3 = n / n2;
        int n4 = this.hero.effectiveAttackCap();
        int n5 = this.hero.effectiveFunctionCap();
        this.drawGroup(graphics2D, 0 * n3, n3, "攻击", n4 - this.hero.playedAttacks, n4, Theme.TYPE_ATTACK);
        this.drawGroup(graphics2D, 1 * n3, n3, "功能", n5 - this.hero.playedFunctions, n5, Theme.TYPE_FUNCTION);
        graphics2D.dispose();
    }

    int attackSlotsForTest() {
        return this.hero == null ? 0 : this.hero.effectiveAttackCap();
    }

    int functionSlotsForTest() {
        return this.hero == null ? 0 : this.hero.effectiveFunctionCap();
    }

    private void drawGroup(Graphics2D graphics2D, int n, int n2, String string, int n3, int n4, Color color) {
        int n5 = n + n2 / 2;
        Theme.textCenter(graphics2D, string+"  "+Math.max(0,n3)+" / "+Math.max(0,n4), n5, 36, Theme.bold(14), n3>0?Theme.TEXT:Theme.TEXT_DIM);
        int n6 = Math.max(0, n4);
        if (n6 == 0) {
            return;
        }
        int n7 = Math.min(24, Math.max(1, (n2 - 16) / n6));
        int n8 = Math.min(18, n7);
        int n9 = n5 - ((n6 - 1) * n7 + n8) / 2;
        for (int i = 0; i < n6; ++i) {
            this.drawFlame(graphics2D, n9 + i * n7, 43, n8, 20, i < n3, color);
        }
    }

    private void drawFlame(Graphics2D graphics2D, int n, int n2, int n3, int n4, boolean bl, Color color) {
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.translate(n, n2);
        graphics2D2.scale((double)n3 / 18.0, (double)n4 / 22.0);
        Path2D.Double double_ = new Path2D.Double();
        ((Path2D)double_).moveTo(10.0, 0.0);
        ((Path2D)double_).curveTo(12.0, 7.0, 5.0, 7.0, 12.0, 12.0);
        ((Path2D)double_).curveTo(14.0, 10.0, 15.0, 7.0, 14.0, 6.0);
        ((Path2D)double_).curveTo(22.0, 16.0, 16.0, 22.0, 9.0, 22.0);
        ((Path2D)double_).curveTo(0.0, 22.0, -2.0, 15.0, 4.0, 8.0);
        ((Path2D)double_).curveTo(3.0, 13.0, 6.0, 13.0, 6.0, 10.0);
        ((Path2D)double_).curveTo(5.0, 6.0, 10.0, 4.0, 10.0, 0.0);
        Color color2 = color.equals(Theme.TYPE_ATTACK) ? new Color(16765812) : new Color(10219258);
        graphics2D2.setPaint(new GradientPaint(0.0f, 0.0f, bl ? color2 : new Color(5857642), 0.0f, 22.0f, bl ? color : new Color(2436149)));
        graphics2D2.fill(double_);
        graphics2D2.setColor(bl ? Theme.mix(color, color2, 0.6) : new Color(6972512));
        graphics2D2.draw(double_);
        if (bl) {
            Path2D.Double double_2 = new Path2D.Double();
            ((Path2D)double_2).moveTo(9.0, 10.0);
            ((Path2D)double_2).curveTo(10.0, 15.0, 15.0, 17.0, 10.0, 20.0);
            ((Path2D)double_2).curveTo(4.0, 21.0, 5.0, 16.0, 9.0, 10.0);
            graphics2D2.setColor(color2);
            graphics2D2.fill(double_2);
        }
        graphics2D2.dispose();
    }
}

