/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Ease;
import cardgame.Fx;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

final class FlyCardFx
implements Fx {
    private final BufferedImage sprite;
    private final float x0;
    private final float y0;
    private final float x1;
    private final float y1;
    private final double durMs;
    private final double arc;
    private final double rot;
    private final double scaleEnd;
    private double t;

    FlyCardFx(BufferedImage bufferedImage, float f, float f2, float f3, float f4, double d, double d2, double d3, double d4) {
        this.sprite = bufferedImage;
        this.x0 = f;
        this.y0 = f2;
        this.x1 = f3;
        this.y1 = f4;
        this.durMs = d;
        this.arc = d2;
        this.rot = d3;
        this.scaleEnd = d4;
    }

    @Override
    public boolean tick(double d) {
        this.t += d * 33.0;
        return this.t < this.durMs;
    }

    int[] centerForTest() {
        double d = Math.min(1.0, this.t / this.durMs);
        double d2 = Ease.out(d);
        return new int[]{(int)((double)this.x0 + (double)(this.x1 - this.x0) * d2 + (double)(this.sprite.getWidth() / 2)), (int)((double)this.y0 + (double)(this.y1 - this.y0) * d2 - this.arc * Math.sin(Math.PI * d) + (double)(this.sprite.getHeight() / 2))};
    }

    @Override
    public void paint(Graphics2D graphics2D) {
        double d;
        double d2 = Math.min(1.0, this.t / this.durMs);
        double d3 = Ease.out(d2);
        float f = (float)((double)this.x0 + (double)(this.x1 - this.x0) * d3);
        float f2 = (float)((double)this.y0 + (double)(this.y1 - this.y0) * d3 - this.arc * Math.sin(Math.PI * d2));
        double d4 = (1.0 + 0.14 * Math.sin(Math.PI * d2)) * (1.0 + (this.scaleEnd - 1.0) * d3);
        double d5 = d = d2 < 0.62 ? 1.0 : 1.0 - (d2 - 0.62) / 0.38;
        if (d <= 0.0) {
            return;
        }
        AffineTransform affineTransform = graphics2D.getTransform();
        graphics2D.translate((double)f + (double)this.sprite.getWidth() / 2.0, (double)f2 + (double)this.sprite.getHeight() / 2.0);
        graphics2D.rotate(Math.toRadians(this.rot * d3));
        graphics2D.scale(d4, d4);
        graphics2D.setComposite(AlphaComposite.getInstance(3, (float)d));
        graphics2D.drawImage((Image)this.sprite, -this.sprite.getWidth() / 2, -this.sprite.getHeight() / 2, null);
        graphics2D.setComposite(AlphaComposite.SrcOver);
        graphics2D.setTransform(affineTransform);
    }
}

