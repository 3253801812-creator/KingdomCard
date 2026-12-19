/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Sound;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.Popup;
import javax.swing.PopupFactory;
import javax.swing.JToolTip;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Insets;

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
    private double scale = 1;
    private double depth;
    private double releaseScale = 1;
    private double releaseDepth;
    private long releaseAt;
    private long shakeAt;
    private double shakeOffset;
    private String disabledReason;
    private String lastDisabledReason;
    private Popup reasonPopup;
    private Timer reasonTimer;
    private final Timer motionTimer = new Timer(8, event -> animateMotion());

    void setDisabledReason(String reason) { disabledReason = reason; }
    double scaleForTest() { return scale; }
    double depthForTest() { return depth; }
    String disabledFeedbackForTest() { return lastDisabledReason; }

    private void releaseMotion() {
        releaseScale = scale;
        releaseDepth = depth;
        releaseAt = System.nanoTime();
        motionTimer.start();
        repaint();
    }

    private void animateMotion() {
        long now = System.nanoTime();
        if (releaseAt != 0) {
            double t = Math.min(1, (now - releaseAt) / 240_000_000.0);
            double u = t - 1;
            double ease = 1 + 5 * u * u * u + 4 * u * u;
            scale = releaseScale + (1 - releaseScale) * ease;
            depth = releaseDepth * (1 - ease);
            if (t >= 1) { releaseAt = 0; scale = 1; depth = 0; }
        }
        if (shakeAt != 0) {
            double t = (now - shakeAt) / 240_000_000.0;
            shakeOffset = t < 1 ? Math.sin(t * Math.PI * 8) * 4 * (1 - t) : 0;
            if (t >= 1) shakeAt = 0;
        }
        repaint();
        if (releaseAt == 0 && shakeAt == 0) motionTimer.stop();
    }

    private String unavailableReason() {
        if (disabledReason != null && !disabledReason.trim().isEmpty()) return disabledReason;
        String tip = super.getToolTipText();
        String label = mutableText == null ? "" : mutableText;
        if (label.contains("继续游戏")) return "没有可继续的冒险存档";
        if (label.contains("金币不足")) return "金币不足，请先获得更多金币再购买";
        if (label.contains("药水已满")) return "药水栏已满，请先腾出药水槽";
        if (label.contains("已售")) return "此商品已经售出";
        if (tip != null && tip.matches("(?s).*(空药水槽|不足|无法|不能|需要|请选择|已满|上限|次数|不可).*")) return tip;
        if (label.contains("已") && (label.contains("领取") || label.contains("购买") || label.contains("售"))) return "此项已领取或售出，不能重复操作";
        java.awt.Container parent = getParent();
        while (parent != null) {
            if (parent instanceof BattlePanel) return label.contains("确认") || label.contains("确定")
                    ? "请先完成本次要求的选择，再确认"
                    : "当前不是可使用此操作的阶段，请先完成当前选择或等待你的出牌阶段";
            if (parent.getClass().getSimpleName().equals("StarterBlessingPanel")) return "请先选满2张启程祝福牌，再确认";
            parent = parent.getParent();
        }
        if (label.contains("确认") || label.contains("确定")) return "尚未完成所需选择，请按页面提示选好后再确认";
        return "当前条件尚未满足，此操作暂不可用";
    }

    private void unavailableFeedback() {
        lastDisabledReason = unavailableReason();
        shakeAt = System.nanoTime();
        motionTimer.start();
        repaint();
        hideReason();
        if (!isShowing()) return;
        JToolTip tip = createToolTip();
        tip.setTipText(lastDisabledReason);
        Point point = getLocationOnScreen();
        java.awt.Dimension size = tip.getPreferredSize();
        Rectangle bounds = getGraphicsConfiguration().getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
        int x = Math.max(bounds.x + insets.left, Math.min(point.x, bounds.x + bounds.width - insets.right - size.width));
        int y = point.y + getHeight() + 5;
        if (y + size.height > bounds.y + bounds.height - insets.bottom) y = point.y - size.height - 5;
        reasonPopup = PopupFactory.getSharedInstance().getPopup(this, tip, x, y);
        reasonPopup.show();
        reasonTimer = new Timer(1600, event -> hideReason());
        reasonTimer.setRepeats(false);
        reasonTimer.start();
    }

    private void hideReason() {
        if (reasonTimer != null) { reasonTimer.stop(); reasonTimer = null; }
        if (reasonPopup != null) { reasonPopup.hide(); reasonPopup = null; }
    }

    @Override public JToolTip createToolTip() {
        ThemedToolTip tip = new ThemedToolTip(); tip.setComponent(this); return tip;
    }

    @Override public void removeNotify() {
        resetTransientState();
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
                if (!javax.swing.SwingUtilities.isLeftMouseButton(mouseEvent)) return;
                if (!FancyButton.this.enabled) { FancyButton.this.unavailableFeedback(); return; }
                FancyButton.this.hideReason();
                FancyButton.this.pressed = true;
                FancyButton.this.releaseAt = 0;
                FancyButton.this.scale = .965;
                FancyButton.this.depth = 3;
                FancyButton.this.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (!javax.swing.SwingUtilities.isLeftMouseButton(mouseEvent)) return;
                boolean bl = FancyButton.this.pressed;
                FancyButton.this.pressed = false;
                if (bl) FancyButton.this.releaseMotion();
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
        this.scale = 1;
        this.depth = 0;
        this.releaseAt = 0;
        this.shakeAt = 0;
        this.shakeOffset = 0;
        this.motionTimer.stop();
        this.hideReason();
        this.repaint();
    }

    String label() {
        return this.mutableText;
    }

    @Override
    public void setEnabled(boolean bl) {
        if (!bl && this.pressed) { this.pressed = false; releaseMotion(); }
        this.enabled = bl;
        if (bl) hideReason();
        this.setCursor(Cursor.getPredefinedCursor(bl ? 12 : 0));
        this.repaint();
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    private Color base() {
        switch (this.mutableKind.ordinal()) {
            case 0: {
                return Theme.mix(Theme.PANEL_HI, Theme.PLAYER, 0.35);
            }
            case 2: {
                return Theme.mix(Theme.PANEL_HI, Theme.ENEMY, 0.35);
            }
            case 3: {
                return Theme.mix(Theme.PANEL_HI, Theme.GOLD, 0.34);
            }
        }
        return Theme.PANEL_HI;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        int n;
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n2 = this.getWidth();
        int n3 = this.getHeight();
        int n4 = (int)Math.round(depth);
        Color color = this.base();
        if (!this.enabled) {
            color = Theme.mix(Theme.PANEL, Theme.BG_BOTTOM, 0.4);
        } else if (this.hover) {
            color = Theme.mix(color, Color.WHITE, 0.14);
        }
        graphics2D.setColor(new Color(0, 0, 0, 80));
        graphics2D.fillRect(3, 4, n2 - 6, n3 - 5);
        graphics2D.translate(n2 / 2.0 + shakeOffset, n3 / 2.0);
        graphics2D.scale(scale, scale);
        graphics2D.translate(-n2 / 2.0, -n3 / 2.0);
        Theme.roundVGradient(graphics2D, 1, n4, n2 - 2, n3 - 5, 12, Theme.mix(color, Color.WHITE, 0.1), Theme.mix(color, Color.BLACK, 0.18));
        Theme.roundOutline(graphics2D, 1, n4, n2 - 2, n3 - 5, 12, this.enabled ? (this.hover ? Theme.mix(color, Color.WHITE, 0.5) : Theme.mix(color, Color.WHITE, 0.22)) : Theme.BORDER_SOFT, 1.2f);
        int n5 = n = this.image == null ? 0 : Math.min(30, n3 - 8);
        if (this.image != null) {
            graphics2D.drawImage(this.image, 7, n4 + (n3 - 5 - n) / 2, n, n, null);
        }
        Theme.textCenter(graphics2D, this.mutableText, (n2 + (n == 0 ? 0 : n + 7)) / 2, n4 + (n3 - 5) / 2 + 6, this.image == null ? Theme.bold(15) : Theme.bold(13), this.enabled ? Theme.TEXT : Theme.TEXT_FAINT);
        graphics2D.dispose();
    }

    static enum Kind {
        PRIMARY,
        GHOST,
        DANGER,
        GOLD;

    }
}

