/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.BigCardView;
import cardgame.Settings;
import cardgame.TextLabel;
import cardgame.Theme;
import cardgame.Upgrade;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

final class UpgradePanel
extends JPanel {
    private final List<BigCardView> views = new ArrayList<BigCardView>();
    private final JPanel row = new JPanel(null);
    private final TextLabel head = new TextLabel("\u8fc7\u5173\u5956\u52b1 \u00b7 \u4e09\u9009\u4e00", Theme.bold(34), Theme.GOLD, TextLabel.Align.CENTER);
    private volatile Upgrade chosen;
    private CountDownLatch latch = new CountDownLatch(1);

    UpgradePanel() {
        this.setOpaque(false);
        this.setLayout(new BorderLayout());
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.setOpaque(false);
        this.head.setPreferredSize(new Dimension(100, 90));
        jPanel.add((Component)this.head, "Center");
        this.add((Component)jPanel, "North");
        this.row.setOpaque(false);
        this.add((Component)this.row, "Center");
        this.add((Component)new JPanel(){
            {
                this.setOpaque(false);
                this.setPreferredSize(new Dimension(100, 40));
            }
        }, "South");
    }

    Upgrade awaitChoice(List<Upgrade> list, Random random) {
        return this.awaitChoice(list, random, "\u8fc7\u5173\u5956\u52b1 \u00b7 \u4e09\u9009\u4e00");
    }

    Upgrade awaitChoice(final List<Upgrade> list, final Random random, final String string) {
        Runnable runnable = new Runnable(){

            @Override
            public void run() {
                UpgradePanel.this.head.setText(string);
                UpgradePanel.this.prepare(list, random);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(runnable);
            }
            catch (Exception exception) {
                runnable.run();
            }
        }
        try {
            this.latch.await();
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
        return this.chosen;
    }

    void prepare(List<Upgrade> list, Random random) {
        int n;
        this.chosen = null;
        this.latch = new CountDownLatch(1);
        ArrayList<Upgrade> arrayList = new ArrayList<Upgrade>(list);
        Collections.shuffle(arrayList, random);
        ArrayList<Upgrade> arrayList2 = new ArrayList<Upgrade>();
        for (n = 0; n < 3 && n < arrayList.size(); ++n) {
            arrayList2.add((Upgrade)arrayList.get(n));
        }
        this.row.removeAll();
        this.views.clear();
        for (n = 0; n < arrayList2.size(); ++n) {
            Upgrade upgrade = (Upgrade)arrayList2.get(n);
            BigCardView bigCardView2 = new BigCardView("\u2726", upgrade.name, "\u5c40\u5916\u589e\u76ca", upgrade.desc, Theme.GOLD);
            bigCardView2.setListener(bigCardView -> {
                if (this.chosen != null) {
                    return;
                }
                this.chosen = upgrade;
                bigCardView.pulse();
                for (int i = 0; i < this.views.size(); ++i) {
                    this.views.get(i).setDim(this.views.get(i) != bigCardView);
                }
                Timer timer = new Timer(Settings.pickDelayMs, actionEvent -> this.latch.countDown());
                timer.setRepeats(false);
                timer.start();
            });
            this.views.add(bigCardView2);
            this.row.add(bigCardView2);
        }
        this.row.revalidate();
        this.row.repaint();
    }

    boolean tickFx(double d) {
        boolean bl = false;
        for (int i = 0; i < this.views.size(); ++i) {
            if (!this.views.get(i).tickFx(d)) continue;
            bl = true;
        }
        return bl;
    }

    boolean robotStep() {
        if (this.chosen == null && !this.views.isEmpty()) {
            BattlePanel.click(this.views.get(0));
            return true;
        }
        return false;
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int n = this.row.getWidth();
        int n2 = this.row.getHeight();
        int n3 = 300;
        int n4 = 240;
        int n5 = 26;
        int n6 = this.views.size();
        if (n6 == 0) {
            return;
        }
        int n7 = n3 * n6 + n5 * (n6 - 1);
        int n8 = Math.max(10, (n - n7) / 2);
        int n9 = Math.max(10, (n2 - n4) / 2);
        for (int i = 0; i < n6; ++i) {
            this.views.get(i).setBounds(n8 + i * (n3 + n5), n9, n3, n4);
        }
    }
}

