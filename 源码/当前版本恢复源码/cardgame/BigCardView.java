/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Ease;
import cardgame.PixelHeroArt;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JComponent;

class BigCardView
extends JComponent {
    private final String title;
    private final String subtitle;
    private final String body;
    private final String emblem;
    private final Color accent;
    private BufferedImage emblemImage;
    private Listener listener;
    private boolean hover;
    private boolean dim;
    private double grow;
    private double dimAmt;
    private double pulse;

    BigCardView(String string, String string2, String string3, String string4, Color color) {
        this.emblem = string;
        this.title = string2;
        this.subtitle = string3;
        this.body = string4;
        this.accent = color;
        this.setOpaque(false);
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent mouseEvent) {
                BigCardView.this.hover = true;
                BigCardView.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                BigCardView.this.hover = false;
                BigCardView.this.repaint();
            }

            @Override
            public void mousePressed(MouseEvent mouseEvent) {
                if (BigCardView.this.listener != null && !BigCardView.this.dim) {
                    Sound.uiStone();
                    BigCardView.this.listener.picked(BigCardView.this);
                }
            }
        });
    }

    void pulse() {
        this.pulse = 1.0;
        this.hover = false;
        this.repaint();
    }

    void hoverForTest(boolean bl) {
        this.hover = bl;
    }

    double growForTest() {
        return this.grow;
    }

    double pulseForTest() {
        return this.pulse;
    }

    double dimForTest() {
        return this.dimAmt;
    }

    boolean tickFx(double d) {
        boolean bl;
        double d2 = this.hover && !this.dim ? 1.0 : 0.0;
        this.grow += (d2 - this.grow) * Ease.approach(d, 0.3);
        double d3 = this.dim ? 1.0 : 0.0;
        this.dimAmt += (d3 - this.dimAmt) * Ease.approach(d, 0.22);
        if (this.pulse > 0.0) {
            this.pulse = Math.max(0.0, this.pulse - 0.045 * d);
            this.repaint();
        }
        boolean bl2 = bl = Math.abs(d2 - this.grow) > 0.008 || Math.abs(d3 - this.dimAmt) > 0.008;
        if (bl) {
            this.repaint();
        }
        return bl || this.pulse > 0.0;
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setEmblemImage(BufferedImage bufferedImage) {
        this.emblemImage = bufferedImage;
        this.repaint();
    }

    void setDim(boolean bl) {
        this.dim = bl;
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        int n;
        int n2;
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n3 = this.getWidth();
        int n4 = this.getHeight();
        double d = 0.95 + 0.05 * this.grow - 0.06 * this.dimAmt;
        graphics2D.translate((double)n3 / 2.0, (double)n4 / 2.0);
        graphics2D.scale(d, d);
        graphics2D.translate((double)(-n3) / 2.0, (double)(-n4) / 2.0);
        if (this.dimAmt > 0.01) {
            graphics2D.setComposite(AlphaComposite.getInstance(3, (float)(1.0 - 0.55 * this.dimAmt)));
        }
        int n5 = n2 = (int)(-6.0 * this.grow);
        if (this.hover && !this.dim) {
            Theme.glow(graphics2D, 6, n5 + 6, n3 - 12, n4 - 12, 18, this.accent, 9);
        }
        graphics2D.setColor(new Color(0, 0, 0, 100));
        graphics2D.fillRoundRect(5, n5 + 7, n3 - 10, n4 - 12, 18, 18);
        Theme.roundVGradient(graphics2D, 4, n5 + 2, n3 - 8, n4 - 12, 18, Theme.mix(Theme.PANEL_HI, this.accent, 0.16), Theme.mix(Theme.PANEL, this.accent, 0.04));
        Theme.roundOutline(graphics2D, 4, n5 + 2, n3 - 8, n4 - 12, 18, this.hover && !this.dim ? Theme.mix(this.accent, Color.WHITE, 0.35) : Theme.alpha(this.accent, 150), 1.6f);
        if (this.pulse > 0.01) {
            n = (int)(1.0 + 4.0 * (1.0 - this.pulse));
            Theme.roundOutline(graphics2D, 4 - n, n5 + 2 - n, n3 - 8 + n * 2, n4 - 12 + n * 2, 18, Theme.alpha(Theme.GOLD, (int)(255.0 * this.pulse)), (float)(1.6 + 3.4 * this.pulse));
            Theme.roundFill(graphics2D, 4, n5 + 2, n3 - 8, n4 - 12, 18, Theme.alpha(Theme.GOLD, (int)(60.0 * this.pulse)));
        }
        n = n3 / 2;
        boolean bl = this.getName() != null && this.getName().startsWith("hero");
        int n6 = bl ? 24 : 34;
        int n7 = n5 + (bl ? 22 : 34);
        int n8 = Math.min(164, Math.max(128, n4 / 3));
        if (bl) {
            PixelHeroArt.paint(graphics2D, this.title, n - 70, n5 + 8, 140, n8);
        } else {
            graphics2D.setColor(Theme.alpha(this.accent, 60));
            graphics2D.fill(Theme.pixelBox(n - n6, n7, n6 * 2, n6 * 2));
            Theme.roundOutline(graphics2D, n - n6, n7, n6 * 2, n6 * 2, n6 * 2, Theme.alpha(this.accent, 210), 2.0f);
            if (this.emblemImage == null) {
                Theme.textCenter(graphics2D, this.emblem, n, n7 + n6 + 12, Theme.bold(34), Theme.mix(this.accent, Color.BLACK, 0.18));
            } else {
                graphics2D.drawImage(this.emblemImage, n - n6 + 3, n7 + 3, n6 * 2 - 6, n6 * 2 - 6, null);
            }
        }
        int n9 = bl ? n5 + n8 + 34 : n7 + n6 * 2 + 34;
        Theme.textCenter(graphics2D, this.title, n, n9, Theme.bold(25), Theme.TEXT);
        if (this.subtitle != null && !this.subtitle.isEmpty()) {
            Theme.textCenter(graphics2D, this.subtitle, n, n9 + 26, Theme.bold(15), Theme.mix(this.accent, Color.BLACK, 0.18));
        }
        if (this.body != null && !this.body.isEmpty()) {
            if (bl) {
                List<String> list;
                int n10 = n9 + 54;
                int n11 = 14;
                while (n10 + ((list = Theme.wrap(graphics2D, this.body, Theme.plain(n11), n3 - 36)).size() - 1) * (n11 + 4) >= n4 - 20 && --n11 > 10) {
                }
                for (String string : list) {
                    Theme.text(graphics2D, string, 18, n10, Theme.plain(n11), string.startsWith("\u88ab\u52a8") || string.startsWith("\u4e3b\u52a8") ? Theme.mix(this.accent, Color.BLACK, 0.18) : Theme.TEXT_DIM);
                    n10 += n11 + 4;
                }
            } else {
                Theme.drawWrappedCenter(graphics2D, this.body, n, n9 + 42, Theme.plain(13), Theme.TEXT_DIM, n3 - 44, 20);
            }
        }
        graphics2D.dispose();
    }

    static interface Listener {
        public void picked(BigCardView var1);
    }
}

