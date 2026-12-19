/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.AnimPump;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import javax.swing.JComponent;

final class NightBackground {
    static final int FPS = 24;
    static final int LOOP_FRAMES = 192;
    private static final Map<JComponent, Boolean> VIEWERS = new WeakHashMap<JComponent, Boolean>();
    private static final BufferedImage MIST = NightBackground.createMist();
    private static final BufferedImage LAMPLIGHT = NightBackground.createLamplight();
    private static AnimPump pump;
    private static long started;
    private static int frame;
    private static final Map<String, BufferedImage> RESIZED;

    private static BufferedImage resized(String string, BufferedImage bufferedImage, int n, int n2) {
        String string2 = string + ":" + n + ":" + n2;
        BufferedImage bufferedImage2 = RESIZED.get(string2);
        if (bufferedImage2 == null) {
            bufferedImage2 = new BufferedImage(n, n2, 3);
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            graphics2D.drawImage(bufferedImage, 0, 0, n, n2, null);
            graphics2D.dispose();
            RESIZED.put(string2, bufferedImage2);
        }
        return bufferedImage2;
    }

    private NightBackground() {
    }

    static void watch(JComponent jComponent) {
        if (VIEWERS.put(jComponent, Boolean.TRUE) != null) {
            return;
        }
        jComponent.addHierarchyListener(hierarchyEvent -> {
            if ((hierarchyEvent.getChangeFlags() & 6L) != 0L) {
                NightBackground.updatePump();
            }
        });
        NightBackground.updatePump();
    }

    private static void updatePump() {
        boolean bl = VIEWERS.keySet().stream().anyMatch(Component::isShowing);
        if (bl && pump == null) {
            started = System.nanoTime();
            pump = new AnimPump(24, d -> NightBackground.advance());
            pump.start();
        } else if (!bl && pump != null) {
            pump.stop();
            pump = null;
        }
    }

    private static void advance() {
        if (pump == null) {
            return;
        }
        int n = NightBackground.frameAt(System.nanoTime() - started);
        if (frame == n) {
            return;
        }
        frame = n;
        for (JComponent jComponent : VIEWERS.keySet()) {
            if (!jComponent.isShowing()) continue;
            jComponent.repaint();
        }
    }

    static void refreshVisible(JComponent jComponent) {
        if (!jComponent.isShowing()) {
            return;
        }
        NightBackground.updatePump();
        NightBackground.advance();
    }

    static int frameAt(long l) {
        long l2 = 8000000000L;
        return (int)(Math.floorMod(l, l2) * 24L / 1000000000L);
    }

    static int currentFrame() {
        return frame;
    }

    static boolean isRunning() {
        return pump != null;
    }

    static void paint(Graphics2D graphics2D, String string, int n, int n2, int n3) {
        int n4;
        int n5;
        int n6;
        double d;
        int n7;
        if (n <= 0 || n2 <= 0) {
            return;
        }
        double d2 = (double)Math.floorMod(n3, 192) * Math.PI * 2.0 / 192.0;
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        for (n7 = 0; n7 < 3; ++n7) {
            d = d2 + (double)n7 * 2.1;
            n6 = (int)Math.round((double)n * (0.15 + (double)n7 * 0.33 + 0.18 * Math.sin(d)));
            n5 = (int)Math.round((double)n2 * (0.7 + (double)n7 * 0.07 + 0.025 * Math.cos(d)));
            n4 = (int)Math.round((double)n * 0.84);
            int n8 = Math.max(1, n2 / 4);
            graphics2D2.drawImage((Image)NightBackground.resized("mist", MIST, n4, n8), n6 - n4 / 2, n5 - n8 / 2, null);
        }
        for (n7 = 0; n7 < 32; ++n7) {
            d = d2 + (double)n7 * 2.39996;
            n6 = (int)Math.round((double)n * (0.5 + 0.46 * Math.sin((double)n7 * 7.13 + 0.14 * Math.sin(d2))));
            n5 = (int)Math.round((double)n2 * (0.2 + (double)(n7 % 7) * 0.1 + 0.055 * Math.cos(d)));
            n4 = (int)Math.round(65.0 + 90.0 * (0.5 + 0.5 * Math.sin(d)));
            graphics2D2.setColor(new Color(161, 196, 232, n4));
            graphics2D2.fillOval(n6, n5, 3 + n7 % 3, 3 + n7 % 3);
        }
        double d3 = 0.5 + 0.5 * Math.sin(d2 * 4.0);
        NightBackground.paintLamplight(graphics2D2, string, n, n2, d2);
        graphics2D2.setColor(new Color(130, 167, 214, (int)Math.round(2.0 + d3 * 3.0)));
        graphics2D2.fillRect(0, 0, n, n2);
        graphics2D2.dispose();
    }

    private static void paintLamplight(Graphics2D graphics2D, String string, int n, int n2, double d) {
        double[] dArray;
        switch (string) {
            case "exterior": {
                dArray = new double[]{0.23, 0.56, 0.5, 0.57};
                break;
            }
            case "gate": {
                dArray = new double[]{0.41, 0.37, 0.59, 0.37};
                break;
            }
            case "interior": {
                dArray = new double[]{0.03, 0.36, 0.96, 0.36};
                break;
            }
            case "events/old_merchant": {
                dArray = new double[]{0.2, 0.3, 0.55, 0.4};
                break;
            }
            case "events/grindstone": {
                dArray = new double[]{0.92, 0.44};
                break;
            }
            default: {
                return;
            }
        }
        Object object = (Graphics2D)graphics2D.create();
        int n3 = Math.max(12, n / 18);
        for (int i = 0; i < dArray.length; i += 2) {
            float f = (float)(0.3 + 0.35 * (0.5 + 0.5 * Math.sin(d * 5.0 + (double)i)));
            ((Graphics2D)object).setComposite(AlphaComposite.SrcOver.derive(f));
            ((Graphics)object).drawImage(NightBackground.resized("lamp", LAMPLIGHT, n3, n3), (int)(dArray[i] * (double)n) - n3 / 2, (int)(dArray[i + 1] * (double)n2) - n3 / 2, null);
        }
        ((Graphics)object).dispose();
    }

    private static BufferedImage createLamplight() {
        BufferedImage bufferedImage = new BufferedImage(64, 64, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.setPaint(new RadialGradientPaint(32.0f, 32.0f, 31.0f, new float[]{0.0f, 0.3f, 1.0f}, new Color[]{new Color(255, 186, 85, 45), new Color(233, 138, 42, 18), new Color(233, 138, 42, 0)}));
        graphics2D.fillRect(0, 0, 64, 64);
        graphics2D.dispose();
        return bufferedImage;
    }

    private static BufferedImage createMist() {
        BufferedImage bufferedImage = new BufferedImage(256, 96, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.scale(1.0, 0.375);
        graphics2D.setPaint(new RadialGradientPaint(128.0f, 128.0f, 127.0f, new float[]{0.0f, 0.45f, 1.0f}, new Color[]{new Color(125, 161, 202, 90), new Color(93, 130, 176, 42), new Color(93, 130, 176, 0)}));
        graphics2D.fillRect(0, 0, 256, 256);
        graphics2D.dispose();
        return bufferedImage;
    }

    static {
        RESIZED = new LinkedHashMap<String, BufferedImage>(8, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> entry) {
                return this.size() > 8;
            }
        };
    }
}

