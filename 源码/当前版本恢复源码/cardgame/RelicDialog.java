/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.PanelFrame;
import cardgame.Relic;
import cardgame.RelicArt;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Window;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

final class RelicDialog {
    private RelicDialog() {
    }

    static int choose(Component component, String string, List<Relic> list) {
        return RelicDialog.show(component, string, list, true);
    }

    static void showOwned(Component component, List<Relic> list) {
        RelicDialog.show(component, "\u672c\u5c40\u9057\u7269", list, false);
    }

    private static int show(Component component, String string, List<Relic> list, boolean bl) {
        int[] nArray = new int[]{-1};
        Runnable runnable = () -> {
            nArray[0] = RelicDialog.open(component, string, list, bl);
        };
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(runnable);
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            catch (InvocationTargetException invocationTargetException) {
                throw new IllegalStateException("\u65e0\u6cd5\u663e\u793a\u9057\u7269", invocationTargetException.getCause());
            }
        }
        return nArray[0];
    }

    private static int open(Component component, String string, List<Relic> list, boolean bl) {
        JComponent jComponent;
        Object object;
        Window window = component == null ? null : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, string, Dialog.ModalityType.APPLICATION_MODAL);
        jDialog.setDefaultCloseOperation(2);
        jDialog.getContentPane().setBackground(Theme.BG_BOTTOM);
        jDialog.setLayout(new BorderLayout(0, 12));
        JLabel jLabel = new JLabel(string, 0);
        jLabel.setFont(Theme.bold(29));
        jLabel.setForeground(Theme.GOLD);
        jLabel.setBorder(BorderFactory.createEmptyBorder(20, 12, 4, 12));
        jDialog.add((Component)jLabel, "North");
        JPanel jPanel = new JPanel();
        jPanel.setBackground(Theme.BG_BOTTOM);
        jPanel.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        jPanel.setLayout(new BoxLayout(jPanel, 1));
        int[] nArray = new int[]{-1};
        for (int i = 0; i < list.size(); ++i) {
            object = list.get(i);
            jComponent = new JButton("<html><b>" + ((Relic)((Object)object)).name + "</b><br>" + ((Relic)((Object)object)).description + "</html>");
            jComponent.setFont(Theme.plain(17));
            jComponent.setForeground(Theme.TEXT);
            jComponent.setBackground(Theme.PANEL_HI);
            jComponent.setBorder(BorderFactory.createCompoundBorder(new PanelFrame(PanelFrame.Style.GOLD), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            ((AbstractButton)jComponent).setFocusPainted(false);
            ((AbstractButton)jComponent).setHorizontalAlignment(2);
            ((AbstractButton)jComponent).setIconTextGap(17);
            jComponent.setPreferredSize(new Dimension(680, 108));
            jComponent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
            jComponent.setAlignmentX(0.0f);
            if (RelicArt.image((Relic)((Object)object), 84) != null) {
                ((AbstractButton)jComponent).setIcon(new ImageIcon(RelicArt.image((Relic)((Object)object), 84)));
            }
            if (bl) {
                int n = i;
                jComponent.setCursor(Cursor.getPredefinedCursor(12));
                ((AbstractButton)jComponent).addActionListener(actionEvent -> {
                    Sound.uiStone();
                    nArray[0] = n;
                    jDialog.dispose();
                });
            } else {
                jComponent.setCursor(Cursor.getDefaultCursor());
            }
            jPanel.add(jComponent);
            jPanel.add(Box.createVerticalStrut(10));
        }
        JScrollPane jScrollPane = new JScrollPane(jPanel);
        jScrollPane.setBorder(null);
        jScrollPane.getVerticalScrollBar().setUnitIncrement(20);
        jDialog.add((Component)jScrollPane, "Center");
        object = new FancyButton(bl ? "\u8fd4\u56de" : "\u5173\u95ed", FancyButton.Kind.GHOST);
        ((JComponent)object).setPreferredSize(new Dimension(145, 44));
        ((FancyButton)object).onClick(jDialog::dispose);
        jComponent = new JPanel();
        jComponent.setBackground(Theme.BG_BOTTOM);
        jComponent.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        jComponent.add((Component)object);
        jDialog.add((Component)jComponent, "South");
        jDialog.setSize(760, Math.min(650, 175 + list.size() * 118));
        jDialog.setLocationRelativeTo(component);
        jDialog.setVisible(true);
        return nArray[0];
    }
}

