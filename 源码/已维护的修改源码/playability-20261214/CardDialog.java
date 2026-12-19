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
        PileBrowser.show(component,actor,0);
    }

    static void showCompendium(Component component) {
        CardDialog.showDialog(component, "卡牌图鉴", CardDialog.compendium());
    }

    static CardCompendiumPanel compendium() {
        return new CardCompendiumPanel();
    }

    static JScrollPane sortedGrid(List<Card> list) {
        return CardDialog.grid(CardDialog.sortById(list));
    }

    private static List<Card> sortById(List<Card> list) {
        ArrayList<Card> copy = new ArrayList<>(list);
        copy.sort(java.util.Comparator.comparing(c -> c.id.isEmpty() ? "~" : c.id));
        return copy;
    }

    static int chooseCard(Component component, String string, List<Card> list) {
        final int[] nArray = new int[]{-1};
        final JDialog jDialog = new JDialog(component == null ? null : SwingUtilities.getWindowAncestor(component), string, Dialog.ModalityType.APPLICATION_MODAL);
        CardDetails.escape(jDialog);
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
                    if (!SwingUtilities.isLeftMouseButton(mouseEvent)) return;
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

    static JScrollPane grid(List<Card> list) {
        JComponent jComponent;
        JPanel jPanel = new JPanel(new GridLayout(0, 5, 12, 12));
        jPanel.setBackground(Theme.BG_BOTTOM);
        jPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        if (list.isEmpty()) {
            jComponent = new JLabel("暂无卡牌", 0);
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
        return (JScrollPane)jComponent;
    }

    private static void showDialog(Component component, String string, JComponent jComponent) {
        jComponent.setBackground(Theme.PANEL);
        jComponent.setForeground(Theme.TEXT);
        Window window = component == null ? null : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, string, Dialog.ModalityType.MODELESS);
        CardDetails.escape(jDialog);
        jDialog.getContentPane().setBackground(Theme.BG_BOTTOM);
        jDialog.add(jComponent);
        jDialog.pack();
        jDialog.setLocationRelativeTo(component);
        jDialog.setVisible(true);
    }
}

