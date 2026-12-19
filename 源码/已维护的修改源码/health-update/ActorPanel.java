/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.BattlePortraitArt;
import cardgame.Intent;
import cardgame.PanelFrame;
import cardgame.Settings;
import cardgame.StatusType;
import cardgame.Theme;
import cardgame.ThemedToolTip;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JToolTip;

final class ActorPanel
extends JComponent {
    private Actor actor;
    private boolean heroSide;
    private String subtitle = "";
    private String intent = "";
    private Intent.Kind intentKind;
    private String preview = "";
    private Color previewColor = Theme.TEXT_DIM;
    private double shownHp = -1.0;
    private int lastHp = -1;
    private double trailHp = -1;
    private int lastBlock = -1;
    private double hpDelayMs;
    private boolean healing;
    private double flash = 0.0;
    private double floatY = 0.0;
    private int floatAmount = 0;
    private int floatKind = 0;
    private final List<StatusTip> statusTips = new ArrayList<StatusTip>();

    ActorPanel(boolean bl) {
        this.heroSide = bl;
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(600, 132));
        this.setToolTipText("");
    }

    @Override
    public String getToolTipText(MouseEvent mouseEvent) {
        for (int i = this.statusTips.size() - 1; i >= 0; --i) {
            StatusTip statusTip = this.statusTips.get(i);
            if (!statusTip.bounds.contains(mouseEvent.getPoint())) continue;
            return statusTip.text;
        }
        return null;
    }

    @Override
    public JToolTip createToolTip() {
        ThemedToolTip themedToolTip = new ThemedToolTip();
        themedToolTip.setComponent(this);
        return themedToolTip;
    }

    void setActor(Actor actor) {
        this.actor = actor;
        this.shownHp = actor == null ? -1.0 : (double)actor.hp;
        this.lastHp = actor == null ? -1 : actor.hp;
        this.trailHp = this.shownHp;
        this.lastBlock = actor == null ? -1 : actor.blockPoints;
        this.hpDelayMs = 0;
        this.healing = false;
        this.flash = 0;
        this.floatAmount = 0;
        this.repaint();
    }

    void setSubtitle(String string) {
        this.subtitle = string;
    }

    void setIntent(String string, Intent.Kind kind) {
        String string2;
        String string3 = string2 = string == null ? "" : string;
        if (string2.equals(this.intent) && kind == this.intentKind) {
            return;
        }
        this.intent = string2;
        this.intentKind = kind;
        this.repaint();
    }

    void setPreview(String string, Color color) {
        Color color2;
        String string2 = string == null ? "" : string;
        Color color3 = color2 = color == null ? Theme.TEXT_DIM : color;
        if (string2.equals(this.preview) && color2.equals(this.previewColor)) {
            return;
        }
        this.preview = string2;
        this.previewColor = color2;
        this.repaint();
    }

    String previewForTest() {
        return this.preview;
    }

    private Color intentColor(Intent.Kind kind) {
        if (kind == null) {
            return Theme.TEXT_DIM;
        }
        switch (kind) {
            case ATTACK: {
                return Theme.ENEMY;
            }
            case POISON: {
                return Theme.POISON;
            }
            case WEAKEN: 
            case VULNERABLE: {
                return Theme.WEAKEN;
            }
            case BLOCK: {
                return Theme.BLOCK;
            }
            case HEAL: {
                return Theme.HP_GREEN;
            }
            case DRAW: {
                return Theme.PLAYER;
            }
            case BUFF: {
                return Theme.GOLD;
            }
        }
        return Theme.TEXT_DIM;
    }

    Color accent() {
        return this.heroSide ? Theme.PLAYER : Theme.ENEMY;
    }

    boolean tick(double d) {
        if (actor == null) return false;
        double dt = Math.max(0, Math.min(100, d * 33.0));
        boolean dirty = lastBlock != actor.blockPoints;
        lastBlock = actor.blockPoints;
        int hp = Math.max(0, actor.hp);
        if (lastHp < 0 || shownHp < 0) { shownHp = trailHp = hp; lastHp = hp; }
        if (hp != lastHp) {
            floatAmount = Math.abs(hp - lastHp);
            floatKind = hp > lastHp ? 1 : 0;
            floatY = 0;
            if (hp < lastHp) {
                // Red responds immediately; the pale loss segment holds for 180ms.
                trailHp = Math.max(Math.max(healing ? lastHp : trailHp, lastHp), hp);
                shownHp = hp;
                healing = false;
                hpDelayMs = 180;
                flash = 1;
            } else {
                // Green reaches the new HP immediately; red follows after a short lead.
                shownHp = Math.min(shownHp, lastHp);
                trailHp = hp;
                healing = true;
                hpDelayMs = 90;
            }
            lastHp = hp;
            dirty = true;
        }
        double animDt = dt;
        if (hpDelayMs > 0) {
            double held = Math.min(hpDelayMs, dt);
            hpDelayMs -= held;
            animDt -= held;
            dirty = true;
        }
        if (animDt > 0) {
            double factor = 1 - Math.exp(-animDt / 105.0);
            if (healing) {
                shownHp += (hp - shownHp) * factor;
                if (Math.abs(hp - shownHp) < .08) { shownHp = hp; healing = false; }
                trailHp = hp;
            } else {
                shownHp = hp;
                trailHp += (hp - trailHp) * factor;
                if (Math.abs(hp - trailHp) < .08) trailHp = hp;
            }
        }
        dirty |= Math.abs(shownHp - hp) > .01 || Math.abs(trailHp - hp) > .01;
        if (flash > 0) { flash = Math.max(0, flash - dt / 240.0); dirty = true; }
        if (floatAmount != 0) {
            floatY += dt / 30.0;
            if (floatY > 46) floatAmount = 0;
            dirty = true;
        }
        return dirty;
    }

    private void paintHealth(Graphics2D g, int x, int y, int w, int h) {
        if (w <= 0 || actor.maxHp <= 0) return;
        double hp = Math.max(0, actor.hp);
        double shield = Math.max(0, actor.blockPoints);
        // One point of block and one point of HP use the same width. Reserve overflow
        // only when current health plus block exceeds max HP; never clip a full bar's shield.
        double capacity = Math.max(actor.maxHp, Math.max(hp, trailHp) + shield);
        double unit = w / Math.max(1, capacity);
        int redW = (int)Math.round(Math.min(hp, shownHp) * unit);
        int trailW = (int)Math.round(Math.max(hp, trailHp) * unit);
        int hpW = (int)Math.round(hp * unit);
        int shieldW = Math.max(shield > 0 ? 1 : 0, (int)Math.round(shield * unit));
        Graphics2D bar = (Graphics2D)g.create();
        Theme.roundFill(bar,x,y,w,h,8,new Color(0x171e27));
        bar.clip(Theme.pixelBox(x,y,w,h));
        if (healing) {
            Theme.vGradient(bar,x,y,hpW,h,new Color(0x86cfa1),new Color(0x39825b));
        } else if (trailW > redW) {
            Theme.vGradient(bar,x+redW,y,trailW-redW,h,new Color(0xd0d0c7),new Color(0x929b9c));
        }
        if (redW > 0) Theme.vGradient(bar,x,y,redW,h,new Color(0xcb6968),new Color(0x8e3e49));
        if (shield > 0) {
            int start = x + hpW;
            Theme.vGradient(bar,start,y,shieldW,h,new Color(0xf1f3ed),new Color(0xb5c5ca));
            bar.setColor(new Color(25,41,52,100));
            for(int dx=0;dx<shieldW;dx+=9) bar.drawLine(start+dx,y+h-1,start+Math.min(shieldW,dx+5),y+h-7);
            bar.setColor(new Color(22,33,43,200));bar.drawLine(start,y+1,start,y+h-2);
        }
        bar.dispose();
        Theme.roundOutline(g,x,y,w,h,8,Theme.alpha(accent(),100),.8f);
        String label = actor.hp + " / " + actor.maxHp + (shield > 0 ? "   +" + actor.blockPoints + " 盾" : "");
        // A small dark backing keeps the count legible over both white shield and red HP.
        Font font=Theme.font(Font.BOLD,14);g.setFont(font);
        int labelW=g.getFontMetrics().stringWidth(label)+16;
        Theme.roundFill(g,x+(w-labelW)/2,y+5,labelW,h-10,4,new Color(16,24,32,170));
        Theme.textCenter(g,label,x+w/2,y+21,font,Theme.TEXT);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        int n;
        int n2;
        Object serializable;
        Object object;
        int n3;
        int n4;
        Object object2;
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n5 = this.getWidth();
        int n6 = this.getHeight();
        Color color = this.accent();
        Theme.roundFill(graphics2D, 0, 0, n5, n6, 16, Theme.alpha(Theme.PANEL, 226));
        Theme.roundOutline(graphics2D, 0, 0, n5 - 1, n6 - 1, 16, Theme.BORDER_SOFT, 1.0f);
        PanelFrame.paint(graphics2D, 0, 0, n5 - 1, n6 - 1, color, this.heroSide ? PanelFrame.Style.STEEL : PanelFrame.Style.BLADE);
        graphics2D.setClip(Theme.pixelBox(0, 0, n5, n6));
        Theme.vGradient(graphics2D, 0, 0, 6, n6, Theme.mix(color, Color.WHITE, 0.2), Theme.mix(color, Color.BLACK, 0.15));
        graphics2D.setClip(null);
        if (this.actor == null) {
            graphics2D.dispose();
            return;
        }
        int n7 = 132;
        BattlePortraitArt.paint(graphics2D, this.actor.name, this.heroSide, 16, 14, 102);
        Theme.text(graphics2D, this.actor.name, n7, 38, Theme.bold(23), Theme.TEXT);
        FontMetrics fontMetrics = graphics2D.getFontMetrics(Theme.bold(23));
        if (!this.subtitle.isEmpty()) {
            int n8 = n7 + fontMetrics.stringWidth(this.actor.name) + 12;
            int n9 = this.intent.isEmpty() ? Math.max(110, graphics2D.getFontMetrics(Theme.plain(14)).stringWidth(this.actor.pendingPotionText()) + 40) : graphics2D.getFontMetrics(Theme.bold(16)).stringWidth(this.intent) + 58;
            Theme.text(graphics2D, Theme.ellipsize(graphics2D, this.subtitle, Theme.plain(14), n5 - n9 - n8), n8, 37, Theme.plain(14), Theme.TEXT_DIM);
        }
        if (!this.intent.isEmpty()) {
            object2 = Theme.bold(16);
            FontMetrics fontMetrics2 = graphics2D.getFontMetrics((Font)object2);
            n4 = Math.max(40, Math.min(n5 - n7 - fontMetrics.stringWidth(this.actor.name) - 32, fontMetrics2.stringWidth(this.intent) + 32));
            n3 = n5 - n4 - 16;
            Color color2 = this.intentColor(this.intentKind);
            Theme.roundFill(graphics2D, n3, 8, n4, 34, 17, Theme.alpha(color2, 46));
            Theme.roundOutline(graphics2D, n3, 8, n4 - 1, 33, 17, Theme.alpha(color2, 200), 1.3f);
            Theme.textCenter(graphics2D, Theme.ellipsize(graphics2D, this.intent, (Font)object2, n4 - 18), n3 + n4 / 2, 32, (Font)object2, color2);
        } else {
            object2 = "\u624b\u724c \u00d7" + this.actor.hand.size();
            if (!this.actor.pendingPotionText().isEmpty()) {
                object2 = this.actor.pendingPotionText();
            }
            object2 = Theme.ellipsize(graphics2D, (String)object2, Theme.plain(14), n5 - n7 - fontMetrics.stringWidth(this.actor.name) - 32);
            Theme.textRight(graphics2D, (String)object2, n5 - 20, 36, Theme.plain(14), Theme.TEXT_FAINT);
        }
        int n10 = n7;
        int n11 = 52;
        n4 = n5 - n7 - 22;
        n3 = 30;
        paintHealth(graphics2D, n10, n11, n4, n3);
        this.statusTips.clear();
        int n13 = n7;
        int n14 = 92;
        n13 = this.chip(graphics2D, n13, n14, "\u4e2d\u6bd2", this.actor.statusOf(StatusType.POISON), Theme.POISON, "\u2620", "\u6bcf\u5c42\u5728\u81ea\u8eab\u56de\u5408\u7ed3\u675f\u65f6\u9020\u6210 " + Settings.poisonDamage(this.actor.maxHp, 1) + " \u70b9\u4f24\u5bb3\uff0c\u968f\u540e\u51cf\u5c111\u5c42\u3002\u4e2d\u6bd2\u4f24\u5bb3\u4e0d\u53d7\u683c\u6321\u5f71\u54cd\u3002");
        n13 = this.chip(graphics2D, n13, n14, "\u865a\u5f31", this.actor.statusOf(StatusType.WEAKEN), Theme.WEAKEN, "\u25bc", "\u653b\u51fb\u4f24\u5bb3\u964d\u4f4e " + Settings.weakDamagePercent + "%\u3002\u76ee\u6807\u81ea\u8eab\u56de\u5408\u7ed3\u675f\u540e\u51cf\u5c111\u56de\u5408\u3002");
        n13 = this.chip(graphics2D, n13, n14, "\u6613\u4f24", this.actor.statusOf(StatusType.VULNERABLE), Theme.ENEMY, "+50%", "\u53d7\u5230\u7684\u653b\u51fb\u4f24\u5bb3\u589e\u52a050%\u3002\u76ee\u6807\u81ea\u8eab\u56de\u5408\u7ed3\u675f\u540e\u51cf\u5c111\u56de\u5408\u3002");
        n13 = this.chip(graphics2D, n13, n14, "\u683c\u6321", this.actor.blockPoints, Theme.BLOCK, "\u25c6", "\u62b5\u6d88\u53d7\u5230\u7684\u653b\u51fb\u4f24\u5bb3\uff0c\u683c\u6321\u503c\u4f1a\u968f\u653b\u51fb\u6d88\u8017\uff0c\u5e76\u5728\u4e0b\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u65f6\u6e05\u7a7a\u3002");
        n13 = this.chip(graphics2D, n13, n14, "\u51b0\u51bb", this.actor.statusOf(StatusType.FROZEN), Theme.BLOCK, "\u51b0", "\u4e0b\u56de\u5408\u4e0d\u80fd\u884c\u52a8\uff0c\u7136\u540e\u51cf\u5c111\u5c42\uff1b\u521a\u6027\u751f\u6548\u671f\u95f4\u51b0\u51bb\u4e0d\u89e6\u53d1\u3002");
        n13 = this.chip(graphics2D, n13, n14, "\u521a\u6027", this.actor.statusOf(StatusType.RIGIDITY) + (this.actor.rigidityActive ? 1 : 0), Theme.GOLD, "\u521a", this.actor.rigidityActive ? "\u521a\u6027\u6b63\u5728\u751f\u6548\uff1a\u8d1f\u9762\u72b6\u6001\u6682\u505c\u6548\u679c\u4e0e\u8870\u51cf\uff0c\u6301\u7eed\u81f3\u4e0b\u6b21\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u3002" : "\u4e0b\u56de\u5408\u8d77\u8d1f\u9762\u72b6\u6001\u5931\u6548\u4e00\u56de\u5408\uff0c\u7136\u540e\u524a\u51cf1\u5c42\u3002\u4e0d\u662f\u8d1f\u9762\u72b6\u6001\u3002");
        if (n13 == n7) {
            Theme.text(graphics2D, "\u65e0\u72b6\u6001", n7, n14 + 19, Theme.plain(14), Theme.TEXT_FAINT);
        }
        if (!this.preview.isEmpty()) {
            object = Theme.plain(13);
            serializable = graphics2D.getFontMetrics((Font)object);
            n2 = Math.min(n5 - 32, ((FontMetrics)serializable).stringWidth(this.preview) + 20);
            n = n5 - n2 - 16;
            int n15 = n6 - 30;
            Theme.roundFill(graphics2D, n, n15, n2, 22, 11, Theme.alpha(this.previewColor, 34));
            Theme.roundOutline(graphics2D, n, n15, n2 - 1, 21, 11, Theme.alpha(this.previewColor, 170), 1.1f);
            Theme.textRight(graphics2D, Theme.ellipsize(graphics2D, this.preview, (Font)object, n2 - 20), n + n2 - 10, n15 + 16, (Font)object, this.previewColor);
        }
        if (this.flash > 0.0) {
            graphics2D.setClip(Theme.pixelBox(0, 0, n5, n6));
            graphics2D.setColor(new Color(255, 255, 255, (int)(70.0 * this.flash)));
            graphics2D.fillRect(0, 0, n5, n6);
            graphics2D.setClip(null);
        }
        if (this.floatAmount != 0) {
            object = (this.floatKind == 1 ? "+" : "-") + this.floatAmount;
            serializable = this.floatKind == 1 ? Theme.HP_GREEN : new Color(16743022);
            n2 = n5 - 70;
            n = (int)(60.0 - this.floatY);
            graphics2D.setFont(Theme.bold(26));
            graphics2D.setColor(new Color(0, 0, 0, 130));
            graphics2D.drawString((String)object, n2 + 2, n + 2);
            graphics2D.setColor((Color)serializable);
            graphics2D.drawString((String)object, n2, n);
        }
        graphics2D.dispose();
    }

    private int chip(Graphics2D graphics2D, int n, int n2, String string, int n3, Color color, String string2, String string3) {
        Object object2;
        if (n3 <= 0) {
            return n;
        }
        int n4 = this.actor.blockPoints > 0 ? 1 : 0;
        for (Object status : StatusType.values()) {
            if (this.actor.statusOf((StatusType)status) <= 0 && (status != StatusType.RIGIDITY || !this.actor.rigidityActive)) continue;
            ++n4;
        }
        boolean bl = n4 >= 5;
        String string4 = (String)(bl ? "" : string2 + " ") + string + " " + n3;
        Font font = Theme.bold(bl ? 11 : 14);
        graphics2D.setFont(font);
        object2 = graphics2D.getFontMetrics();
        int n5 = ((FontMetrics)object2).stringWidth(string4) + (bl ? 12 : 22);
        int n6 = 26;
        Theme.roundFill(graphics2D, n, n2, n5, n6, 13, Theme.mix(Theme.PANEL, color, 0.32));
        Theme.roundOutline(graphics2D, n, n2, n5, n6, 13, Theme.alpha(color, 200), 1.2f);
        Theme.textCenter(graphics2D, string4, n + n5 / 2, n2 + 18, font, Theme.mix(color, Color.WHITE, 0.55));
        String string5 = string.equals("\u683c\u6321") ? "\u70b9" : (string.equals("\u4e2d\u6bd2") || string.equals("\u51b0\u51bb") || string.equals("\u521a\u6027") ? "\u5c42" : "\u56de\u5408");
        this.statusTips.add(new StatusTip(new Rectangle(n, n2, n5, n6), string + " \u00b7 " + n3 + string5 + "\n" + string3));
        return n + n5 + 8;
    }

    private static final class StatusTip {
        final Rectangle bounds;
        final String text;

        StatusTip(Rectangle rectangle, String string) {
            this.bounds = rectangle;
            this.text = string;
        }
    }
}

