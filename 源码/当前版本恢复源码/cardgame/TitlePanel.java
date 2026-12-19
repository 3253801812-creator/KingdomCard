/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.SceneArt;
import cardgame.Settings;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

final class TitlePanel
extends JPanel {
    private static final String[] TITLE_FONTS = new String[]{"Castellar", "Copperplate Gothic Bold", "Trajan Pro", "Goudy Old Style", "Baskerville Old Face", "Palatino Linotype", "Georgia"};
    private static final String[] SMALL_FONTS = new String[]{"Palatino Linotype", "Goudy Old Style", "Georgia", "Cambria"};
    private static final Set<String> AVAILABLE = new HashSet<String>();
    private Runnable onStart;
    private Runnable onCompendium;
    private double phase;
    private Rectangle titleBounds = new Rectangle();

    TitlePanel() {
        this.setOpaque(false);
        this.setFocusable(true);
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mousePressed(MouseEvent mouseEvent) {
                if (TitlePanel.this.onCompendium != null && TitlePanel.this.compendiumBounds().contains(mouseEvent.getPoint())) {
                    Sound.uiStone();
                    TitlePanel.this.onCompendium.run();
                    return;
                }
                TitlePanel.this.start();
            }
        });
        this.bindKey("SPACE");
        this.bindKey("ENTER");
        this.bindKey("ESCAPE");
    }

    private void bindKey(String string) {
        this.getInputMap(2).put(KeyStroke.getKeyStroke(string), "start");
        this.getActionMap().put("start", new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                TitlePanel.this.start();
            }
        });
    }

    void setOnStart(Runnable runnable) {
        this.onStart = runnable;
    }

    void setOnCompendium(Runnable runnable) {
        this.onCompendium = runnable;
    }

    private Rectangle compendiumBounds() {
        return new Rectangle(32, this.getHeight() - 84, 168, 40);
    }

    private void drawCompendiumButton(Graphics2D graphics2D) {
        Rectangle rectangle = this.compendiumBounds();
        Theme.roundFill(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 20, Theme.alpha(Theme.GOLD, 36));
        Theme.roundOutline(graphics2D, rectangle.x, rectangle.y, rectangle.width - 1, rectangle.height - 1, 20, Theme.alpha(Theme.GOLD, 200), 1.3f);
        Theme.textCenter(graphics2D, "\u5361\u724c\u56fe\u9274", rectangle.x + rectangle.width / 2, rectangle.y + 26, Theme.bold(16), Theme.GOLD);
    }

    private void start() {
        if (this.onStart != null) {
            Sound.uiStone();
            this.onStart.run();
        }
    }

    boolean robotStart() {
        if (this.onStart == null) {
            return false;
        }
        this.start();
        return true;
    }

    void tickFx(double d) {
        this.phase = (this.phase + d * 33.0 / (double)Math.max(200, Settings.titlePulseMs)) % 1.0;
        this.repaint(0, this.getHeight() - 128, this.getWidth(), 56);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (this.getWidth() <= 0 || this.getHeight() <= 0) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        SceneArt.paint(graphics2D, "exterior", n, n2);
        double d = this.drawTitle(graphics2D, n, n2);
        int n3 = (int)(d + Math.max(56.0, (double)n2 * 0.115));
        this.drawDivider(graphics2D, n, n3);
        this.drawCredit(graphics2D, n, n3 + (int)Math.max(34.0, (double)n2 * 0.055));
        this.drawHint(graphics2D, n, n2);
        this.drawCompendiumButton(graphics2D);
        graphics2D.dispose();
    }

    private void vignette(Graphics2D graphics2D, int n, int n2) {
        RadialGradientPaint radialGradientPaint = new RadialGradientPaint(new Point2D.Float((float)n / 2.0f, (float)n2 * 0.42f), (float)Math.max(n, n2) * 0.72f, new float[]{0.55f, 1.0f}, new Color[]{new Color(255, 255, 255, 0), new Color(154, 166, 178, 24)});
        graphics2D.setPaint(radialGradientPaint);
        graphics2D.fillRect(0, 0, n, n2);
    }

    private void drawFannedCards(Graphics2D graphics2D, int n, int n2) {
        int n3 = Math.max(96, (int)((double)n * 0.1));
        int n4 = (int)((double)n3 * 1.42);
        double d = (double)n / 2.0;
        double d2 = (double)n2 * 0.355;
        for (int i = -2; i <= 2; ++i) {
            Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
            graphics2D2.rotate(Math.toRadians((double)i * 8.0), d, d2);
            int n5 = (int)(d - (double)n3 / 2.0 + (double)(i * n3) * 0.3);
            int n6 = (int)(d2 - (double)n4 / 2.0);
            Theme.roundFill(graphics2D2, n5, n6, n3, n4, 14, Theme.alpha(Theme.PANEL_HI, 120));
            Theme.roundOutline(graphics2D2, n5, n6, n3, n4, 14, Theme.alpha(Theme.GOLD, 60), 1.4f);
            Theme.roundOutline(graphics2D2, n5 + 6, n6 + 6, n3 - 12, n4 - 12, 10, Theme.alpha(Theme.GOLD, 34), 1.0f);
            graphics2D2.dispose();
        }
    }

    private double drawTitle(Graphics2D graphics2D, int n, int n2) {
        Cloneable cloneable;
        String string = "Kingdom Card";
        double d = (double)n2 * 0.345;
        Font font = TitlePanel.titleFont(graphics2D, n);
        double d2 = (double)font.getSize() * 0.055;
        GlyphVector glyphVector = font.createGlyphVector(graphics2D.getFontRenderContext(), string);
        for (int i = 0; i < glyphVector.getNumGlyphs(); ++i) {
            cloneable = glyphVector.getGlyphPosition(i);
            glyphVector.setGlyphPosition(i, new Point2D.Double(((Point2D)cloneable).getX() + (double)i * d2, ((Point2D)cloneable).getY()));
        }
        Shape shape = glyphVector.getOutline();
        cloneable = shape.getBounds2D();
        AffineTransform affineTransform = AffineTransform.getTranslateInstance(((double)n - ((RectangularShape)cloneable).getWidth()) / 2.0 - ((RectangularShape)cloneable).getX(), d - ((RectangularShape)cloneable).getHeight() / 2.0 - ((RectangularShape)cloneable).getY());
        Shape shape2 = affineTransform.createTransformedShape(shape);
        this.titleBounds = shape2.getBounds();
        for (int i = 3; i >= 1; --i) {
            graphics2D.setColor(new Color(0, 0, 0, 30 + i * 26));
            graphics2D.fill(AffineTransform.getTranslateInstance(0.0, (double)i * 2.0).createTransformedShape(shape2));
        }
        Rectangle2D rectangle2D = shape2.getBounds2D();
        graphics2D.setPaint(new GradientPaint((float)rectangle2D.getMinX(), (float)rectangle2D.getMinY(), Theme.mix(Theme.GOLD, Color.WHITE, 0.52), (float)rectangle2D.getMinX(), (float)rectangle2D.getMaxY(), Theme.mix(Theme.GOLD, new Color(5913104), 0.55)));
        graphics2D.fill(shape2);
        graphics2D.setColor(new Color(2759688));
        graphics2D.setStroke(new BasicStroke(2.2f, 1, 1));
        graphics2D.draw(shape2);
        return d;
    }

    Rectangle titleBoundsForTest() {
        return new Rectangle(this.titleBounds);
    }

    private void drawDivider(Graphics2D graphics2D, int n, int n2) {
        int n3 = n / 2;
        int n4 = (int)((double)n * 0.2);
        graphics2D.setColor(Theme.alpha(Theme.GOLD, 120));
        graphics2D.setStroke(new BasicStroke(1.2f));
        graphics2D.drawLine(n3 - n4, n2, n3 - 18, n2);
        graphics2D.drawLine(n3 + 18, n2, n3 + n4, n2);
        Path2D.Double double_ = new Path2D.Double();
        double_.moveTo(n3, n2 - 9);
        double_.lineTo(n3 + 9, n2);
        double_.lineTo(n3, n2 + 9);
        double_.lineTo(n3 - 9, n2);
        double_.closePath();
        graphics2D.setPaint(new GradientPaint(n3, n2 - 9, Theme.mix(Theme.GOLD, Color.WHITE, 0.45), n3, n2 + 9, Theme.mix(Theme.GOLD, new Color(5913104), 0.5)));
        graphics2D.fill(double_);
        graphics2D.setColor(Theme.alpha(Theme.GOLD, 170));
        graphics2D.setStroke(new BasicStroke(1.0f));
        graphics2D.draw(double_);
    }

    private void drawCredit(Graphics2D graphics2D, int n, int n2) {
        Font font = TitlePanel.smallFont(0, Math.max(13, (int)((double)n * 0.0135)));
        TitlePanel.drawTracked(graphics2D, "designed by Freelix&xtc", n / 2, n2, font, Theme.alpha(new Color(15390386), 240), (double)font.getSize() * 0.22);
    }

    private void drawHint(Graphics2D graphics2D, int n, int n2) {
        int n3 = (int)(120.0 + 105.0 * (0.5 + 0.5 * Math.sin(this.phase * 2.0 * Math.PI)));
        Font font = Theme.bold(Math.max(16, (int)((double)n * 0.014)));
        TitlePanel.drawTracked(graphics2D, "\u70b9\u51fb\u4efb\u610f\u4f4d\u7f6e\u5f00\u59cb", n / 2, n2 - 92, font, Theme.alpha(new Color(16772554), n3), (double)font.getSize() * 0.3);
        int n4 = n / 2;
        int n5 = (int)(TitlePanel.trackedWidth(graphics2D, "\u70b9\u51fb\u4efb\u610f\u4f4d\u7f6e\u5f00\u59cb", font, (double)font.getSize() * 0.3) / 2.0) + 22;
        graphics2D.setColor(Theme.alpha(Theme.GOLD, Math.max(60, n3 - 40)));
        for (int i = -1; i <= 1; i += 2) {
            Path2D.Double double_ = new Path2D.Double();
            int n6 = n4 + i * n5;
            int n7 = n2 - 97;
            double_.moveTo(n6, n7 - 4);
            double_.lineTo(n6 + 4, n7);
            double_.lineTo(n6, n7 + 4);
            double_.lineTo(n6 - 4, n7);
            double_.closePath();
            graphics2D.fill(double_);
        }
    }

    private static Font titleFont(Graphics2D graphics2D, int n) {
        int n2;
        String string = "Monospaced";
        double d = (double)n * 0.78;
        Font font = new Font(string, 1, n2);
        for (n2 = Math.max(44, (int)((double)n * 0.125)); n2 > 40 && !(TitlePanel.trackedWidth(graphics2D, "Kingdom Card", font = new Font(string, 1, n2), (double)n2 * 0.055) <= d); n2 -= 2) {
        }
        return font;
    }

    private static Font smallFont(int n, int n2) {
        return new Font(TitlePanel.pick(SMALL_FONTS), n, n2);
    }

    private static String pick(String[] stringArray) {
        for (String string : stringArray) {
            if (!AVAILABLE.contains(string.toLowerCase())) continue;
            return string;
        }
        return "Serif";
    }

    private static double trackedWidth(Graphics2D graphics2D, String string, Font font, double d) {
        FontMetrics fontMetrics = graphics2D.getFontMetrics(font);
        double d2 = 0.0;
        for (int i = 0; i < string.length(); ++i) {
            d2 += (double)fontMetrics.charWidth(string.charAt(i)) + (i > 0 ? d : 0.0);
        }
        return d2;
    }

    private static void drawTracked(Graphics2D graphics2D, String string, int n, int n2, Font font, Color color, double d) {
        graphics2D.setFont(font);
        graphics2D.setColor(color);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        double d2 = (double)n - TitlePanel.trackedWidth(graphics2D, string, font, d) / 2.0;
        for (int i = 0; i < string.length(); ++i) {
            String string2 = String.valueOf(string.charAt(i));
            graphics2D.drawString(string2, (float)d2, (float)n2);
            d2 += (double)fontMetrics.stringWidth(string2) + d;
        }
    }

    static {
        for (String string : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            AVAILABLE.add(string.toLowerCase());
        }
    }
}

