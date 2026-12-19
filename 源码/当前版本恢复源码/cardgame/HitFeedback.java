/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardType;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.util.Map;
import java.util.WeakHashMap;

final class HitFeedback {
    private static final double FRAME_MS = 8.333333333333334;
    private static final Map<Object, HitFeedback> STATES = new WeakHashMap<Object, HitFeedback>();
    private boolean armed;
    private double wait = -1.0;
    private double hold;
    private double flash;
    private double shake;
    private double phase;
    private int holdFrames;
    private int flashFrames;
    private int amplitude;

    HitFeedback() {
    }

    private static HitFeedback state(Object object2) {
        return STATES.computeIfAbsent(object2, object -> new HitFeedback());
    }

    static void arm(Object object, Card card, boolean bl) {
        if (bl || card == null || card.type != CardType.ATTACK || !card.targetsFoe()) {
            return;
        }
        HitFeedback hitFeedback = HitFeedback.state(object);
        hitFeedback.armed = true;
        boolean bl2 = card.damage >= 10 || "053".equals(card.id);
        hitFeedback.holdFrames = bl2 ? 9 : 6;
        hitFeedback.flashFrames = bl2 ? 3 : 2;
        hitFeedback.amplitude = bl2 ? 16 : 12;
    }

    static double schedule(Object object, double d, double d2) {
        HitFeedback hitFeedback = HitFeedback.state(object);
        if (!hitFeedback.armed) {
            return d2;
        }
        hitFeedback.armed = false;
        hitFeedback.wait = Math.max(0.0, d);
        return 0.0;
    }

    static double tick(Object object, double d) {
        HitFeedback hitFeedback = HitFeedback.state(object);
        double d2 = Math.max(0.0, Math.min(100.0, d * 33.0));
        double d3 = Math.min(d2, hitFeedback.hold);
        hitFeedback.hold = Math.max(0.0, hitFeedback.hold - d2);
        hitFeedback.flash = Math.max(0.0, hitFeedback.flash - d2);
        hitFeedback.shake = Math.max(0.0, hitFeedback.shake - d2);
        hitFeedback.phase += d2;
        if (hitFeedback.wait >= 0.0) {
            hitFeedback.wait -= d2;
            if (hitFeedback.wait <= 0.0) {
                hitFeedback.wait = -1.0;
                hitFeedback.hold = (double)hitFeedback.holdFrames * 8.333333333333334;
                hitFeedback.flash = (double)hitFeedback.flashFrames * 8.333333333333334;
                hitFeedback.shake = 150.0;
                d3 = d2;
            }
        }
        if (hitFeedback.hold > 0.0 || hitFeedback.flash > 0.0 || hitFeedback.shake > 0.0 || d3 > 0.0) {
            ((Component)object).repaint();
        }
        return d <= 0.0 ? 0.0 : d * Math.max(0.0, 1.0 - d3 / Math.max(0.001, d2));
    }

    static void translate(Object object, Graphics2D graphics2D) {
        HitFeedback hitFeedback = HitFeedback.state(object);
        if (hitFeedback.shake <= 0.0) {
            return;
        }
        double d = (double)hitFeedback.amplitude * Math.min(1.0, hitFeedback.shake / 100.0);
        double d2 = hitFeedback.phase * 0.43;
        graphics2D.translate(Math.rint(Math.cos(d2) * d), Math.rint(Math.sin(d2) * d));
    }

    static void paint(Object object, Graphics2D graphics2D) {
        HitFeedback hitFeedback = HitFeedback.state(object);
        if (hitFeedback.flash <= 0.0) {
            return;
        }
        Component component = (Component)object;
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setColor(new Color(255, 255, 255, 155));
        graphics2D2.fillRect(-20, -20, component.getWidth() + 40, component.getHeight() + 40);
        graphics2D2.dispose();
    }
}

