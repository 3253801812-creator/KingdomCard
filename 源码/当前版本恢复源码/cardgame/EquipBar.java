/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardRulesText;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.Hero;
import cardgame.PanelFrame;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

final class EquipBar
extends JComponent {
    private static final int PAD = 8;
    private Hero hero;
    private String signature = "";
    private boolean suppressed = false;

    EquipBar() {
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(280, 150));
    }

    void setHero(Hero hero) {
        String string;
        this.hero = hero;
        this.setToolTipText(hero == null ? null : this.equipmentTooltip(hero));
        String string2 = string = hero == null ? "" : hero.equipSummary() + "|" + hero.bodyArmorCharges + "|" + hero.repeaterTurns + "|" + hero.regenTurns + "|" + hero.blockPoints;
        if (!string.equals(this.signature)) {
            this.signature = string;
            this.repaint();
        }
    }

    private String equipmentTooltip(Hero hero) {
        StringBuilder stringBuilder = new StringBuilder("<html><body style='width:280px'>");
        for (EquipKind equipKind : new EquipKind[]{EquipKind.ARMOR, EquipKind.WEAPON}) {
            Card card = hero.equipped(equipKind);
            stringBuilder.append(equipKind.cn).append("\uff1a").append((String)(card == null ? "\u7a7a" : card.name + " \u00b7 " + CardRulesText.equipment(card))).append("<br>");
        }
        return stringBuilder.append("</body></html>").toString();
    }

    void suppressForTest(boolean bl) {
        this.suppressed = bl;
        this.repaint();
    }

    String slotNameForTest(EquipKind equipKind) {
        if (this.hero == null) {
            return "";
        }
        Card card = this.hero.equipped(equipKind);
        return card == null ? "" : card.name;
    }

    int[] slotRectForTest(EquipKind equipKind) {
        int n = this.rowHeight();
        int n2 = equipKind == EquipKind.ARMOR ? this.titleH() : this.titleH() + n + 8;
        return new int[]{8, n2, Math.max(40, this.getWidth() - 16), n};
    }

    private int titleH() {
        return 17;
    }

    private int rowHeight() {
        int n = this.getHeight() - this.titleH() - 8;
        int n2 = (n - 8) / 2;
        return Math.max(24, n2);
    }

    private int style() {
        int n = this.rowHeight();
        if (n >= 56) {
            return 0;
        }
        return n >= 38 ? 1 : 2;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (this.suppressed) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        Theme.text(graphics2D, "\u88c5\u5907\u680f", 10, 13, Theme.plain(12), Theme.TEXT_FAINT);
        int n2 = this.rowHeight();
        this.drawSlot(graphics2D, EquipKind.ARMOR, 8, this.titleH(), n - 16, n2);
        this.drawSlot(graphics2D, EquipKind.WEAPON, 8, this.titleH() + n2 + 8, n - 16, n2);
        graphics2D.dispose();
    }

    private void drawSlot(Graphics2D graphics2D, EquipKind equipKind, int n, int n2, int n3, int n4) {
        int n5;
        Card card = this.hero == null ? null : this.hero.equipped(equipKind);
        Color color = card == null ? Theme.TEXT_FAINT : Theme.rarityColor(card.rarity);
        Theme.roundVGradient(graphics2D, n, n2, n3, n4, 6, Theme.alpha(Theme.mix(Theme.PANEL, color, 0.22), 236), Theme.alpha(Theme.PANEL, 208));
        Theme.roundOutline(graphics2D, n, n2, n3, n4, 6, Theme.alpha(color, card == null ? 90 : 200), 1.4f);
        PanelFrame.paint(graphics2D, n, n2, n3, n4, new Color(9280422), PanelFrame.Style.STEEL);
        int n6 = this.style();
        Font font = Theme.plain(11);
        Font font2 = Theme.bold(n6 == 2 ? 12 : 14);
        String string = equipKind.cn + "\u683c";
        String string2 = card == null ? "" : (card.id.isEmpty() ? "\u2014" : card.id);
        int n7 = 34;
        int n8 = n + n3 - n7 - 8;
        if (card == null) {
            Theme.text(graphics2D, string, n + 8, n2 + n4 / 2 + 4, font, Theme.alpha(color, 220));
            if (n6 < 2) {
                Theme.text(graphics2D, "\u7a7a", n + 56, n2 + n4 / 2 + 4, font, Theme.TEXT_FAINT);
            }
            return;
        }
        Theme.roundFill(graphics2D, n8, n2 + 5, n7, 15, 4, Theme.alpha(color, 60));
        Theme.textCenter(graphics2D, string2, n8 + n7 / 2, n2 + 16, Theme.plain(10), Theme.alpha(color, 240));
        String string3 = this.remainingText(equipKind, card);
        int n9 = n2 + (n6 == 2 ? n4 / 2 + 4 : 18);
        Theme.text(graphics2D, equipKind.cn, n + 8, n9, font, Theme.TEXT_DIM);
        int n10 = n + 40;
        int n11 = n8 - 8;
        if (n6 == 2 && !string3.isEmpty()) {
            n5 = graphics2D.getFontMetrics(font).stringWidth(string3);
            Theme.textRight(graphics2D, string3, n11, n9, font, Theme.TEXT_DIM);
            n11 -= n5 + 8;
        }
        Theme.text(graphics2D, Theme.ellipsize(graphics2D, card.name, font2, n11 - n10), n10, n9, font2, color);
        if (n6 < 2) {
            n5 = n2 + n4 - 8;
            int n12 = string3.isEmpty() ? 0 : graphics2D.getFontMetrics(font).stringWidth(string3) + 12;
            String string4 = Theme.ellipsize(graphics2D, CardRulesText.equipment(card), font, n3 - 16 - n12);
            Theme.text(graphics2D, string4, n + 8, n5, font, Theme.TEXT_DIM);
            Theme.textRight(graphics2D, string3, n + n3 - 8, n5, font, color);
        }
    }

    private String remainingText(EquipKind equipKind, Card card) {
        if (this.hero == null) {
            return "";
        }
        if (card.equipEffect == EquipEffect.BODY_ARMOR) {
            return "\u5269 " + this.hero.bodyArmorCharges + " \u6b21";
        }
        if (card.equipEffect == EquipEffect.REPEATER) {
            return this.hero.repeaterTurns > 0 ? "\u5269 " + this.hero.repeaterTurns + " \u56de\u5408" : "\u5df2\u5931\u6548";
        }
        if (card.equipEffect == EquipEffect.CHAIN_MAIL) {
            return this.hero.blockPoints > 0 ? "\u683c\u6321 " + this.hero.blockPoints : "\u65e0\u683c\u6321";
        }
        return "";
    }
}

