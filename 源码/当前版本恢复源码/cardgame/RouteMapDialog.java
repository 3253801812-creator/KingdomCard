/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.PanelFrame;
import cardgame.RouteMapPanel;
import cardgame.RunMap;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

final class RouteMapDialog {
    private RouteMapDialog() {
    }

    static void show(Window window, RunMap runMap) {
        JDialog jDialog = new JDialog(window, "\u672c\u5c42\u8def\u7ebf\u56fe", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel jPanel = new JPanel(new BorderLayout(0, 14));
        jPanel.setBackground(Theme.BG_TOP);
        jPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel jLabel = new JLabel("\u7b2c\u4e00\u5c42 \u00b7 \u5df2\u8d70\u8def\u7ebf", 0);
        jLabel.setFont(Theme.bold(26));
        jLabel.setForeground(Theme.GOLD);
        JLabel jLabel2 = new JLabel("\u91d1\u7ebf\uff1a\u5df2\u8d70\u8def\u5f84\u3000\u7070\u8272\u865a\u7ebf\uff1a\u672a\u9009\u5206\u652f\u3000\u84dd\u5708\uff1a\u5f53\u524d\u4f4d\u7f6e", 0);
        jLabel2.setForeground(Theme.TEXT_DIM);
        jLabel2.setFont(Theme.plain(14));
        JPanel jPanel2 = new JPanel(new GridLayout(2, 1, 0, 8));
        jPanel2.setOpaque(false);
        jPanel2.add(jLabel);
        jPanel2.add(jLabel2);
        jPanel.add((Component)jPanel2, "North");
        JScrollPane jScrollPane = new JScrollPane(new RouteMapPanel(runMap));
        jScrollPane.setBorder(new PanelFrame(PanelFrame.Style.STONE));
        jScrollPane.getVerticalScrollBar().setUnitIncrement(28);
        jPanel.add((Component)jScrollPane, "Center");
        FancyButton fancyButton = new FancyButton("\u8fd4\u56de\u6218\u6597\u83dc\u5355", FancyButton.Kind.PRIMARY);
        fancyButton.onClick(jDialog::dispose);
        jPanel.add((Component)fancyButton, "South");
        jDialog.setContentPane(jPanel);
        jDialog.setDefaultCloseOperation(2);
        jDialog.setSize(new Dimension(840, 700));
        jDialog.setMinimumSize(new Dimension(620, 460));
        jDialog.getRootPane().registerKeyboardAction(actionEvent -> jDialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), 2);
        jDialog.setLocationRelativeTo(window);
        jDialog.setVisible(true);
    }
}

