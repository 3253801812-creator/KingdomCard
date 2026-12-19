/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.HeroKind;
import cardgame.SelectionAudience;
import cardgame.SelectionSizeArt;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

final class SelectionStage {
    private HeroKind current;
    private HeroKind previous;
    private double swap;
    private int direction;
    private double time;
    private double entrance;
    private boolean confirmed;
    private BufferedImage crowdLayer;
    private long crowdFrame;
    private int crowdWidth;
    private int crowdHeight;

    SelectionStage() {
        this.previous = this.current = HeroKind.MAGNATE;
        this.swap = 1.0;
        this.direction = 1;
        this.crowdFrame = Long.MIN_VALUE;
    }

    void select(HeroKind heroKind, boolean bl) {
        this.previous = this.current;
        this.direction = Math.floorMod(heroKind.ordinal() - this.current.ordinal(), HeroKind.values().length) == HeroKind.values().length - 1 ? -1 : 1;
        this.current = heroKind;
        this.swap = bl && this.previous != this.current ? 0.0 : 1.0;
    }

    void confirm() {
        this.confirmed = true;
        this.entrance = 0.0;
    }

    void finish() {
        this.entrance = 1.0;
    }

    void reset() {
        this.confirmed = false;
        this.entrance = 0.0;
        this.swap = 1.0;
        this.time = 0.0;
    }

    boolean moving() {
        return this.swap < 1.0 || this.confirmed && this.entrance < 1.0;
    }

    void tick(double d) {
        double d2 = Math.max(0.0, d) * 33.0;
        this.time += d2 / 1000.0;
        this.swap = Math.min(1.0, this.swap + d2 / 180.0);
        if (this.confirmed) {
            this.entrance = Math.min(1.0, this.entrance + d2 / 4000.0);
        }
    }

    double fade() {
        return this.confirmed ? SelectionStage.smooth((this.entrance - 0.62) / 0.38) : 0.0;
    }

    double lightStrength() {
        if (!this.confirmed) {
            return 1.0;
        }
        double d = this.entrance * 4000.0 / 1000.0;
        double d2 = 0.5 + 0.5 * Math.cos(Math.PI * 8 * d);
        return 1.0 + (1.0 + 1.4 * d2) * SelectionStage.smooth(this.entrance / 0.35);
    }

    double cheerStrength() {
        return this.confirmed ? SelectionStage.smooth(this.entrance / 0.16) : 0.0;
    }

    private static double smooth(double d) {
        double d2 = Math.max(0.0, Math.min(1.0, d));
        return d2 * d2 * (3.0 - 2.0 * d2);
    }

    Rectangle portraitBounds(int n, int n2) {
        double d = Math.max((double)n / 1672.0, (double)n2 / 941.0);
        int n3 = (int)(((double)n - 1672.0 * d) / 2.0 + 420.0 * d);
        int n4 = (int)(((double)n2 - 941.0 * d) / 2.0 + 485.0 * d);
        int n5 = Math.min(460, (int)((double)n2 * 0.42));
        int n6 = n5 * 2 / 3;
        return new Rectangle(n3 - n6 / 2, n4 - n5, n6, n5);
    }

    Point lightOrigin(int n, int n2) {
        Rectangle rectangle = this.portraitBounds(n, n2);
        double d = Math.max((double)n / 1672.0, (double)n2 / 941.0);
        return new Point(rectangle.x + rectangle.width / 2, (int)(((double)n2 - 941.0 * d) / 2.0 + 114.0 * d));
    }

    void paint(Graphics2D graphics2D, int n, int n2) {
        if (n <= 0 || n2 <= 0) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        Rectangle rectangle = this.portraitBounds(n, n2);
        int n3 = rectangle.x + rectangle.width / 2;
        int n4 = rectangle.y + rectangle.height;
        Point point = this.lightOrigin(n, n2);
        int n5 = point.x;
        int n6 = point.y;
        float f = (float)this.lightStrength();
        graphics2D2.setPaint(new RadialGradientPaint(n5, (float)n6, 65.0f, new float[]{0.0f, 1.0f}, new Color[]{new Color(255, 227, 161, Math.min(190, (int)(45.0f * f))), new Color(255, 227, 161, 0)}));
        graphics2D2.fillOval(n5 - 65, n6 - 65, 130, 130);
        int n7 = (int)((double)rectangle.width * 2.1);
        graphics2D2.setPaint(new RadialGradientPaint(n3, (float)(n4 + 8), Math.max(1, n7 / 2), new float[]{0.0f, 0.6f, 1.0f}, new Color[]{new Color(255, 218, 145, Math.min(180, (int)(60.0f * f))), new Color(237, 185, 101, (int)(20.0f * f)), new Color(230, 180, 95, 0)}));
        graphics2D2.fillOval(n3 - n7 / 2, n4 - 32, n7, 76);
        Path2D.Double double_ = new Path2D.Double();
        ((Path2D)double_).moveTo(n5 - 24, n6);
        ((Path2D)double_).lineTo(n5 + 24, n6);
        ((Path2D)double_).lineTo(n3 + rectangle.width, n4 + 28);
        ((Path2D)double_).quadTo(n3, n4 + 65, n3 - rectangle.width, n4 + 28);
        double_.closePath();
        graphics2D2.setPaint(new GradientPaint(n5, n6, new Color(255, 230, 175, Math.min(190, (int)(68.0f * f))), n3, n4, new Color(255, 225, 170, Math.min(80, (int)(15.0f * f)))));
        graphics2D2.fill(double_);
        for (int i = 0; i < 24; ++i) {
            double d = (this.time * 0.07 + (double)i * 0.071) % 1.0;
            int n8 = (int)((double)n5 + (double)(n3 - n5) * d + Math.sin((double)i * 9.1) * (double)rectangle.width * d * 0.7);
            int n9 = (int)((double)n6 + (double)(n4 - n6) * d);
            graphics2D2.setColor(new Color(255, 225, 162, (int)(35.0 + 35.0 * Math.sin(d * Math.PI))));
            graphics2D2.fillOval(n8, n9, i % 3 == 0 ? 3 : 2, 2);
        }
        graphics2D2.setColor(new Color(9, 7, 5, 135));
        graphics2D2.fillOval(n3 - rectangle.width / 3, n4 - 3, rectangle.width * 2 / 3, 9);
        if (this.swap < 1.0) {
            this.drawHero(graphics2D2, this.previous, rectangle, (double)(-28 * this.direction) * SelectionStage.smooth(this.swap), 1.0 - SelectionStage.smooth(this.swap));
        }
        this.drawHero(graphics2D2, this.current, rectangle, (double)(28 * this.direction) * (1.0 - SelectionStage.smooth(this.swap)), SelectionStage.smooth(this.swap));
        if (this.confirmed) {
            graphics2D2.setPaint(new RadialGradientPaint(n3, (float)(rectangle.y + rectangle.height / 3), Math.max(1.0f, (float)rectangle.height * 0.8f), new float[]{0.0f, 1.0f}, new Color[]{new Color(255, 221, 152, (int)((double)(14.0f * f) * this.cheerStrength())), new Color(255, 221, 152, 0)}));
            graphics2D2.fillRect(0, 80, (int)((double)n * 0.64), n2 - 80);
        }
        this.crowd(graphics2D2, n, n2);
        graphics2D2.dispose();
    }

    private void drawHero(Graphics2D graphics2D, HeroKind heroKind, Rectangle rectangle, double d, double d2) {
        if (d2 <= 0.0) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setComposite(AlphaComposite.SrcOver.derive((float)d2));
        SelectionSizeArt.paint(graphics2D2, heroKind.cn, rectangle.x + (int)d, rectangle.y, rectangle.width, rectangle.height);
        graphics2D2.dispose();
    }

    private void crowd(Graphics2D graphics2D, int n, int n2) {
        long l = this.confirmed ? (long)(this.time * 24.0) : -1L;
        int n3 = Math.min(n2, (int)(390.0 * Math.max(0.75, (double)n / 1300.0)));
        if (this.crowdLayer == null || this.crowdWidth != n || this.crowdHeight != n2 || this.crowdFrame != l) {
            this.crowdWidth = n;
            this.crowdHeight = n2;
            this.crowdFrame = l;
            this.crowdLayer = new BufferedImage(Math.max(1, (int)((double)n * 0.63)), n3, 3);
            Graphics2D graphics2D2 = this.crowdLayer.createGraphics();
            graphics2D2.translate(0, -(n2 - n3));
            this.paintCrowdRows(graphics2D2, n, n2);
            graphics2D2.dispose();
        }
        graphics2D.drawImage((Image)this.crowdLayer, 0, n2 - n3, null);
    }

    private void paintCrowdRows(Graphics2D graphics2D, int n, int n2) {
        int n3 = (int)((double)n * 0.63);
        int[] nArray = new int[]{27, 25, 22, 18};
        int[] nArray2 = new int[]{140, 165, 190, 220};
        int[] nArray3 = new int[]{165, 125, 85, 54};
        float[] fArray = new float[]{0.5f, 0.65f, 0.83f, 0.98f};
        for (int i = 0; i < nArray.length; ++i) {
            int n4 = (int)((double)nArray2[i] * Math.max(0.75, (double)n / 1300.0));
            int n5 = n4 * 3 / 4;
            for (int j = 0; j < nArray[i]; ++j) {
                int n6 = 6 + (int)((double)j * ((double)(n3 - n5) - 12.0) / (double)(nArray[i] - 1));
                int n7 = j + i * 7;
                int n8 = (int)(this.cheerStrength() * (3.0 + 5.0 * Math.sin(this.time * 13.0 + (double)n7 * 1.9)));
                int n9 = n2 - nArray3[i] - j * 17 % 12 - n8;
                boolean bl = this.cheerStrength() > 0.15 + (double)(n7 % 4) * 0.15;
                SelectionAudience.paint(graphics2D, (n7 * 3 + i) % 8, bl, n6, n9 - n4, n5, n4, fArray[i]);
            }
        }
    }
}

