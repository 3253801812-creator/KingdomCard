/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.NightBackground;
import cardgame.PanelFrame;
import cardgame.Theme;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

final class SceneArt {
    private static final Map<String, BufferedImage> SOURCES = new HashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();
    private static final Map<String, FrameImage> FRAMES = new LinkedHashMap<String, FrameImage>(4, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, FrameImage> entry) {
            return this.size() > 3;
        }
    };

    private SceneArt() {
    }

    static void paint(Graphics2D graphics2D, String string, int n, int n2) {
        SceneArt.paintFrame(graphics2D, string, n, n2, NightBackground.currentFrame());
    }

    static void paintFrame(Graphics2D graphics2D, String string, int n, int n2, int n3) {
        if (n <= 0 || n2 <= 0) {
            return;
        }
        BufferedImage bufferedImage = SOURCES.get(string);
        if (bufferedImage == null && (bufferedImage = ArtAssets.load((String)(string.startsWith("events/") ? string : "backgrounds/" + string) + ".png")) != null) {
            SOURCES.put(string, bufferedImage);
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        if (bufferedImage == null) {
            graphics2D2.setColor(new Color(2568507));
            graphics2D2.fillRect(0, 0, n, n2);
            graphics2D2.dispose();
            return;
        }
        BufferedImage bufferedImage2 = SCALED.get(string);
        if (bufferedImage2 == null || bufferedImage2.getWidth() != n || bufferedImage2.getHeight() != n2) {
            bufferedImage2 = new BufferedImage(n, n2, 1);
            Graphics2D graphics2D3 = bufferedImage2.createGraphics();
            graphics2D3.setRenderingHint(RenderingHints.KEY_INTERPOLATION, "selection-stage".equals(string) ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            double d = Math.max((double)n / (double)bufferedImage.getWidth(), (double)n2 / (double)bufferedImage.getHeight());
            int n4 = (int)Math.ceil((double)bufferedImage.getWidth() * d);
            int n5 = (int)Math.ceil((double)bufferedImage.getHeight() * d);
            graphics2D3.drawImage(bufferedImage, (n - n4) / 2, (n2 - n5) / 2, n4, n5, null);
            graphics2D3.dispose();
            SCALED.put(string, bufferedImage2);
        }
        int n6 = Math.floorMod(n3, 192);
        FrameImage frameImage = FRAMES.get(string);
        if (frameImage == null || frameImage.image.getWidth() != n || frameImage.image.getHeight() != n2) {
            frameImage = new FrameImage(n, n2);
            FRAMES.put(string, frameImage);
        }
        if (frameImage.frame != n6) {
            Graphics2D graphics2D4 = frameImage.image.createGraphics();
            Theme.aa(graphics2D4);
            graphics2D4.drawImage((Image)bufferedImage2, 0, 0, null);
            NightBackground.paint(graphics2D4, string, n, n2, n6);
            graphics2D4.drawImage((Image)frameImage.shade, 0, 0, null);
            graphics2D4.dispose();
            frameImage.frame = n6;
        }
        graphics2D2.drawImage((Image)frameImage.image, 0, 0, null);
        graphics2D2.dispose();
    }

    static void parchment(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        if (n3 <= 0 || n4 <= 0) {
            return;
        }
        graphics2D.setColor(new Color(21, 25, 29, 208));
        graphics2D.fillRoundRect(n, n2, n3, n4, 10, 10);
        graphics2D.setColor(new Color(164, 136, 86, 125));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 10, 10);
        PanelFrame.paint(graphics2D, n, n2, n3 - 1, n4 - 1, Theme.BORDER, PanelFrame.Style.GOLD);
    }

    private static final class FrameImage {
        final BufferedImage image;
        final BufferedImage shade;
        int frame = -1;

        FrameImage(int n, int n2) {
            this.image = new BufferedImage(n, n2, 1);
            this.shade = new BufferedImage(n, n2, 3);
            Graphics2D graphics2D = this.shade.createGraphics();
            graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, new Color(8, 12, 20, 45), 0.0f, n2, new Color(8, 12, 20, 85)));
            graphics2D.fillRect(0, 0, n, n2);
            graphics2D.dispose();
        }
    }
}

