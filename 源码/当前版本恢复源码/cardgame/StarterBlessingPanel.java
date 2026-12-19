/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.Card;
import cardgame.CardView;
import cardgame.FancyButton;
import cardgame.Sound;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

final class StarterBlessingPanel
extends JPanel {
    private final JPanel row = new JPanel(null);
    private final TextLabel prompt = new TextLabel("\u6bcf\u5f20\u5019\u9009\uff1a\u7a00\u670970% \u00b7 \u53f2\u8bd730%\u3000\u8bf7\u9009\u62e9\u4e24\u5f20\u52a0\u5165\u724c\u5806", Theme.plain(16), Theme.TEXT_DIM, TextLabel.Align.CENTER);
    private final FancyButton confirm = new FancyButton("\u786e\u8ba4\u52a0\u5165\u724c\u5806\uff080/2\uff09", FancyButton.Kind.PRIMARY);
    private final List<CardView> views = new ArrayList<CardView>();
    private final List<Card> selected = new ArrayList<Card>();
    private volatile List<Card> result = new ArrayList<Card>();
    private CountDownLatch latch = new CountDownLatch(1);
    private boolean completed;

    StarterBlessingPanel() {
        this.setOpaque(false);
        this.setLayout(new BorderLayout(0, 14));
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.setOpaque(false);
        TextLabel textLabel = new TextLabel("\u542f\u7a0b\u795d\u798f \u00b7 \u516d\u9009\u4e8c", Theme.bold(34), Theme.GOLD, TextLabel.Align.CENTER);
        textLabel.setPreferredSize(new Dimension(100, 82));
        jPanel.add((Component)textLabel, "Center");
        this.prompt.setPreferredSize(new Dimension(100, 36));
        jPanel.add((Component)this.prompt, "South");
        this.add((Component)jPanel, "North");
        this.row.setOpaque(false);
        this.add((Component)this.row, "Center");
        JPanel jPanel2 = new JPanel();
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new Dimension(100, 78));
        this.confirm.setPreferredSize(new Dimension(300, 46));
        jPanel2.add(this.confirm);
        this.add((Component)jPanel2, "South");
        this.confirm.onClick(() -> {
            if (this.completed || this.selected.size() != 2) {
                return;
            }
            this.result = new ArrayList<Card>(this.selected);
            this.completed = true;
            this.confirm.setEnabled(false);
            this.latch.countDown();
        });
        this.confirm.setEnabled(false);
    }

    List<Card> awaitChoice(List<Card> list) {
        if (SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("Await blessing on engine thread");
        }
        try {
            SwingUtilities.invokeAndWait(() -> this.prepare(list));
            this.latch.await();
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return new ArrayList<Card>();
        }
        catch (InvocationTargetException invocationTargetException) {
            throw new IllegalStateException("Unable to prepare blessing", invocationTargetException.getCause());
        }
        return new ArrayList<Card>(this.result);
    }

    void prepare(List<Card> list) {
        if (list.size() != 6) {
            throw new IllegalArgumentException("Blessing needs six cards");
        }
        this.selected.clear();
        this.result = new ArrayList<Card>();
        this.completed = false;
        this.latch = new CountDownLatch(1);
        this.row.removeAll();
        this.views.clear();
        this.confirm.setEnabled(false);
        for (Card card : list) {
            CardView cardView2 = new CardView(card);
            cardView2.setToolTipText("<html><body style='width:280px'>" + card.fullText() + "</body></html>");
            cardView2.setListener(cardView -> this.toggle(cardView));
            this.views.add(cardView2);
            this.row.add(cardView2);
        }
        this.refresh();
        this.revalidate();
        this.repaint();
    }

    private void toggle(CardView cardView) {
        if (this.completed) {
            return;
        }
        Card card = cardView.card();
        if (this.selected.contains(card)) {
            this.selected.remove(card);
        } else if (this.selected.size() < 2) {
            this.selected.add(card);
        } else {
            this.prompt.setText("\u5df2\u9009\u4e24\u5f20\uff1b\u8bf7\u5148\u53d6\u6d88\u5176\u4e2d\u4e00\u5f20\uff0c\u518d\u9009\u62e9\u5176\u4ed6\u724c\u3002");
            return;
        }
        Sound.uiStone();
        this.refresh();
    }

    private void refresh() {
        Iterator<CardView> iterator = this.views.iterator();
        while (iterator.hasNext()) {
            CardView cardView;
            int n = this.selected.indexOf((cardView = iterator.next()).card());
            cardView.setSelected(n >= 0);
            cardView.setBadge(n < 0 ? null : String.valueOf(n + 1));
        }
        this.confirm.setLabel("\u786e\u8ba4\u52a0\u5165\u724c\u5806\uff08" + this.selected.size() + "/2\uff09");
        this.confirm.setEnabled(this.selected.size() == 2 && !this.completed);
        this.prompt.setText("\u6bcf\u5f20\u5019\u9009\uff1a\u7a00\u670970% \u00b7 \u53f2\u8bd730%\u3000\u5df2\u9009" + this.selected.size() + "/2\uff08\u518d\u6b21\u70b9\u51fb\u53ef\u53d6\u6d88\uff09");
        this.repaint();
    }

    void tickFx(double d) {
        for (CardView cardView : this.views) {
            if (!cardView.tickFx(d)) continue;
            cardView.repaint();
        }
    }

    boolean robotStep() {
        if (this.completed || this.views.isEmpty()) {
            return false;
        }
        if (this.selected.size() < 2) {
            for (CardView cardView : this.views) {
                if (cardView.isSelected()) continue;
                BattlePanel.click(cardView);
                return true;
            }
        } else {
            BattlePanel.click(this.confirm);
        }
        return true;
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int n = 22;
        int n2 = this.views.size() * 148 + Math.max(0, this.views.size() - 1) * n;
        int n3 = (this.row.getWidth() - n2) / 2;
        int n4 = Math.max(8, (this.row.getHeight() - 244) / 2);
        for (int i = 0; i < this.views.size(); ++i) {
            this.views.get(i).setTarget(n3 + i * (148 + n), n4, 148, 244);
        }
    }

    List<CardView> viewsForTest() {
        return new ArrayList<CardView>(this.views);
    }

    FancyButton confirmForTest() {
        return this.confirm;
    }

    List<Card> resultForTest() {
        return new ArrayList<Card>(this.result);
    }
}

