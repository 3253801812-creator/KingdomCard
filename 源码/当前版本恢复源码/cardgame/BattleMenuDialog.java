/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.FancyButton;
import cardgame.MusicDialog;
import cardgame.MusicPlayer;
import cardgame.PixelHeroArt;
import cardgame.RouteMapDialog;
import cardgame.RunMap;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

final class BattleMenuDialog {
    private BattleMenuDialog() {
    }

    static boolean show(BattlePanel battlePanel, String string) {
        return BattleMenuDialog.show(battlePanel, string, null);
    }

    static boolean show(BattlePanel battlePanel, String string, RunMap runMap) {
        return BattleMenuDialog.show(battlePanel, string, runMap, null);
    }

    static boolean show(BattlePanel battlePanel, final String string, RunMap runMap, MusicPlayer musicPlayer) {
        boolean[] blArray = new boolean[]{false};
        JDialog jDialog = new JDialog(SwingUtilities.getWindowAncestor(battlePanel), "\u6218\u6597\u83dc\u5355", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel jPanel = new JPanel(new BorderLayout(0, 18));
        jPanel.setBackground(Theme.BG_TOP);
        jPanel.setBorder(BorderFactory.createEmptyBorder(22, 28, 26, 28));
        JPanel jPanel2 = new JPanel(){

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D graphics2D = (Graphics2D)graphics.create();
                Theme.aa(graphics2D);
                PixelHeroArt.paint(graphics2D, string, (this.getWidth() - 80) / 2, 0, 80, 100);
                Theme.textCenter(graphics2D, "\u6218\u6597\u83dc\u5355", this.getWidth() / 2, 130, Theme.bold(25), Theme.TEXT);
                graphics2D.dispose();
            }
        };
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new Dimension(330, 142));
        jPanel.add((Component)jPanel2, "North");
        JPanel jPanel3 = new JPanel();
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new BoxLayout(jPanel3, 1));
        FancyButton fancyButton = new FancyButton("\u7ee7\u7eed\u6218\u6597", FancyButton.Kind.PRIMARY);
        FancyButton fancyButton2 = new FancyButton("\u8fd4\u56de\u4e3b\u754c\u9762", FancyButton.Kind.GHOST);
        JLabel jLabel = new JLabel();
        jLabel.setFont(Theme.plain(13));
        jLabel.setForeground(Theme.TEXT_DIM);
        jLabel.setAlignmentX(0.5f);
        jLabel.setMaximumSize(new Dimension(330, 24));
        Runnable runnable = () -> {
            String string = musicPlayer == null ? "\u968f\u573a\u666f\u81ea\u52a8\u64ad\u653e" : musicPlayer.requested().title;
            jLabel.setText("\u5f53\u524d\u97f3\u4e50\uff1a" + string);
            jLabel.setToolTipText(string);
        };
        runnable.run();
        jPanel3.add(jLabel);
        jPanel3.add(Box.createVerticalStrut(10));
        FancyButton fancyButton3 = new FancyButton("\u97f3\u4e50\u9009\u62e9", FancyButton.Kind.GHOST);
        fancyButton3.setEnabled(musicPlayer != null);
        fancyButton3.onClick(() -> MusicDialog.show(jDialog, musicPlayer, runnable));
        FancyButton fancyButton4 = new FancyButton("\u672c\u5c42\u8def\u7ebf\u56fe", FancyButton.Kind.GOLD);
        fancyButton4.setEnabled(runMap != null);
        fancyButton4.setToolTipText(runMap == null ? "\u5f53\u524d\u4e3a\u7ebf\u6027\u6a21\u5f0f\uff0c\u6ca1\u6709\u5730\u56fe\u5206\u652f" : "\u67e5\u770b\u672c\u5c42\u5df2\u8d70\u8def\u5f84\u548c\u5f53\u524d\u4f4d\u7f6e");
        fancyButton4.onClick(() -> RouteMapDialog.show(jDialog, runMap));
        for (FancyButton fancyButton5 : new FancyButton[]{fancyButton, fancyButton4, fancyButton3, fancyButton2}) {
            fancyButton5.setAlignmentX(0.5f);
            fancyButton5.setPreferredSize(new Dimension(330, 46));
            fancyButton5.setMaximumSize(new Dimension(330, 46));
            jPanel3.add(fancyButton5);
            jPanel3.add(Box.createVerticalStrut(12));
        }
        fancyButton.onClick(jDialog::dispose);
        fancyButton2.onClick(() -> {
            blArray[0] = true;
            jDialog.dispose();
        });
        JLabel jLabel2 = new JLabel("\u8fd4\u56de\u540e\u53ef\u4ece\u5f53\u524d\u8282\u70b9\u5f00\u59cb\u524d\u7684\u5b58\u6863\u7ee7\u7eed\u3002");
        jLabel2.setForeground(Theme.TEXT_DIM);
        jLabel2.setFont(Theme.plain(13));
        jLabel2.setAlignmentX(0.5f);
        jPanel3.add(jLabel2);
        jPanel.add((Component)jPanel3, "Center");
        jDialog.setContentPane(jPanel);
        jDialog.getRootPane().registerKeyboardAction(actionEvent -> jDialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), 2);
        jDialog.setDefaultCloseOperation(2);
        jDialog.setResizable(false);
        jDialog.pack();
        jDialog.setLocationRelativeTo(battlePanel);
        jDialog.setVisible(true);
        return blArray[0];
    }
}

