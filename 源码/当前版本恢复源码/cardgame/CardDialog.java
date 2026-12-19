/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Card;
import cardgame.CardCompendiumPanel;
import cardgame.CardView;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

final class CardDialog {
    private CardDialog() {
    }

    static void showPiles(Component component, Actor actor) {
        JTabbedPane jTabbedPane = new JTabbedPane();
        jTabbedPane.addTab("\u62bd\u724c\u5806 " + actor.drawPileView().size(), CardDialog.grid(actor.drawPileView()));
        jTabbedPane.addTab("\u5f03\u724c\u5806 " + actor.discardPileView().size(), CardDialog.grid(actor.discardPileView()));
        jTabbedPane.addTab("\u724c\u5e93 " + actor.masterDeckView().size(), CardDialog.grid(actor.masterDeckView()));
        jTabbedPane.addChangeListener(changeEvent -> Sound.uiStone());
        CardDialog.showDialog(component, "\u724c\u5e93 / \u62bd\u724c\u5806 / \u5f03\u724c\u5806", jTabbedPane);
    }

    static void showCompendium(Component component) {
        CardDialog.showDialog(component, "\u5361\u724c\u56fe\u9274", CardDialog.compendium());
    }

    static CardCompendiumPanel compendium() {
        return new CardCompendiumPanel();
    }

    static JScrollPane sortedGrid(List<Card> list) {
        return CardDialog.grid(CardDialog.sortById(list));
    }

    private static List<Card> sortById(List<Card> list) {
        ArrayList<Card> arrayList = new ArrayList<Card>(list);
        for (int i = 0; i < arrayList.size(); ++i) {
            for (int j = i + 1; j < arrayList.size(); ++j) {
                boolean bl;
                String string = ((Card)arrayList.get((int)i)).id;
                String string2 = ((Card)arrayList.get((int)j)).id;
                boolean bl2 = string.isEmpty() ? !string2.isEmpty() : (bl = !string2.isEmpty() && string2.compareTo(string) < 0);
                if (!bl) continue;
                Card card = (Card)arrayList.get(i);
                arrayList.set(i, (Card)arrayList.get(j));
                arrayList.set(j, card);
            }
        }
        return arrayList;
    }

    static int chooseCard(Component component, String string, List<Card> list) {
        final int[] nArray = new int[]{-1};
        final JDialog jDialog = new JDialog(component == null ? null : SwingUtilities.getWindowAncestor(component), string, Dialog.ModalityType.APPLICATION_MODAL);
        jDialog.setDefaultCloseOperation(2);
        jDialog.getContentPane().setBackground(Theme.BG_BOTTOM);
        JPanel jPanel = new JPanel(new GridLayout(0, 5, 12, 12));
        jPanel.setBackground(Theme.BG_BOTTOM);
        jPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        for (int i = 0; i < list.size(); ++i) {
            final int n = i;
            CardView cardView = new CardView(list.get(i));
            cardView.setPreferredSize(new Dimension(148, 244));
            cardView.addMouseListener(new MouseAdapter(){

                @Override
                public void mousePressed(MouseEvent mouseEvent) {
                    Sound.uiStone();
                    nArray[0] = n;
                    jDialog.dispose();
                }
            });
            jPanel.add(cardView);
        }
        JScrollPane jScrollPane = new JScrollPane(jPanel);
        jScrollPane.getViewport().setBackground(Theme.BG_BOTTOM);
        jScrollPane.setBorder(null);
        jScrollPane.getVerticalScrollBar().setUnitIncrement(24);
        jScrollPane.setPreferredSize(new Dimension(860, 578));
        jDialog.add(jScrollPane);
        jDialog.pack();
        jDialog.setLocationRelativeTo(component);
        Runnable runnable = new Runnable(){

            @Override
            public void run() {
                jDialog.setVisible(true);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(runnable);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        return nArray[0];
    }

    private static JScrollPane grid(List<Card> list) {
        JComponent jComponent;
        JPanel jPanel = new JPanel(new GridLayout(0, 5, 12, 12));
        jPanel.setBackground(Theme.BG_BOTTOM);
        jPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        if (list.isEmpty()) {
            jComponent = new JLabel("\u7a7a", 0);
            jComponent.setForeground(Theme.TEXT_FAINT);
            jPanel.add(jComponent);
        } else {
            for (int i = 0; i < list.size(); ++i) {
                CardView cardView = new CardView(list.get(i));
                cardView.setPreferredSize(new Dimension(148, 244));
                cardView.setMaximumSize(new Dimension(148, 244));
                jPanel.add(cardView);
            }
        }
        jComponent = new JScrollPane(jPanel);
        ((JScrollPane)jComponent).getViewport().setBackground(Theme.BG_BOTTOM);
        jComponent.setBorder(null);
        ((JScrollPane)jComponent).getVerticalScrollBar().setUnitIncrement(24);
        jComponent.setPreferredSize(new Dimension(860, 578));
        return jComponent;
    }

    private static void showDialog(Component component, String string, JComponent jComponent) {
        jComponent.setBackground(Theme.PANEL);
        jComponent.setForeground(Theme.TEXT);
        Window window = component == null ? null : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, string, Dialog.ModalityType.MODELESS);
        jDialog.setDefaultCloseOperation(2);
        jDialog.getContentPane().setBackground(Theme.BG_BOTTOM);
        jDialog.add(jComponent);
        jDialog.pack();
        jDialog.setLocationRelativeTo(component);
        jDialog.setVisible(true);
    }
}

