/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardFace;
import cardgame.CardLibrary;
import cardgame.CardRarity;
import cardgame.Ease;
import cardgame.Theme;
import cardgame.ThemedToolTip;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import javax.swing.JComponent;
import javax.swing.JToolTip;

final class CardView
extends JComponent {
    static final int LIFT = 14;
    static final int BOX_H = 244;
    static final int BOTTOM_PAD = 12;
    static final int HOVER_LIFT = 30;
    private final Card card;
    private Listener listener;
    private Runnable hoverListener;
    private boolean hover;
    private boolean selected;
    private boolean playable = true;
    private boolean inTransit;
    private String badge;
    String context = "";
    private String reason = "";
    private int shortcut;
    void describe(int number,String blocked,String detail) {
        shortcut = number; reason = blocked; context = detail;
        setPlayable(reason.isEmpty());
        setToolTipText(card.name+"  ·  右键查看详情\n"+(reason.isEmpty()?card.effectText():reason));
        repaint();
    }
    private double rotDeg;
    private double hoverAmt;
    private float targetX;
    private float targetY;
    private float animX;
    private float animY;
    private boolean posInit;
    private boolean entering = true;

    void setInTransit(boolean bl) {
        this.inTransit = bl;
        if (bl) {
            this.hover = false;
        }
        this.repaint();
    }

    boolean inTransit() {
        return this.inTransit;
    }

    Rectangle targetBounds() {
        return new Rectangle(Math.round(this.targetX), Math.round(this.targetY), this.getWidth(), this.getHeight());
    }

    void snapToTarget() {
        this.animX = this.targetX;
        this.animY = this.targetY;
        this.setLocation(Math.round(this.animX), Math.round(this.animY));
    }

    CardView(Card card) {
        this.card = card;
        this.setToolTipText(card.name + "\n" + card.fullText());
        this.setPreferredSize(new Dimension(148, 244));
        this.setMinimumSize(this.getPreferredSize());
        this.setMaximumSize(this.getPreferredSize());
        this.setOpaque(false);
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent mouseEvent) {
                if (CardView.this.inTransit) {
                    return;
                }
                CardView.this.hover = true;
                if (CardView.this.getParent() != null) {
                    CardView.this.getParent().setComponentZOrder(CardView.this, 0);
                }
                if (CardView.this.hoverListener != null) {
                    CardView.this.hoverListener.run();
                }
                CardView.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                CardView.this.hover = false;
                if (CardView.this.hoverListener != null) {
                    CardView.this.hoverListener.run();
                }
                CardView.this.repaint();
            }

            @Override
            public void mousePressed(MouseEvent mouseEvent) {
                if (inTransit) return;
                if (javax.swing.SwingUtilities.isRightMouseButton(mouseEvent)) {
                    mouseEvent.consume();
                    CardDetails.show(CardView.this);
                    return;
                }
                if (javax.swing.SwingUtilities.isLeftMouseButton(mouseEvent) && listener != null) {
                    CardView.this.listener.cardClicked(CardView.this);
                }
            }
        });
    }

    @Override
    public JToolTip createToolTip() {
        ThemedToolTip themedToolTip = new ThemedToolTip();
        themedToolTip.setComponent(this);
        return themedToolTip;
    }

    Card card() {
        return this.card;
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setHoverListener(Runnable runnable) {
        this.hoverListener = runnable;
    }

    boolean isHover() {
        return this.hover;
    }

    void setPlayable(boolean bl) {
        if (this.playable != bl) {
            this.playable = bl;
            this.repaint();
        }
    }

    boolean isPlayable() {
        return this.playable;
    }

    void setSelected(boolean bl) {
        if (this.selected != bl) {
            this.selected = bl;
            this.repaint();
        }
    }

    boolean isSelected() {
        return this.selected;
    }

    void setBadge(String string) {
        this.badge = string;
        this.repaint();
    }

    String badgeText() {
        return this.badge;
    }

    void setTarget(int n, int n2, int n3, int n4, double d) {
        this.setSize(n3, n4);
        this.targetX = n;
        this.targetY = n2;
        if (Math.abs(this.rotDeg - d) > 0.01) {
            this.rotDeg = d;
            this.repaint();
        }
        if (!this.posInit) {
            this.posInit = true;
            if (this.entering) {
                this.animX = n + 96;
                this.animY = n2 + 26;
                this.entering = false;
            } else {
                this.animX = n;
                this.animY = n2;
            }
            this.setLocation(Math.round(this.animX), Math.round(this.animY));
        }
    }

    void setTarget(int n, int n2, int n3, int n4) {
        this.setTarget(n, n2, n3, n4, 0.0);
    }

    boolean tickFx(double d) {
        double d2;
        boolean bl = false;
        double d3 = d2 = this.hover ? 1.0 : 0.0;
        if (Math.abs(d2 - this.hoverAmt) > 0.004) {
            this.hoverAmt += (d2 - this.hoverAmt) * Ease.approach(d, 0.45);
            bl = true;
        } else {
            this.hoverAmt = d2;
        }
        if (!this.posInit) {
            return bl;
        }
        if (!this.settled()) {
            double d4 = Ease.approach(d, 0.45);
            this.animX = (float)((double)this.animX + (double)(this.targetX - this.animX) * d4);
            this.animY = (float)((double)this.animY + (double)(this.targetY - this.animY) * d4);
            if ((double)Math.abs(this.targetX - this.animX) < 1.2) {
                this.animX = this.targetX;
            }
            if ((double)Math.abs(this.targetY - this.animY) < 1.2) {
                this.animY = this.targetY;
            }
            this.setLocation(Math.round(this.animX), Math.round(this.animY));
            bl = true;
        }
        return bl;
    }

    boolean settled() {
        return this.posInit && (double)Math.abs(this.targetX - this.animX) < 1.2 && (double)Math.abs(this.targetY - this.animY) < 1.2;
    }

    int cardTopForTest() {
        return this.cardTop();
    }

    double hoverAmtForTest() {
        return this.hoverAmt;
    }

    double focusAmount() {
        return this.hoverAmt;
    }

    double rotForTest() {
        return this.rotDeg;
    }

    private int cardTop() {
        return 32 - (int)Math.round(30.0 * this.hoverAmt);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (this.inTransit) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = 148;
        int n2 = 200;
        int n3 = this.cardTop();
        double d = 1.0 + 0.085 * this.hoverAmt;
        double d2 = (double)n / 2.0;
        double d3 = 232.0;
        AffineTransform affineTransform = graphics2D.getTransform();
        graphics2D.translate(d2, d3);
        graphics2D.rotate(Math.toRadians(this.rotDeg * (1.0 - 0.85 * this.hoverAmt)));
        graphics2D.scale(d, d);
        graphics2D.translate(-d2, -d3);
        this.paintCard(graphics2D, 0, n3, n, n2);
        graphics2D.setTransform(affineTransform);
        graphics2D.dispose();
    }

    void paintCard(Graphics2D graphics2D, int n, int n2, int n3, int n4) {

        int n5 = 2;
        CardRarity cardRarity = CardLibrary.rarity(this.card);
        Color color2 = Theme.rarityColor(cardRarity);
        Color color3 = Theme.typeColor(this.card.type);
        boolean bl = this.hover && this.playable;
        if (bl) {
            Theme.glow(graphics2D, n + 3, n2 + 3, n3 - 6, n4 - 6, n5, Theme.alpha(color2, 255), 9);
        }
        graphics2D.setColor(new Color(0, 0, 0, 38));
        graphics2D.fill(Theme.pixelBox(n + 3, n2 + 4, n3 - 3, n4 - 2));
        Shape shape = graphics2D.getClip();
        CardFace.paint(graphics2D, this.card, n, n2, n3, n4);
        graphics2D.setClip(shape);
        Color color = this.selected ? Theme.GOLD : (bl ? Theme.mix(color2, Color.WHITE, 0.35) : Theme.mix(color2, Theme.BORDER, 0.45));
        Theme.roundOutline(graphics2D, n, n2, n3, n4, n5, color, this.selected ? 2.6f : (bl ? 1.6f : 1.2f));
        if (!this.playable) {
            graphics2D.setClip(Theme.pixelBox(n, n2, n3, n4));
            graphics2D.setColor(new Color(13, 16, 24, 135));
            graphics2D.fillRect(n, n2, n3, n4);
            graphics2D.setClip(shape);
            Theme.roundFill(graphics2D,n+6,n2+n4-43,n3-12,26,7,new Color(34,20,26,238));
            Theme.textCenter(graphics2D, reason.isEmpty()?"暂不可用":reason, n+n3/2,n2+n4-25,Theme.bold(13),new Color(255,199,161));
        }
        if (shortcut>0 && shortcut<=9 && badge==null) {
            Theme.roundFill(graphics2D,n+n3-30,n2+9,22,21,8,new Color(15,21,31,226));
            Theme.textCenter(graphics2D,String.valueOf(shortcut),n+n3-19,n2+25,Theme.bold(13),Theme.TEXT);
        }
        if (this.badge != null) {
            graphics2D.setFont(Theme.bold(13));
            FontMetrics fontMetrics = graphics2D.getFontMetrics();
            int n6 = fontMetrics.stringWidth(this.badge) + 14;
            Theme.roundFill(graphics2D, n + n3 - n6 - 8, n2 + 35, n6, 20, 11, Theme.GOLD);
            Theme.textCenter(graphics2D, this.badge, n + n3 - n6 / 2 - 8, n2 + 50, Theme.bold(13), new Color(2760976));
        }
    }

    static interface Listener {
        public void cardClicked(CardView var1);
    }
}

