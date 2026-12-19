/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardSprite;
import cardgame.CardView;
import cardgame.Fx;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.function.Supplier;

final class PileTransferFx
implements Fx {
    static final double DURATION_MS = 300.0;
    final CardView view;
    final boolean drawing;
    private final BufferedImage sprite;
    private final Supplier<Point> from;
    private final Supplier<Point> to;
    private double elapsed;
    private boolean finished;

    PileTransferFx(CardView cardView, boolean bl, Supplier<Point> supplier, Supplier<Point> supplier2, int n) {
        this.view = cardView;
        this.drawing = bl;
        this.from = supplier;
        this.to = supplier2;
        this.sprite = CardSprite.make(cardView.card(), null, 0.0f);
        this.elapsed = -n;
        if (bl) {
            cardView.setInTransit(true);
        }
    }

    double progress() {
        return Math.max(0.0, Math.min(1.0, this.elapsed / 300.0));
    }

    private double eased() {
        double d = this.progress();
        return d * d * (3.0 - 2.0 * d);
    }

    double scale() {
        return this.drawing ? 0.24 + 0.76 * this.eased() : 1.0 - 0.76 * this.eased();
    }

    double rotation() {
        return this.drawing ? -250.0 * (1.0 - this.eased()) : 250.0 * this.eased();
    }

    Point center() {
        Point point = this.from.get();
        Point point2 = this.to.get();
        double d = this.eased();
        return new Point((int)Math.round((double)point.x + (double)(point2.x - point.x) * d), (int)Math.round((double)point.y + (double)(point2.y - point.y) * d - 65.0 * Math.sin(Math.PI * this.progress())));
    }

    void finish() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        if (this.drawing) {
            this.view.setInTransit(false);
            this.view.repaint();
        }
    }

    @Override
    public boolean tick(double d) {
        this.elapsed += Math.max(0.0, d) * 33.0;
        if (this.elapsed >= 300.0) {
            this.finish();
            return false;
        }
        return true;
    }

    @Override
    public void paint(Graphics2D graphics2D) {
        if (this.elapsed < 0.0 || this.finished) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        Point point = this.center();
        graphics2D2.translate(point.x, point.y);
        graphics2D2.rotate(Math.toRadians(this.rotation()));
        graphics2D2.scale(this.scale(), this.scale());
        if (!this.drawing && this.progress() > 0.85) {
            graphics2D2.setComposite(AlphaComposite.SrcOver.derive((float)((1.0 - this.progress()) / 0.15)));
        }
        graphics2D2.drawImage((Image)this.sprite, -this.sprite.getWidth() / 2, -this.sprite.getHeight() / 2, null);
        graphics2D2.dispose();
    }
}

