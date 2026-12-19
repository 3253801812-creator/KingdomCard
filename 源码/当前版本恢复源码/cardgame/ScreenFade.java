/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.AnimPump;
import cardgame.Settings;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.function.LongSupplier;
import javax.swing.JComponent;

final class ScreenFade
extends JComponent {
    static final int DEFAULT_MS = 500;
    private BufferedImage snapshot;
    private long startedAt;
    private int durationMs = 500;
    private AnimPump timer;
    private final LongSupplier clock;

    ScreenFade() {
        this(System::currentTimeMillis);
    }

    ScreenFade(LongSupplier longSupplier) {
        this.clock = longSupplier;
        this.setOpaque(false);
        this.setVisible(false);
    }

    @Override
    public boolean contains(int n, int n2) {
        return false;
    }

    void play(BufferedImage bufferedImage) {
        this.play(bufferedImage, 500);
    }

    void play(BufferedImage bufferedImage, int n) {
        if (bufferedImage == null) {
            return;
        }
        this.stopTimer();
        this.snapshot = bufferedImage;
        this.durationMs = Math.max(1, n);
        this.startedAt = this.clock.getAsLong();
        this.setVisible(true);
        this.repaint();
        this.timer = new AnimPump(Settings.uiFps, new AnimPump.Frame(){

            @Override
            public void run(double d) {
                if (ScreenFade.this.progress() >= 1.0) {
                    ScreenFade.this.stopTimer();
                    ScreenFade.this.setVisible(false);
                    ScreenFade.this.snapshot = null;
                }
                ScreenFade.this.repaint();
            }
        });
        this.timer.start();
    }

    double progress() {
        if (this.snapshot == null) {
            return 1.0;
        }
        double d = (double)(this.clock.getAsLong() - this.startedAt) / (double)this.durationMs;
        return d < 0.0 ? 0.0 : (d > 1.0 ? 1.0 : d);
    }

    float alpha() {
        double d = this.progress();
        return (float)Math.max(0.0, 1.0 - d * d * (3.0 - 2.0 * d));
    }

    private void stopTimer() {
        if (this.timer != null) {
            this.timer.stop();
            this.timer = null;
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (this.snapshot == null) {
            return;
        }
        float f = this.alpha();
        if (f <= 0.004f) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        graphics2D.setComposite(AlphaComposite.getInstance(3, f));
        graphics2D.drawImage(this.snapshot, 0, 0, this.getWidth(), this.getHeight(), null);
        graphics2D.dispose();
    }

    float alphaForTest() {
        return this.alpha();
    }

    boolean activeForTest() {
        return this.active();
    }

    boolean active() {
        return this.snapshot != null && this.isVisible();
    }
}

