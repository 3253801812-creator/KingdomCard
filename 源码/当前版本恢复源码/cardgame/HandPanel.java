/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Card;
import cardgame.CardMotion;
import cardgame.CardView;
import cardgame.Theme;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

final class HandPanel
extends JPanel {
    private final List<CardView> cards = new ArrayList<CardView>();
    private CardView.Listener listener;
    private Runnable hoverChanged;
    private String emptyText = "\uff08\u624b\u724c\u4e3a\u7a7a\uff09";

    HandPanel() {
        this.setOpaque(false);
        this.setLayout(null);
        this.addMouseWheelListener(this::scrollByWheel);
    }

    void setListener(CardView.Listener listener) {
        this.listener = listener;
    }

    void setHoverChanged(Runnable runnable) {
        this.hoverChanged = runnable;
    }

    void setEmptyText(String string) {
        this.emptyText = string;
        this.repaint();
    }

    List<CardView> setCards(List<Card> list, boolean bl, Actor actor) {
        return this.setCards(list, bl, actor, Collections.emptyList());
    }

    List<CardView> setCards(List<Card> list, boolean bl, Actor actor, List<CardMotion> list2) {
        ArrayList<CardView> arrayList = new ArrayList<CardView>(this.cards);
        Set set = Collections.newSetFromMap(new IdentityHashMap());
        for (CardMotion object2 : list2) {
            if (object2.kind == CardMotion.Kind.DRAW) continue;
            CardView i = null;
            for (CardView cardView : arrayList) {
                if (cardView.card() != object2.card || set.contains(cardView)) continue;
                i = cardView;
                if (!cardView.isSelected()) continue;
                break;
            }
            if (i == null) continue;
            set.add(i);
        }
        Object object3 = new boolean[arrayList.size()];
        ArrayList<CardView> arrayList2 = new ArrayList<CardView>(list.size());
        for (int arrayList22 = 0; arrayList22 < list.size(); ++arrayList22) {
            CardView cardView;
            Card i = list.get(arrayList22);
            cardView = null;
            for (int cardView2 = 0; cardView2 < arrayList.size(); ++cardView2) {
                if (object3[cardView2] != false || set.contains(arrayList.get(cardView2)) || ((CardView)arrayList.get(cardView2)).card() != i) continue;
                object3[cardView2] = true;
                cardView = (CardView)arrayList.get(cardView2);
                break;
            }
            if (cardView == null) {
                CardView cardView3 = new CardView(i);
                cardView3.addMouseWheelListener(this::scrollByWheel);
                cardView3.setListener(this.listener);
                cardView3.setHoverListener(new Runnable(){

                    @Override
                    public void run() {
                        HandPanel.this.doLayout();
                        HandPanel.this.repaint();
                        if (HandPanel.this.hoverChanged != null) {
                            HandPanel.this.hoverChanged.run();
                        }
                    }
                });
                this.add(cardView3);
                cardView = cardView3;
            }
            if (bl && actor != null) {
                cardView.setPlayable(actor.canPlay(i));
            } else {
                cardView.setPlayable(true);
            }
            arrayList2.add(cardView);
        }
        ArrayList<CardView> arrayList3 = new ArrayList<CardView>();
        for (int i = 0; i < arrayList.size(); ++i) {
            if (object3[i] != false) continue;
            arrayList3.add((CardView)arrayList.get(i));
            this.remove((Component)arrayList.get(i));
        }
        this.cards.clear();
        this.cards.addAll(arrayList2);
        this.setSize(this.getPreferredSize());
        this.revalidate();
        this.repaint();
        if (list.size() > arrayList.size()) {
            SwingUtilities.invokeLater(() -> {
                JScrollPane jScrollPane = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
                if (jScrollPane != null) {
                    jScrollPane.getHorizontalScrollBar().setValue(jScrollPane.getHorizontalScrollBar().getMaximum());
                }
            });
        }
        return arrayList3;
    }

    void clearCards() {
        this.cards.clear();
        this.removeAll();
        this.revalidate();
        this.repaint();
    }

    private void scrollByWheel(MouseWheelEvent mouseWheelEvent) {
        JScrollPane jScrollPane = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
        if (jScrollPane == null) {
            return;
        }
        JScrollBar jScrollBar = jScrollPane.getHorizontalScrollBar();
        jScrollBar.setValue(jScrollBar.getValue() + mouseWheelEvent.getUnitsToScroll() * jScrollBar.getUnitIncrement());
        mouseWheelEvent.consume();
    }

    boolean tickFx(double d) {
        boolean bl = false;
        for (int i = 0; i < this.cards.size(); ++i) {
            if (!this.cards.get(i).tickFx(d)) continue;
            bl = true;
        }
        return bl;
    }

    boolean settled() {
        for (int i = 0; i < this.cards.size(); ++i) {
            if (this.cards.get(i).settled()) continue;
            return false;
        }
        return true;
    }

    List<CardView> views() {
        return this.cards;
    }

    @Override
    public Dimension getPreferredSize() {
        int n = Math.max(0, this.cards.size() * 148 + Math.max(0, this.cards.size() - 1) * 6 + 12);
        int n2 = this.getParent() instanceof JViewport ? this.getParent().getWidth() : this.getWidth();
        return new Dimension(Math.max(Math.max(1, n2), n), 254);
    }

    int hoverIndex() {
        for (int i = 0; i < this.cards.size(); ++i) {
            if (!this.cards.get(i).isHover()) continue;
            return i;
        }
        return -1;
    }

    CardView hoveredCard() {
        int n = this.hoverIndex();
        return n < 0 ? null : this.cards.get(n);
    }

    void clearSelection() {
        for (int i = 0; i < this.cards.size(); ++i) {
            this.cards.get(i).setSelected(false);
            this.cards.get(i).setBadge(null);
        }
    }

    @Override
    public void doLayout() {
        int n = this.cards.size();
        if (n == 0) {
            return;
        }
        int n2 = 148;
        int n3 = 244;
        int n4 = n2 + 6;
        int n5 = n2 + n4 * (n - 1);
        int n6 = Math.max(6, (this.getWidth() - n5) / 2);
        int n7 = Math.max(0, this.getHeight() - n3 - 4);
        for (int i = 0; i < n; ++i) {
            int n8 = n7;
            double d = 0.0;
            int n9 = n6 + i * n4;
            n8 = Math.max(0, Math.min(Math.max(0, this.getHeight() - n3), n8));
            this.cards.get(i).setTarget(n9, n8, n2, n3, d);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        if (this.cards.isEmpty()) {
            Theme.textCenter(graphics2D, this.emptyText, this.getWidth() / 2, this.getHeight() / 2, Theme.plain(16), Theme.TEXT_FAINT);
        }
        graphics2D.dispose();
    }
}

