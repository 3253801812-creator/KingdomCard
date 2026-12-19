/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.SwingUtilities;

final class AnimPump {
    private final int fps;
    private final Frame frame;
    private final AtomicBoolean pending = new AtomicBoolean();
    private volatile boolean running = true;
    private Thread thread;
    private long lastFrameNanos;

    AnimPump(int n, Frame frame) {
        this.fps = Math.max(1, n);
        this.frame = frame;
    }

    void start() {
        this.thread = new Thread(new Runnable(){

            @Override
            public void run() {
                AnimPump.this.loop();
            }
        }, "anim-pump");
        this.thread.setDaemon(true);
        this.thread.start();
    }

    void stop() {
        this.running = false;
        if (this.thread != null) {
            this.thread.interrupt();
        }
    }

    private void loop() {
        long l = 1000000000L / (long)this.fps;
        long l2 = System.nanoTime();
        while (this.running) {
            long l3 = (l2 += l) - System.nanoTime();
            if (l3 > 0L) {
                long l4 = l3 / 1000000L;
                if (l4 > 0L) {
                    try {
                        Thread.sleep(l4);
                    }
                    catch (InterruptedException interruptedException) {
                        return;
                    }
                }
            } else {
                l2 = System.nanoTime();
            }
            this.post();
        }
    }

    private void post() {
        if (!this.pending.compareAndSet(false, true)) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable(){

            @Override
            public void run() {
                AnimPump.this.pending.set(false);
                long l = System.nanoTime();
                double d = AnimPump.this.lastFrameNanos == 0L ? 1000.0 / (double)AnimPump.this.fps : (double)(l - AnimPump.this.lastFrameNanos) / 1000000.0;
                AnimPump.this.lastFrameNanos = l;
                if (d < 1.0) {
                    d = 1.0;
                }
                if (d > 132.0) {
                    d = 132.0;
                }
                AnimPump.this.frame.run(d / 33.0);
            }
        });
    }

    static interface Frame {
        public void run(double var1);
    }
}

