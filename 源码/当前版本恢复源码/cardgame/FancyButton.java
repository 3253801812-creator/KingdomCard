/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.Sound;
import cardgame.Theme;
import cardgame.ThemedToolTip;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import javax.swing.JToolTip;
import javax.swing.Popup;
import javax.swing.PopupFactory;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

final class FancyButton
extends JComponent {
    private final String text;
    private final Kind kind;
    private Runnable action;
    private boolean hover;
    private boolean pressed;
    private boolean enabled = true;
    private boolean clickSound = true;
    private String mutableText;
    private Kind mutableKind;
    private BufferedImage image;
    private double scale = 1.0;
    private double depth;
    private double releaseScale = 1.0;
    private double releaseDepth;
    private long releaseAt;
    private long shakeAt;
    private double shakeOffset;
    private String disabledReason;
    private String lastDisabledReason;
    private Popup reasonPopup;
    private Timer reasonTimer;
    private final Timer motionTimer = new Timer(8, actionEvent -> this.animateMotion());

    void setDisabledReason(String string) {
        this.disabledReason = string;
    }

    double scaleForTest() {
        return this.scale;
    }

    double depthForTest() {
        return this.depth;
    }

    String disabledFeedbackForTest() {
        return this.lastDisabledReason;
    }

    private void releaseMotion() {
        this.releaseScale = this.scale;
        this.releaseDepth = this.depth;
        this.releaseAt = System.nanoTime();
        this.motionTimer.start();
        this.repaint();
    }

    private void animateMotion() {
        double d;
        long l = System.nanoTime();
        if (this.releaseAt != 0L) {
            d = Math.min(1.0, (double)(l - this.releaseAt) / 2.4E8);
            double d2 = d - 1.0;
            double d3 = 1.0 + 5.0 * d2 * d2 * d2 + 4.0 * d2 * d2;
            this.scale = this.releaseScale + (1.0 - this.releaseScale) * d3;
            this.depth = this.releaseDepth * (1.0 - d3);
            if (d >= 1.0) {
                this.releaseAt = 0L;
                this.scale = 1.0;
                this.depth = 0.0;
            }
        }
        if (this.shakeAt != 0L) {
            d = (double)(l - this.shakeAt) / 2.4E8;
            double d4 = this.shakeOffset = d < 1.0 ? Math.sin(d * Math.PI * 8.0) * 4.0 * (1.0 - d) : 0.0;
            if (d >= 1.0) {
                this.shakeAt = 0L;
            }
        }
        this.repaint();
        if (this.releaseAt == 0L && this.shakeAt == 0L) {
            this.motionTimer.stop();
        }
    }

    private String unavailableReason() {
        String string;
        if (this.disabledReason != null && !this.disabledReason.trim().isEmpty()) {
            return this.disabledReason;
        }
        String string2 = super.getToolTipText();
        String string3 = string = this.mutableText == null ? "" : this.mutableText;
        if (string.contains("\u7ee7\u7eed\u6e38\u620f")) {
            return "\u6ca1\u6709\u53ef\u7ee7\u7eed\u7684\u5192\u9669\u5b58\u6863";
        }
        if (string.contains("\u91d1\u5e01\u4e0d\u8db3")) {
            return "\u91d1\u5e01\u4e0d\u8db3\uff0c\u8bf7\u5148\u83b7\u5f97\u66f4\u591a\u91d1\u5e01\u518d\u8d2d\u4e70";
        }
        if (string.contains("\u836f\u6c34\u5df2\u6ee1")) {
            return "\u836f\u6c34\u680f\u5df2\u6ee1\uff0c\u8bf7\u5148\u817e\u51fa\u836f\u6c34\u69fd";
        }
        if (string.contains("\u5df2\u552e")) {
            return "\u6b64\u5546\u54c1\u5df2\u7ecf\u552e\u51fa";
        }
        if (string2 != null && string2.matches("(?s).*(\u7a7a\u836f\u6c34\u69fd|\u4e0d\u8db3|\u65e0\u6cd5|\u4e0d\u80fd|\u9700\u8981|\u8bf7\u9009\u62e9|\u5df2\u6ee1|\u4e0a\u9650|\u6b21\u6570|\u4e0d\u53ef).*")) {
            return string2;
        }
        if (string.contains("\u5df2") && (string.contains("\u9886\u53d6") || string.contains("\u8d2d\u4e70") || string.contains("\u552e"))) {
            return "\u6b64\u9879\u5df2\u9886\u53d6\u6216\u552e\u51fa\uff0c\u4e0d\u80fd\u91cd\u590d\u64cd\u4f5c";
        }
        for (Container container = this.getParent(); container != null; container = container.getParent()) {
            if (container instanceof BattlePanel) {
                return string.contains("\u786e\u8ba4") || string.contains("\u786e\u5b9a") ? "\u8bf7\u5148\u5b8c\u6210\u672c\u6b21\u8981\u6c42\u7684\u9009\u62e9\uff0c\u518d\u786e\u8ba4" : "\u5f53\u524d\u4e0d\u662f\u53ef\u4f7f\u7528\u6b64\u64cd\u4f5c\u7684\u9636\u6bb5\uff0c\u8bf7\u5148\u5b8c\u6210\u5f53\u524d\u9009\u62e9\u6216\u7b49\u5f85\u4f60\u7684\u51fa\u724c\u9636\u6bb5";
            }
            if (!container.getClass().getSimpleName().equals("StarterBlessingPanel")) continue;
            return "\u8bf7\u5148\u9009\u6ee12\u5f20\u542f\u7a0b\u795d\u798f\u724c\uff0c\u518d\u786e\u8ba4";
        }
        if (string.contains("\u786e\u8ba4") || string.contains("\u786e\u5b9a")) {
            return "\u5c1a\u672a\u5b8c\u6210\u6240\u9700\u9009\u62e9\uff0c\u8bf7\u6309\u9875\u9762\u63d0\u793a\u9009\u597d\u540e\u518d\u786e\u8ba4";
        }
        return "\u5f53\u524d\u6761\u4ef6\u5c1a\u672a\u6ee1\u8db3\uff0c\u6b64\u64cd\u4f5c\u6682\u4e0d\u53ef\u7528";
    }

    private void unavailableFeedback() {
        this.lastDisabledReason = this.unavailableReason();
        this.shakeAt = System.nanoTime();
        this.motionTimer.start();
        this.repaint();
        this.hideReason();
        if (!this.isShowing()) {
            return;
        }
        JToolTip jToolTip = this.createToolTip();
        jToolTip.setTipText(this.lastDisabledReason);
        Point point = this.getLocationOnScreen();
        Dimension dimension = jToolTip.getPreferredSize();
        Rectangle rectangle = this.getGraphicsConfiguration().getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(this.getGraphicsConfiguration());
        int n = Math.max(rectangle.x + insets.left, Math.min(point.x, rectangle.x + rectangle.width - insets.right - dimension.width));
        int n2 = point.y + this.getHeight() + 5;
        if (n2 + dimension.height > rectangle.y + rectangle.height - insets.bottom) {
            n2 = point.y - dimension.height - 5;
        }
        this.reasonPopup = PopupFactory.getSharedInstance().getPopup(this, jToolTip, n, n2);
        this.reasonPopup.show();
        this.reasonTimer = new Timer(1600, actionEvent -> this.hideReason());
        this.reasonTimer.setRepeats(false);
        this.reasonTimer.start();
    }

    private void hideReason() {
        if (this.reasonTimer != null) {
            this.reasonTimer.stop();
            this.reasonTimer = null;
        }
        if (this.reasonPopup != null) {
            this.reasonPopup.hide();
            this.reasonPopup = null;
        }
    }

    @Override
    public JToolTip createToolTip() {
        ThemedToolTip themedToolTip = new ThemedToolTip();
        themedToolTip.setComponent(this);
        return themedToolTip;
    }

    @Override
    public void removeNotify() {
        this.resetTransientState();
        super.removeNotify();
    }

    void setImage(BufferedImage bufferedImage) {
        this.image = bufferedImage;
        this.repaint();
    }

    FancyButton(String string, Kind kind) {
        this.text = string;
        this.kind = kind;
        this.mutableText = string;
        this.mutableKind = kind;
        this.setOpaque(false);
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.setFont(Theme.bold(15));
        FontMetrics fontMetrics = this.getFontMetrics(this.getFont());
        this.setPreferredSize(new Dimension(fontMetrics.stringWidth(string) + 44, 40));
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent mouseEvent) {
                FancyButton.this.hover = true;
                FancyButton.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                FancyButton.this.hover = false;
                if (FancyButton.this.pressed) {
                    FancyButton.this.pressed = false;
                    FancyButton.this.releaseMotion();
                }
                FancyButton.this.repaint();
            }

            @Override
            public void mousePressed(MouseEvent mouseEvent) {
                if (!SwingUtilities.isLeftMouseButton(mouseEvent)) {
                    return;
                }
                if (!FancyButton.this.enabled) {
                    FancyButton.this.unavailableFeedback();
                    return;
                }
                FancyButton.this.hideReason();
                FancyButton.this.pressed = true;
                FancyButton.this.releaseAt = 0L;
                FancyButton.this.scale = 0.965;
                FancyButton.this.depth = 3.0;
                FancyButton.this.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (!SwingUtilities.isLeftMouseButton(mouseEvent)) {
                    return;
                }
                boolean bl = FancyButton.this.pressed;
                FancyButton.this.pressed = false;
                if (bl) {
                    FancyButton.this.releaseMotion();
                }
                if (bl && FancyButton.this.contains(mouseEvent.getPoint()) && FancyButton.this.enabled && FancyButton.this.action != null) {
                    if (FancyButton.this.clickSound) {
                        Sound.uiStone();
                    }
                    FancyButton.this.action.run();
                }
            }
        });
    }

    void onClick(Runnable runnable) {
        this.action = runnable;
    }

    void setClickSound(boolean bl) {
        this.clickSound = bl;
    }

    boolean clickSoundForTest() {
        return this.clickSound;
    }

    void setLabel(String string) {
        this.mutableText = string;
        this.repaint();
    }

    void fitPreferredSize() {
        Font font = this.getFont() == null ? Theme.bold(15) : this.getFont();
        FontMetrics fontMetrics = this.getFontMetrics(font);
        this.setPreferredSize(new Dimension(fontMetrics.stringWidth(this.mutableText == null ? "" : this.mutableText) + 44, 40));
        this.revalidate();
        this.repaint();
    }

    void setKind(Kind kind) {
        this.mutableKind = kind;
        this.repaint();
    }

    void resetTransientState() {
        this.hover = false;
        this.pressed = false;
        this.scale = 1.0;
        this.depth = 0.0;
        this.releaseAt = 0L;
        this.shakeAt = 0L;
        this.shakeOffset = 0.0;
        this.motionTimer.stop();
        this.hideReason();
        this.repaint();
    }

    String label() {
        return this.mutableText;
    }

    @Override
    public void setEnabled(boolean bl) {
        if (!bl && this.pressed) {
            this.pressed = false;
            this.releaseMotion();
        }
        this.enabled = bl;
        if (bl) {
            this.hideReason();
        }
        this.setCursor(Cursor.getPredefinedCursor(bl ? 12 : 0));
        this.repaint();
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    private Color base() {
        if (this.mutableKind == Kind.PRIMARY) {
            return new Color(7890767);
        }
        if (this.mutableKind == Kind.GOLD) {
            return new Color(3815218);
        }
        if (this.mutableKind == Kind.DANGER) {
            return new Color(0x383033);
        }
        return new Color(2699322);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        int n3 = (int)Math.round(this.depth);
        Color color = this.base();
        if (!this.enabled) {
            color = Theme.mix(Theme.PANEL, Theme.BG_BOTTOM, 0.4);
        } else if (this.hover) {
            color = Theme.mix(color, Color.WHITE, 0.07);
        }
        graphics2D.setColor(new Color(0, 0, 0, 45));
        graphics2D.fillRect(3, 4, n - 6, n2 - 5);
        graphics2D.translate((double)n / 2.0 + this.shakeOffset, (double)n2 / 2.0);
        graphics2D.scale(this.scale, this.scale);
        graphics2D.translate((double)(-n) / 2.0, (double)(-n2) / 2.0);
        Theme.roundVGradient(graphics2D, 1, n3, n - 2, n2 - 5, 12, Theme.mix(color, Color.WHITE, 0.1), Theme.mix(color, Color.BLACK, 0.18));
        Theme.roundOutline(graphics2D, 1, n3, n - 2, n2 - 5, 12, this.enabled ? (this.hover ? Theme.mix(color, Color.WHITE, 0.5) : Theme.mix(color, Color.WHITE, 0.22)) : Theme.BORDER_SOFT, 1.2f);
        int n4 = this.image == null ? 0 : Math.min(30, n2 - 8);
        int n5 = n4;
        if (this.image != null) {
            graphics2D.drawImage(this.image, 7, n3 + (n2 - 5 - n4) / 2, n4, n4, null);
        }
        Theme.textCenter(graphics2D, this.mutableText, (n + (n4 == 0 ? 0 : n4 + 7)) / 2, n3 + (n2 - 5) / 2 + 6, this.enabled && this.mutableKind == Kind.PRIMARY ? Theme.font(1, 15) : Theme.plain(14), this.enabled ? Theme.TEXT : Theme.TEXT_FAINT);
        graphics2D.dispose();
    }

    static enum Kind {
        PRIMARY,
        GHOST,
        DANGER,
        GOLD;

    }
}

