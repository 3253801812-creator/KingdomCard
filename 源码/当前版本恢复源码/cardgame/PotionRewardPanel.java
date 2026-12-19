/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.Hero;
import cardgame.Potion;
import cardgame.PotionArt;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.function.IntPredicate;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

final class PotionRewardPanel
extends JPanel {
    private final JLabel icon = new JLabel();
    private final JLabel description = new JLabel();
    private final FancyButton take = new FancyButton("\u6536\u4e0b\u836f\u6c34", FancyButton.Kind.GOLD);
    private Hero hero;
    private Potion reward;
    private IntPredicate claimHandler;
    private Runnable onClaimed;

    PotionRewardPanel() {
        this.setLayout(new BorderLayout(14, 0));
        this.setBackground(Theme.PANEL);
        this.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        this.setPreferredSize(new Dimension(600, 78));
        this.icon.setPreferredSize(new Dimension(64, 60));
        this.description.setFont(Theme.plain(15));
        this.description.setForeground(Theme.TEXT);
        this.take.setPreferredSize(new Dimension(150, 38));
        this.take.onClick(this::chooseAndClaim);
        this.add((Component)this.icon, "West");
        this.add((Component)this.description, "Center");
        this.add((Component)this.take, "East");
        this.setVisible(false);
    }

    void prepare(Hero hero, Potion potion) {
        this.prepare(hero, potion, null, null);
    }

    void prepare(Hero hero, Potion potion, IntPredicate intPredicate, Runnable runnable) {
        this.hero = hero;
        this.reward = potion;
        this.claimHandler = intPredicate;
        this.onClaimed = runnable;
        this.setVisible(hero != null && potion != null);
        if (hero == null || potion == null) {
            return;
        }
        this.icon.setIcon(PotionArt.icon(potion, 60));
        this.description.setText("<html><b>\u989d\u5916\u6389\u843d \u00b7 " + potion.name + "</b><br>" + potion.desc + "</html>");
        this.take.setLabel(hero.potionSlotsFull() ? "\u66ff\u6362\u4e00\u74f6" : "\u6536\u4e0b\u836f\u6c34");
        this.take.setEnabled(true);
    }

    private void chooseAndClaim() {
        int n = -1;
        if (this.hero != null && this.hero.potionSlotsFull()) {
            int n2 = this.hero.potionSlotCount();
            Object[] objectArray = new String[n2 + 1];
            for (int i = 0; i < n2; ++i) {
                objectArray[i] = "\u66ff\u6362" + this.hero.potionAt((int)i).name;
            }
            objectArray[n2] = "\u4fdd\u7559\u539f\u6709\u836f\u6c34";
            n = JOptionPane.showOptionDialog(this, "\u9009\u62e9\u8981\u66ff\u6362\u7684\u836f\u6c34\uff1b\u53d6\u6d88\u4f1a\u4fdd\u7559\u539f\u6709\u836f\u6c34\u3002", "\u836f\u6c34\u69fd\u5df2\u6ee1", -1, 3, PotionArt.icon(this.reward, 64), objectArray, objectArray[n2]);
            if (n < 0 || n >= n2) {
                return;
            }
        }
        this.claim(n);
    }

    boolean claim(int n) {
        if (this.hero == null || this.reward == null) {
            return false;
        }
        if (this.claimHandler != null) {
            if (!this.claimHandler.test(n)) {
                return false;
            }
        } else if (this.hero.potionSlotsFull()) {
            if (n < 0 || n >= this.hero.potionSlotCount()) {
                return false;
            }
            this.hero.setPotionSlot(n, this.reward);
        } else if (!this.hero.addPotion(this.reward)) {
            return false;
        }
        this.reward = null;
        this.take.setLabel("\u5df2\u6536\u4e0b");
        this.take.setEnabled(false);
        if (this.onClaimed != null) {
            this.onClaimed.run();
        }
        return true;
    }
}

