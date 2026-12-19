/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.FancyButton;
import cardgame.RewardCardView;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JPanel;

final class CardRewardPanel
extends JPanel {
    private final List<RewardCardView> views = new ArrayList<RewardCardView>();
    private final JPanel row = new JPanel(null);
    private final FancyButton back = new FancyButton("\u8fd4\u56de\u5956\u52b1", FancyButton.Kind.GHOST);
    private IntConsumer onChosen = n -> {};
    private boolean picked;
    private int generation;

    CardRewardPanel() {
        this.setOpaque(false);
        this.setLayout(new BorderLayout());
        TextLabel textLabel = new TextLabel("\u9009\u62e9\u4e00\u5f20\u5361\u724c", Theme.bold(34), Theme.GOLD, TextLabel.Align.CENTER);
        textLabel.setPreferredSize(new Dimension(100, 90));
        this.add((Component)textLabel, "North");
        this.row.setOpaque(false);
        this.add((Component)this.row, "Center");
        JPanel jPanel = new JPanel();
        jPanel.setOpaque(false);
        jPanel.setPreferredSize(new Dimension(100, 76));
        this.back.setPreferredSize(new Dimension(180, 48));
        jPanel.add(this.back);
        this.add((Component)jPanel, "South");
    }

    void onChosen(IntConsumer intConsumer) {
        this.onChosen = intConsumer;
    }

    void onBack(Runnable runnable) {
        this.back.onClick(runnable);
    }

    void prepare(List<Card> list) {
        ++this.generation;
        int n = this.generation;
        this.picked = false;
        this.row.removeAll();
        this.views.clear();
        for (int i = 0; i < list.size(); ++i) {
            int n2 = i;
            RewardCardView rewardCardView = new RewardCardView(list.get(i), () -> {
                if (this.picked || this.generation != n) {
                    return;
                }
                this.picked = true;
                this.onChosen.accept(n2);
            });
            this.views.add(rewardCardView);
            this.row.add(rewardCardView);
        }
        this.revalidate();
        this.repaint();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int n = this.views.size();
        if (n == 0) {
            return;
        }
        int n2 = 28;
        int n3 = Math.max(110, Math.min(300, (this.row.getWidth() - 80 - n2 * (n - 1)) / n));
        int n4 = Math.min(this.row.getHeight() - 35, (int)((double)(n3 - 30) * 200.0 / 148.0) + 30);
        n3 = Math.min(n3, (int)((double)(n4 - 30) * 148.0 / 200.0) + 30);
        int n5 = n * n3 + n2 * (n - 1);
        int n6 = (this.row.getWidth() - n5) / 2;
        int n7 = Math.max(10, (this.row.getHeight() - n4) / 2);
        for (int i = 0; i < n; ++i) {
            this.views.get(i).setBounds(n6 + i * (n3 + n2), n7, n3, n4);
        }
    }
}

