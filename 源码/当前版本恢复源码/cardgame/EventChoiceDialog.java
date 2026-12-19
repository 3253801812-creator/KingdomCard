/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.MapEventType;
import cardgame.NightBackground;
import cardgame.SceneArt;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.Window;
import java.lang.reflect.InvocationTargetException;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

final class EventChoiceDialog {
    private EventChoiceDialog() {
    }

    static int choose(Component component, MapEventType mapEventType, String string, String string2, String[] stringArray) {
        int[] nArray = new int[]{-1};
        Runnable runnable = () -> {
            nArray[0] = EventChoiceDialog.open(component, mapEventType, string, string2, stringArray);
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
                throw new IllegalStateException("\u65e0\u6cd5\u663e\u793a\u968f\u673a\u4e8b\u4ef6", invocationTargetException.getCause());
            }
        }
        return nArray[0];
    }

    private static int open(Component component, MapEventType mapEventType, String string, String string2, String[] stringArray) {
        Window window = component == null ? null : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, string, Dialog.ModalityType.APPLICATION_MODAL);
        jDialog.setDefaultCloseOperation(mapEventType == MapEventType.TRAPPER ? 0 : 2);
        int[] nArray = new int[]{-1};
        ScenePanel scenePanel = new ScenePanel(mapEventType);
        scenePanel.setLayout(new BorderLayout());
        JPanel jPanel = new JPanel(new BorderLayout(0, 18));
        jPanel.setOpaque(false);
        jPanel.setPreferredSize(new Dimension(500, 620));
        jPanel.setBorder(BorderFactory.createEmptyBorder(36, 20, 32, 38));
        JPanel jPanel2 = new JPanel();
        jPanel2.setOpaque(false);
        jPanel2.setLayout(new BoxLayout(jPanel2, 1));
        TextLabel textLabel = new TextLabel(string, Theme.bold(34), Theme.GOLD, TextLabel.Align.LEFT);
        textLabel.setPreferredSize(new Dimension(440, 56));
        textLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        jPanel2.add(textLabel);
        JTextArea jTextArea = new JTextArea(string2);
        jTextArea.setFont(Theme.plain(19));
        jTextArea.setForeground(Theme.TEXT);
        jTextArea.setOpaque(false);
        jTextArea.setEditable(false);
        jTextArea.setFocusable(false);
        jTextArea.setLineWrap(true);
        jTextArea.setWrapStyleWord(true);
        jTextArea.setPreferredSize(new Dimension(440, 112));
        jPanel2.add(jTextArea);
        jPanel.add((Component)jPanel2, "North");
        JPanel jPanel3 = new JPanel();
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new BoxLayout(jPanel3, 1));
        for (int i = 0; i < stringArray.length; ++i) {
            int n = i;
            FancyButton fancyButton = new FancyButton(stringArray[i], stringArray[i].contains("\u79bb\u5f00") ? FancyButton.Kind.GHOST : FancyButton.Kind.GOLD);
            fancyButton.setPreferredSize(new Dimension(435, 54));
            fancyButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            fancyButton.setAlignmentX(0.0f);
            fancyButton.onClick(() -> {
                nArray[0] = n;
                jDialog.dispose();
            });
            jPanel3.add(fancyButton);
            jPanel3.add(Box.createVerticalStrut(9));
        }
        JScrollPane jScrollPane = new JScrollPane(jPanel3);
        jScrollPane.setBorder(null);
        jScrollPane.setOpaque(false);
        jScrollPane.getViewport().setOpaque(false);
        jScrollPane.getVerticalScrollBar().setUnitIncrement(18);
        jPanel.add((Component)jScrollPane, "Center");
        scenePanel.add((Component)jPanel, "East");
        jDialog.setContentPane(scenePanel);
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        jDialog.setSize(Math.min(1020, dimension.width - 60), Math.min(680, dimension.height - 60));
        jDialog.setMinimumSize(new Dimension(650, 440));
        jDialog.setLocationRelativeTo(component);
        jDialog.setVisible(true);
        return nArray[0];
    }

    private static final class ScenePanel
    extends JPanel {
        private final String scene;

        ScenePanel(MapEventType mapEventType) {
            this.scene = "events/" + mapEventType.name().toLowerCase(Locale.ROOT);
            NightBackground.watch(this);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D graphics2D = (Graphics2D)graphics.create();
            int n = this.getWidth();
            int n2 = this.getHeight();
            SceneArt.paint(graphics2D, this.scene, n, n2);
            graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, new Color(8, 13, 18, 25), Math.max(1, n - 80), 0.0f, new Color(8, 13, 18, 246)));
            graphics2D.fillRect(0, 0, n, n2);
            graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, new Color(0, 0, 0, 0), 0.0f, n2, new Color(5, 9, 14, 90)));
            graphics2D.fillRect(0, 0, n, n2);
            graphics2D.dispose();
        }
    }
}

