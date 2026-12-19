/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Ease;
import cardgame.Fx;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

final class HaloFx
implements Fx {
    private final float x;
    private final float y;
    private final float w;
    private final float h;
    private final Color color;
    private final double durMs;
    private double t;

    HaloFx(float f, float f2, float f3, float f4, Color color, double d) {
        this.x = f;
        this.y = f2;
        this.w = f3;
        this.h = f4;
        this.color = color;
        this.durMs = d;
    }

    @Override
    public boolean tick(double d) {
        this.t += d * 33.0;
        return this.t < this.durMs;
    }

    @Override
    public void paint(Graphics2D graphics2D) {
        double d = Math.min(1.0, this.t / this.durMs);
        double d2 = Ease.out(d);
        int n = (int)(6.0 + 22.0 * d2);
        double d3 = 1.0 - d;
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setComposite(AlphaComposite.getInstance(3, (float)Math.max(0.0, d3 * 0.9)));
        Theme.roundFill(graphics2D2, (int)this.x - n, (int)this.y - n, (int)this.w + n * 2, (int)this.h + n * 2, 20, Theme.alpha(this.color, (int)(70.0 * d3)));
        Theme.roundOutline(graphics2D2, (int)this.x - n, (int)this.y - n, (int)this.w + n * 2, (int)this.h + n * 2, 20, Theme.alpha(this.color, 255), (float)(2.0 + 2.0 * (1.0 - d)));
        graphics2D2.dispose();
    }
}

