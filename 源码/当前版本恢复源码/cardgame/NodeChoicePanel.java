/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.BigCardView;
import cardgame.NodeIcon;
import cardgame.RunMap;
import cardgame.Settings;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

final class NodeChoicePanel
extends JPanel {
    private final List<BigCardView> views = new ArrayList<BigCardView>();
    private final JPanel row = new JPanel(null);
    private final TextLabel head = new TextLabel("\u7b2c 1 / 12 \u8282\u70b9 \u00b7 \u4e8c\u9009\u4e00", Theme.bold(34), Theme.GOLD, TextLabel.Align.CENTER);
    private volatile RunMap.Choice chosen;
    private CountDownLatch latch = new CountDownLatch(1);

    NodeChoicePanel() {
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

    RunMap.Choice awaitChoice(RunMap runMap, List<RunMap.Choice> list) {
        final RunMap runMap2 = runMap;
        final ArrayList<RunMap.Choice> arrayList = new ArrayList<RunMap.Choice>(list);
        Runnable runnable = new Runnable(){

            @Override
            public void run() {
                NodeChoicePanel.this.prepare(runMap2, arrayList);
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

    void prepare(RunMap runMap, List<RunMap.Choice> list) {
        this.chosen = null;
        this.latch = new CountDownLatch(1);
        this.head.setText("\u7b2c " + runMap.nodeNumber() + " / 12 \u8282\u70b9 \u00b7 \u4e8c\u9009\u4e00");
        this.row.removeAll();
        this.views.clear();
        for (int i = 0; i < list.size(); ++i) {
            RunMap.Choice choice = list.get(i);
            BigCardView bigCardView2 = new BigCardView("", NodeChoicePanel.nodeTitle(choice), NodeChoicePanel.nodeSubtitle(choice), RunMap.describe(choice), NodeChoicePanel.nodeColor(choice));
            bigCardView2.setEmblemImage(NodeIcon.image(choice.type));
            bigCardView2.setListener(bigCardView -> {
                if (this.chosen != null) {
                    return;
                }
                this.chosen = choice;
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
        int n3 = 320;
        int n4 = 260;
        int n5 = 34;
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

    private static String nodeTitle(RunMap.Choice choice) {
        if (choice.type == RunMap.NodeType.NORMAL) {
            return choice.strong ? "\u5f3a\u602a" : "\u5f31\u602a";
        }
        return choice.type.cn;
    }

    private static String nodeSubtitle(RunMap.Choice choice) {
        if (choice.type == RunMap.NodeType.NORMAL || choice.type == RunMap.NodeType.ELITE) {
            return "\u6218\u6597\u8282\u70b9";
        }
        if (choice.type == RunMap.NodeType.BOSS) {
            return "BOSS \u8282\u70b9";
        }
        return "\u7279\u6b8a\u8282\u70b9";
    }

    private static Color nodeColor(RunMap.Choice choice) {
        switch (choice.type) {
            case ELITE: {
                return Theme.GOLD;
            }
            case BOSS: {
                return Theme.TYPE_ATTACK;
            }
            case CAMPFIRE: {
                return new Color(14256970);
            }
            case CHEST: {
                return Theme.GOLD;
            }
            case SHOP: {
                return Theme.RARITY_RARE;
            }
            case EVENT: {
                return Theme.RARITY_EPIC;
            }
        }
        return choice.strong ? Theme.RARITY_RARE : Theme.TYPE_FUNCTION;
    }
}

