/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Ease;
import cardgame.Fx;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

final class ImpactFx
implements Fx {
    private final float x;
    private final float y;
    private final float w;
    private final float h;
    private final Color color;
    private final double delayMs;
    private final double durMs;
    private final boolean forward;
    private double t;

    ImpactFx(float f, float f2, float f3, float f4, Color color, double d, double d2, boolean bl) {
        this.x = f;
        this.y = f2;
        this.w = f3;
        this.h = f4;
        this.color = color;
        this.delayMs = d;
        this.durMs = d2;
        this.forward = bl;
    }

    @Override
    public boolean tick(double d) {
        this.t += d * 33.0;
        return this.t < this.delayMs + this.durMs;
    }

    @Override
    public void paint(Graphics2D graphics2D) {
        double d = (this.t - this.delayMs) / this.durMs;
        if (d < 0.0) {
            return;
        }
        if (d > 1.0) {
            d = 1.0;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        int n = (int)(this.x + this.w / 2.0f);
        int n2 = (int)(this.y + this.h / 2.0f);
        double d2 = 1.0 - d;
        double d3 = Math.max(0.0, 1.0 - d / 0.35);
        if (d3 > 0.0) {
            graphics2D2.setColor(new Color(255, 255, 255, (int)(110.0 * d3)));
            Theme.roundFill(graphics2D2, (int)this.x, (int)this.y, (int)this.w, (int)this.h, 16, new Color(255, 255, 255, (int)(110.0 * d3)));
        }
        int n3 = (int)((double)Math.min(this.w, this.h) * 0.3 + (double)Math.min(this.w, this.h) * 0.55 * Ease.out(d));
        graphics2D2.setComposite(AlphaComposite.getInstance(3, (float)Math.max(0.0, d2 * 0.85)));
        graphics2D2.setColor(Theme.mix(this.color, Color.WHITE, 0.45));
        graphics2D2.setStroke(new BasicStroke((float)(2.0 + 5.0 * d2)));
        graphics2D2.drawOval(n - n3, n2 - n3, n3 * 2, n3 * 2);
        this.slash(graphics2D2, d, 0.0, 0.45, this.forward);
        this.slash(graphics2D2, d, 0.16, 0.62, !this.forward);
        double d4 = Math.min(1.0, d / 0.5);
        if (d4 < 1.0) {
            int n4 = 10;
            double d5 = (double)Math.min(this.w, this.h) * 0.28;
            graphics2D2.setComposite(AlphaComposite.getInstance(3, (float)Math.max(0.0, (1.0 - d4) * 0.8)));
            graphics2D2.setStroke(new BasicStroke((float)(3.5 * (1.0 - d4) + 1.0)));
            graphics2D2.setColor(Theme.mix(this.color, Color.WHITE, 0.6));
            for (int i = 0; i < n4; ++i) {
                double d6 = (double)i * (Math.PI * 2 / (double)n4) + 0.35;
                double d7 = d5 * (0.35 + 0.65 * d4);
                double d8 = d7 + 10.0 + 26.0 * (1.0 - d4);
                graphics2D2.drawLine((int)((double)n + Math.cos(d6) * d7), (int)((double)n2 + Math.sin(d6) * d7 * 0.72), (int)((double)n + Math.cos(d6) * d8), (int)((double)n2 + Math.sin(d6) * d8 * 0.72));
            }
        }
        graphics2D2.dispose();
    }

    private void slash(Graphics2D graphics2D, double d, double d2, double d3, boolean bl) {
        if (d < d2 || d > d3) {
            return;
        }
        double d4 = (d - d2) / Math.max(1.0E-4, d3 - d2);
        double d5 = 1.0 - d4;
        graphics2D.setComposite(AlphaComposite.getInstance(3, (float)Math.max(0.0, d5)));
        int n = (int)((double)this.x + (double)this.w * (bl ? 0.06 : 0.94));
        int n2 = (int)((double)this.x + (double)this.w * (bl ? 0.94 : 0.06));
        int n3 = (int)((double)this.y + (double)this.h * 0.92);
        int n4 = (int)((double)this.y + (double)this.h * 0.08);
        graphics2D.setColor(new Color(255, 255, 255, 235));
        graphics2D.setStroke(new BasicStroke((float)(2.0 + 9.0 * d5)));
        graphics2D.drawLine(n, n3, n2, n4);
        graphics2D.setColor(Theme.mix(this.color, Color.WHITE, 0.2));
        graphics2D.setStroke(new BasicStroke((float)(1.0 + 4.0 * d5)));
        graphics2D.drawLine(n, n3 - 8, n2, n4 - 8);
    }
}

