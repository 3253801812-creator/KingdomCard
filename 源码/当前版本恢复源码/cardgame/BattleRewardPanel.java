/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattleRewards;
import cardgame.CardRewardPanel;
import cardgame.FancyButton;
import cardgame.PotionRewardPanel;
import cardgame.RelicDialog;
import cardgame.RewardRow;
import cardgame.SceneArt;
import cardgame.Sound;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.CountDownLatch;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

final class BattleRewardPanel
extends JPanel {
    private static final String SUMMARY = "summary";
    private static final String CARDS = "cards";
    private static final String POTION = "potion";
    private final CardLayout pages = new CardLayout();
    private final JPanel summary = new JPanel(null){

        @Override
        protected void paintComponent(Graphics graphics) {
            BattleRewardPanel.this.paintSummary((Graphics2D)graphics);
        }

        @Override
        public void doLayout() {
            BattleRewardPanel.this.layoutSummary();
        }
    };
    private final RewardRow gold = new RewardRow(RewardRow.Kind.GOLD);
    private final RewardRow cards = new RewardRow(RewardRow.Kind.CARD);
    private final RewardRow potion = new RewardRow(RewardRow.Kind.POTION);
    private final RewardRow relic = new RewardRow(RewardRow.Kind.RELIC);
    private final FancyButton proceed = new FancyButton("\u7ee7\u7eed\u524d\u8fdb \u2192", FancyButton.Kind.DANGER);
    private final CardRewardPanel cardPicker = new CardRewardPanel();
    private final PotionRewardPanel potionPicker = new PotionRewardPanel();
    private BattleRewards rewards;
    private CountDownLatch completion = new CountDownLatch(1);

    BattleRewardPanel() {
        this.setOpaque(false);
        this.setLayout(this.pages);
        this.summary.setOpaque(false);
        this.summary.add(this.gold);
        this.summary.add(this.cards);
        this.summary.add(this.potion);
        this.summary.add(this.relic);
        this.summary.add(this.proceed);
        this.proceed.onClick(this::finish);
        this.cardPicker.onBack(this::showSummary);
        this.cardPicker.onChosen(n -> {
            if (this.rewards != null && this.rewards.claimCard(n)) {
                this.showSummary();
            }
        });
        this.add((Component)this.summary, SUMMARY);
        this.add((Component)this.cardPicker, CARDS);
        this.add((Component)this.potionPage(), POTION);
    }

    private JPanel potionPage() {
        JPanel jPanel = new JPanel(new BorderLayout(0, 35));
        jPanel.setOpaque(false);
        TextLabel textLabel = new TextLabel("\u9886\u53d6\u836f\u6c34", Theme.bold(34), Theme.GOLD, TextLabel.Align.CENTER);
        textLabel.setPreferredSize(new Dimension(100, 105));
        jPanel.add((Component)textLabel, "North");
        JPanel jPanel2 = new JPanel(new GridBagLayout());
        jPanel2.setOpaque(false);
        this.potionPicker.setPreferredSize(new Dimension(850, 110));
        jPanel2.add(this.potionPicker);
        jPanel.add((Component)jPanel2, "Center");
        FancyButton fancyButton = new FancyButton("\u8fd4\u56de\u5956\u52b1", FancyButton.Kind.GHOST);
        fancyButton.setPreferredSize(new Dimension(180, 48));
        fancyButton.onClick(this::showSummary);
        JPanel jPanel3 = new JPanel();
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new Dimension(100, 76));
        jPanel3.add(fancyButton);
        jPanel.add((Component)jPanel3, "South");
        return jPanel;
    }

    void awaitRewards(BattleRewards battleRewards) {
        if (SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("\u5956\u52b1\u7b49\u5f85\u4e0d\u80fd\u5360\u7528\u754c\u9762\u7ebf\u7a0b");
        }
        try {
            SwingUtilities.invokeAndWait(() -> this.prepare(battleRewards));
            this.completion.await();
        }
        catch (InterruptedException interruptedException) {
            battleRewards.close();
            Thread.currentThread().interrupt();
        }
        catch (InvocationTargetException invocationTargetException) {
            throw new IllegalStateException("\u65e0\u6cd5\u663e\u793a\u6218\u540e\u5956\u52b1", invocationTargetException.getCause());
        }
    }

    void prepare(BattleRewards battleRewards) {
        this.rewards = battleRewards;
        this.completion = new CountDownLatch(1);
        this.proceed.setEnabled(true);
        this.cardPicker.prepare(battleRewards.cards);
        BattleRewards battleRewards2 = battleRewards;
        this.potionPicker.prepare(battleRewards.hero, battleRewards.potion, n -> this.rewards == battleRewards2 && battleRewards2.claimPotion(n), this::showSummary);
        this.showSummary();
    }

    private void showSummary() {
        if (this.rewards == null) {
            return;
        }
        this.gold.setVisible(this.rewards.gold > 0);
        this.cards.setVisible(!this.rewards.cards.isEmpty());
        this.potion.setVisible(this.rewards.potion != null);
        this.gold.present(this.rewards.gold + " \u91d1\u5e01", this.rewards.hasGold() ? "\u70b9\u51fb\u6536\u4e0b" : "\u5df2\u9886\u53d6", null, this.rewards.hasGold(), () -> {
            if (this.rewards.claimGold()) {
                Sound.blip();
                this.showSummary();
            }
        });
        this.cards.present("\u9009\u62e9\u4e00\u5f20\u5361\u724c", (String)(this.rewards.hasCard() ? "\u4ece" + this.rewards.cards.size() + "\u5f20\u724c\u4e2d\u9009\u62e91\u5f20\u52a0\u5165\u724c\u7ec4" : "\u5df2\u52a0\u5165\u724c\u7ec4"), null, this.rewards.hasCard(), () -> {
            this.cardPicker.prepare(this.rewards.cards);
            this.showPage(CARDS);
        });
        this.potion.present(this.rewards.potion == null ? "\u836f\u6c34" : this.rewards.potion.name, this.rewards.hasPotion() ? this.rewards.potion.desc : "\u5df2\u9886\u53d6", this.rewards.potion, this.rewards.hasPotion(), () -> this.showPage(POTION));
        this.relic.setRelicChoices(this.rewards.relics);
        this.relic.setVisible(!this.rewards.relics.isEmpty());
        this.relic.present("\u7cbe\u82f1\u9057\u7269", (String)(this.rewards.hasRelic() ? "\u4ece " + this.rewards.relics.size() + " \u4ef6\u9057\u7269\u4e2d\u9009\u62e9 1 \u4ef6" : "\u5df2\u9886\u53d6"), null, this.rewards.hasRelic(), this::chooseRelic);
        this.proceed.setLabel(this.rewards.remaining() == 0 ? "\u7ee7\u7eed\u524d\u8fdb \u2192" : "\u8df3\u8fc7\u5269\u4f59\u5956\u52b1 \u2192");
        this.proceed.setToolTipText("\u5df2\u9886\u53d6\u7684\u5956\u52b1\u4f1a\u4fdd\u7559\uff1b\u79bb\u5f00\u540e\u4e0d\u80fd\u518d\u9886\u53d6\u5269\u4f59\u5956\u52b1\u3002");
        this.showPage(SUMMARY);
    }

    private void showPage(String string) {
        this.pages.show(this, string);
        this.revalidate();
        this.repaint();
    }

    private void finish() {
        if (this.rewards == null) {
            return;
        }
        this.rewards.close();
        this.completion.countDown();
        this.proceed.setEnabled(false);
    }

    private void chooseRelic() {
        if (this.rewards == null || !this.rewards.hasRelic()) {
            return;
        }
        int n = RelicDialog.choose(this, "\u7cbe\u82f1\u5956\u52b1 \u00b7 \u9009\u62e9\u4e00\u4ef6\u9057\u7269", this.rewards.relics);
        if (n >= 0 && this.rewards.claimRelic(n)) {
            Sound.blip();
            this.showSummary();
        }
    }

    private Rectangle plate() {
        int n = Math.min(650, Math.max(430, this.getWidth() * 53 / 100));
        int n2 = Math.min(590, Math.max(420, this.getHeight() - 245));
        return new Rectangle(Math.max(38, this.getWidth() / 12), Math.max(125, (this.getHeight() - n2) / 2), n, n2);
    }

    private void layoutSummary() {
        Rectangle rectangle = this.plate();
        int n = rectangle.y + 62;
        for (RewardRow rewardRow : new RewardRow[]{this.gold, this.cards, this.potion, this.relic}) {
            if (!rewardRow.isVisible()) continue;
            rewardRow.setBounds(rectangle.x + 28, n, rectangle.width - 56, 82);
            n += 94;
        }
        this.proceed.setBounds(this.getWidth() - 295, this.getHeight() - 105, 250, 60);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        SceneArt.paint(graphics2D, "interior", this.getWidth(), this.getHeight());
        graphics2D.setColor(new Color(3, 9, 13, 188));
        graphics2D.fillRect(0, 0, this.getWidth(), this.getHeight());
        graphics2D.dispose();
    }

    private void paintSummary(Graphics2D graphics2D) {
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        Rectangle rectangle = this.plate();
        Theme.roundFill(graphics2D2, rectangle.x - 8, rectangle.y - 8, rectangle.width + 16, rectangle.height + 16, 18, new Color(3426126));
        Theme.roundFill(graphics2D2, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 12, new Color(11, 21, 26, 235));
        Theme.roundOutline(graphics2D2, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 12, new Color(6582636), 2.0f);
        int n = rectangle.x - 26;
        int n2 = rectangle.y - 67;
        int n3 = rectangle.width + 52;
        Polygon polygon = new Polygon(new int[]{n, n + 22, n + n3 - 22, n + n3, n + n3 - 10, n + 12}, new int[]{n2 + 18, n2, n2, n2 + 18, n2 + 83, n2 + 83}, 6);
        graphics2D2.setColor(new Color(5850671));
        graphics2D2.translate(0, 5);
        graphics2D2.fillPolygon(polygon);
        graphics2D2.translate(0, -5);
        graphics2D2.setColor(new Color(12559481));
        graphics2D2.fillPolygon(polygon);
        graphics2D2.setColor(new Color(8547657));
        graphics2D2.drawPolygon(polygon);
        Theme.textCenter(graphics2D2, "\u6218\u5229\u54c1", rectangle.x + rectangle.width / 2, n2 + 52, Theme.bold(36), new Color(3485221));
        Theme.textCenter(graphics2D2, "\u6218\u6597\u80dc\u5229 \u00b7 \u70b9\u51fb\u9886\u53d6\u5956\u52b1", rectangle.x + rectangle.width / 2, rectangle.y + 38, Theme.plain(16), new Color(11583425));
        String string = this.rewards != null && this.rewards.remaining() == 0 ? "\u5956\u52b1\u5df2\u5168\u90e8\u9886\u53d6" : "\u53ef\u4ee5\u5206\u522b\u9886\u53d6\uff0c\u4e5f\u53ef\u4ee5\u653e\u5f03\u5269\u4f59\u5956\u52b1";
        Theme.textCenter(graphics2D2, string, rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height - 28, Theme.plain(14), Theme.TEXT_FAINT);
        if (this.rewards != null) {
            Theme.textRight(graphics2D2, "\u91d1\u5e01 " + this.rewards.map.gold() + "    \u836f\u6c34 " + this.rewards.hero.potionCount() + "/" + this.rewards.hero.potionSlotCount(), this.getWidth() - 42, 48, Theme.bold(17), Theme.GOLD);
        }
        graphics2D2.dispose();
    }
}

