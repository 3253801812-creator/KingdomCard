package cardgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Component;
import java.util.Map;
import java.util.WeakHashMap;

/** Presentation only: the engine and input queue never wait for hit-stop. */
final class HitFeedback {
    private static final double FRAME_MS = 1000.0 / 120.0;
    private static final Map<Object, HitFeedback> STATES = new WeakHashMap<>();
    private boolean armed;
    private double wait = -1;
    private double hold;
    private double flash;
    private double shake;
    private double phase;
    private int holdFrames;
    private int flashFrames;
    private int amplitude;

    private static HitFeedback state(Object panel) {
        return STATES.computeIfAbsent(panel, key -> new HitFeedback());
    }

    static void arm(Object panel, Card card, boolean discard) {
        if (discard || card == null || card.type != CardType.ATTACK || !card.targetsFoe()) return;
        HitFeedback s = state(panel);
        s.armed = true;
        boolean heavy = card.damage >= 10 || CardIds.ELEPHANT_STOMP.equals(card.id);
        s.holdFrames = heavy ? 9 : 6;
        s.flashFrames = heavy ? 3 : 2;
        s.amplitude = heavy ? 16 : 12;
    }

    static double schedule(Object panel, double delay, double oldAmplitude) {
        HitFeedback s = state(panel);
        if (!s.armed) return oldAmplitude;
        s.armed = false;
        s.wait = Math.max(0, delay);
        return 0; // Avoid adding the old 7px shake to the requested 12–16px envelope.
    }

    static double tick(Object panel, double k) {
        HitFeedback s = state(panel);
        double dt = Math.max(0, Math.min(100, k * 33.0));
        double stopped = Math.min(dt, s.hold);
        s.hold = Math.max(0, s.hold - dt);
        s.flash = Math.max(0, s.flash - dt);
        s.shake = Math.max(0, s.shake - dt);
        s.phase += dt;
        if (s.wait >= 0) {
            s.wait -= dt;
            if (s.wait <= 0) {
                s.wait = -1;
                s.hold = s.holdFrames * FRAME_MS;
                s.flash = s.flashFrames * FRAME_MS;
                s.shake = 150;
                stopped = dt;
            }
        }
        if (s.hold > 0 || s.flash > 0 || s.shake > 0 || stopped > 0)
            ((Component) panel).repaint();
        return k <= 0 ? 0 : k * Math.max(0, 1 - stopped / Math.max(.001, dt));
    }

    static void translate(Object panel, Graphics2D g) {
        HitFeedback s = state(panel);
        if (s.shake <= 0) return;
        double amount = s.amplitude * Math.min(1, s.shake / 100.0);
        double angle = s.phase * .43;
        // The vector magnitude, rather than each axis, is bounded by the amplitude.
        g.translate(Math.rint(Math.cos(angle) * amount), Math.rint(Math.sin(angle) * amount));
    }

    static void paint(Object panel, Graphics2D g) {
        HitFeedback s = state(panel);
        if (s.flash <= 0) return;
        Component c = (Component) panel;
        Graphics2D overlay = (Graphics2D) g.create();
        overlay.setColor(new Color(255, 255, 255, 155));
        overlay.fillRect(-20, -20, c.getWidth() + 40, c.getHeight() + 40);
        overlay.dispose();
    }
}
