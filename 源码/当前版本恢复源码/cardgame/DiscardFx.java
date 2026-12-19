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
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

final class DiscardFx
implements Fx {
    private final BufferedImage sprite;
    private final float x;
    private final float y;
    private final double durMs;
    private final String label;
    private double t;

    DiscardFx(BufferedImage bufferedImage, float f, float f2, double d, String string) {
        this.sprite = bufferedImage;
        this.x = f;
        this.y = f2;
        this.durMs = d;
        this.label = string;
    }

    @Override
    public boolean tick(double d) {
        this.t += d * 33.0;
        return this.t < this.durMs;
    }

    @Override
    public void paint(Graphics2D graphics2D) {
        double d;
        double d2 = Math.min(1.0, this.t / this.durMs);
        double d3 = Ease.out(d2);
        double d4 = 1.0 - 0.28 * d3;
        double d5 = d = d2 < 0.45 ? 1.0 : 1.0 - (d2 - 0.45) / 0.55;
        if (d > 0.0) {
            AffineTransform affineTransform = graphics2D.getTransform();
            graphics2D.translate((double)this.x + (double)this.sprite.getWidth() / 2.0, (double)this.y + (double)this.sprite.getHeight() / 2.0 + 46.0 * d3);
            graphics2D.rotate(Math.toRadians(-6.0 * d3));
            graphics2D.scale(d4, d4);
            graphics2D.setComposite(AlphaComposite.getInstance(3, (float)d));
            graphics2D.drawImage((Image)this.sprite, -this.sprite.getWidth() / 2, -this.sprite.getHeight() / 2, null);
            graphics2D.setComposite(AlphaComposite.SrcOver);
            graphics2D.setTransform(affineTransform);
            if (this.label != null) {
                float f = (float)((double)(this.y - 10.0f) - 26.0 * d3);
                double d6 = d2 < 0.6 ? 1.0 : 1.0 - (d2 - 0.6) / 0.4;
                graphics2D.setComposite(AlphaComposite.getInstance(3, (float)Math.max(0.0, d6)));
                Theme.textCenterShadow(graphics2D, this.label, (int)((double)this.x + (double)this.sprite.getWidth() / 2.0), (int)f, Theme.bold(17), new Color(0xFF6B6B));
                graphics2D.setComposite(AlphaComposite.SrcOver);
            }
        }
    }
}

