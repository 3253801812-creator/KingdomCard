/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Fx;
import cardgame.PassiveProc;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

final class PassivePulseFx
implements Fx {
    final String skill;
    private final String detail;
    private final Rectangle actor;
    private final Rectangle row;
    private final Color color;
    private final int panelWidth;
    private double elapsed;

    PassivePulseFx(PassiveProc passiveProc, Rectangle rectangle, Rectangle rectangle2, String string, int n) {
        this.skill = passiveProc.skill;
        this.detail = passiveProc.detail;
        this.actor = new Rectangle(rectangle);
        this.row = new Rectangle(rectangle2);
        this.panelWidth = n;
        this.color = string.equals("\u5bcc\u5546") ? new Color(241, 194, 99) : (string.equals("\u9a91\u58eb") ? new Color(146, 211, 245) : (string.equals("\u4e5e\u4e10") ? new Color(157, 220, 148) : (string.equals("\u9886\u5934\u7f8a") ? new Color(109, 228, 209) : new Color(218, 145, 239))));
    }

    @Override
    public boolean tick(double d) {
        this.elapsed += Math.max(0.0, d) * 33.0;
        return this.elapsed < 850.0;
    }

    @Override
    public void paint(Graphics2D graphics2D) {
        int n;
        float f = (float)Math.min(1.0, Math.min(this.elapsed / 70.0, (850.0 - this.elapsed) / 240.0));
        if (f <= 0.0f) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        graphics2D2.setComposite(AlphaComposite.SrcOver.derive(f));
        graphics2D2.setColor(this.color);
        graphics2D2.setStroke(new BasicStroke(2.5f));
        int n2 = 52 + (int)(this.elapsed / 100.0);
        int n3 = this.actor.x + 67;
        int n4 = this.actor.y + 65;
        graphics2D2.drawOval(n3 - n2, n4 - n2, n2 * 2, n2 * 2);
        for (int i = 0; i < 8; ++i) {
            double d = (double)i * Math.PI / 4.0 + this.elapsed / 650.0;
            n = n3 + (int)(Math.cos(d) * (double)(n2 + 5));
            int n5 = n4 + (int)(Math.sin(d) * (double)(n2 + 5));
            graphics2D2.fillRect(n - 2, n5 - 2, 4, 4);
        }
        if (this.row.width > 0) {
            graphics2D2.drawRoundRect(this.row.x, this.row.y, this.row.width, this.row.height, 12, 12);
        }
        graphics2D2.setFont(Theme.font(1, 15));
        String string = "\u3010" + this.skill + "\u3011 " + this.detail;
        int n6 = Math.min(Math.max(170, graphics2D2.getFontMetrics().stringWidth(string) + 24), Math.max(180, this.panelWidth - 36));
        int n7 = Math.max(12, Math.min(this.actor.x + this.actor.width + 12, this.panelWidth - n6 - 12));
        n = this.actor.y + (this.skill.equals("\u77ed\u5bf8") ? 96 : 56) - (int)(this.elapsed / 160.0);
        graphics2D2.setColor(new Color(15, 23, 30, 231));
        graphics2D2.fillRoundRect(n7, n, n6, 33, 10, 10);
        graphics2D2.setColor(this.color);
        graphics2D2.drawRoundRect(n7, n, n6, 33, 10, 10);
        graphics2D2.setClip(n7 + 8, n, n6 - 16, 33);
        graphics2D2.drawString(string, n7 + 12, n + 23);
        graphics2D2.dispose();
    }
}

