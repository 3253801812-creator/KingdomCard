/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.MusicPlayer;
import cardgame.MusicSelectionPanel;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

final class MusicDialog {
    private MusicDialog() {
    }

    static void show(Component component, MusicPlayer musicPlayer, Runnable runnable) {
        Window window = component instanceof Window ? (Window)component : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, "\u97f3\u4e50\u9009\u62e9", Dialog.ModalityType.APPLICATION_MODAL);
        jDialog.setContentPane(new MusicSelectionPanel(musicPlayer, runnable, jDialog::dispose));
        jDialog.setDefaultCloseOperation(2);
        jDialog.setSize(new Dimension(780, 680));
        jDialog.setMinimumSize(new Dimension(720, 560));
        jDialog.getRootPane().registerKeyboardAction(actionEvent -> jDialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), 2);
        jDialog.setLocationRelativeTo(component);
        jDialog.setVisible(true);
    }
}

