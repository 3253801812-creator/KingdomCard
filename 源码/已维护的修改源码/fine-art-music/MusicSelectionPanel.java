/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cardgame.FancyButton
 *  cardgame.FancyButton$Kind
 *  cardgame.PanelFrame
 *  cardgame.PanelFrame$Style
 *  cardgame.Settings
 *  cardgame.Theme
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.MusicPlayer;
import cardgame.MusicTrack;
import cardgame.PanelFrame;
import cardgame.Settings;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.Border;

final class MusicSelectionPanel
extends JPanel {
    private final MusicPlayer player;
    private final Runnable changed;
    private final JLabel current = new JLabel();
    private final JLabel mode = new JLabel();
    private final FancyButton automatic = new FancyButton("\u81ea\u52a8\uff1a\u968f\u573a\u666f / \u6218\u6597\u968f\u673a", FancyButton.Kind.GOLD);
    private final FancyButton enabled = new FancyButton("\u97f3\u4e50\uff1a\u5f00", FancyButton.Kind.GHOST);
    private final Map<MusicTrack, FancyButton> tracks = new EnumMap<MusicTrack, FancyButton>(MusicTrack.class);
    private final JScrollPane scroll;

    MusicSelectionPanel(MusicPlayer musicPlayer, Runnable runnable, Runnable runnable2) {
        super(new BorderLayout(0, 14));
        this.player = musicPlayer;
        this.changed = runnable;
        this.setBackground(Theme.BG_TOP);
        this.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel jPanel = new JPanel();
        jPanel.setOpaque(false);
        jPanel.setLayout(new BoxLayout(jPanel, 1));
        JLabel jLabel = MusicSelectionPanel.label("\u97f3\u4e50\u9009\u62e9", 27, Theme.GOLD);
        jPanel.add(jLabel);
        jPanel.add(Box.createVerticalStrut(10));
        this.current.setFont(Theme.bold((int)16));
        this.current.setForeground(Theme.TEXT);
        jPanel.add(this.current);
        this.mode.setFont(Theme.plain((int)13));
        this.mode.setForeground(Theme.TEXT_DIM);
        jPanel.add(Box.createVerticalStrut(5));
        jPanel.add(this.mode);
        jPanel.add(Box.createVerticalStrut(5));
        jPanel.add(MusicSelectionPanel.label("\u624b\u52a8\u9009\u66f2\u5728\u672c\u6b21\u8fd0\u884c\u4e2d\u6301\u7eed\u64ad\u653e\uff1b\u9009\u201c\u81ea\u52a8\u201d\u6062\u590d\u573a\u666f\u97f3\u4e50\u3002", 13, Theme.TEXT_DIM));
        JPanel jPanel2 = new JPanel(new GridLayout(1, 2, 12, 0));
        jPanel2.setOpaque(false);
        jPanel2.setAlignmentX(0.0f);
        jPanel2.add((Component)this.automatic);
        jPanel2.add((Component)this.enabled);
        this.automatic.onClick(() -> {
            musicPlayer.followScenes();
            this.update();
        });
        this.enabled.onClick(() -> {
            Settings.musicEnabled = !Settings.musicEnabled;
            this.update();
        });
        jPanel.add(Box.createVerticalStrut(12));
        jPanel.add(jPanel2);
        this.add((Component)jPanel, "North");
        JPanel jPanel3 = new JPanel();
        jPanel3.setBackground(Theme.BG_BOTTOM);
        jPanel3.setLayout(new BoxLayout(jPanel3, 1));
        for (MusicTrack musicTrack : MusicTrack.values()) {
            JPanel jPanel4 = new JPanel(new BorderLayout(14, 0));
            jPanel4.setBackground(Theme.BG_TOP);
            jPanel4.setBorder(BorderFactory.createCompoundBorder((Border)new PanelFrame(PanelFrame.Style.STEEL), BorderFactory.createEmptyBorder(7, 10, 7, 10)));
            jPanel4.setPreferredSize(new Dimension(640, 70));
            jPanel4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            JPanel jPanel5 = new JPanel(new GridLayout(2, 1));
            jPanel5.setOpaque(false);
            JLabel jLabel2 = MusicSelectionPanel.label(musicTrack.title, 15, Theme.TEXT);
            jLabel2.setToolTipText(musicTrack.title);
            jPanel5.add(jLabel2);
            jPanel5.add(MusicSelectionPanel.label(musicTrack.artist + " \u00b7 " + musicTrack.scene, 12, Theme.TEXT_DIM));
            jPanel4.add((Component)jPanel5, "Center");
            FancyButton fancyButton2 = new FancyButton("\u64ad\u653e", FancyButton.Kind.GHOST);
            fancyButton2.setPreferredSize(new Dimension(86, 42));
            fancyButton2.onClick(() -> {
                musicPlayer.selectManual(musicTrack);
                this.update();
            });
            this.tracks.put(musicTrack, fancyButton2);
            jPanel4.add((Component)fancyButton2, "East");
            jPanel3.add(jPanel4);
            jPanel3.add(Box.createVerticalStrut(8));
        }
        this.scroll = new JScrollPane(jPanel3, 20, 31);
        this.scroll.setBorder((Border)new PanelFrame(PanelFrame.Style.STONE));
        this.scroll.getViewport().setBackground(Theme.BG_BOTTOM);
        this.scroll.getVerticalScrollBar().setUnitIncrement(38);
        this.add((Component)this.scroll, "Center");
        FancyButton fancyButton3 = new FancyButton("\u8fd4\u56de", FancyButton.Kind.PRIMARY);
        fancyButton3.onClick(runnable2);
        this.add((Component)fancyButton3, "South");
        this.refresh();
    }

    private static JLabel label(String string, int n, Color color) {
        JLabel jLabel = new JLabel(string);
        jLabel.setFont(Theme.plain((int)n));
        jLabel.setForeground(color);
        return jLabel;
    }

    private void update() {
        this.refresh();
        if (this.changed != null) {
            this.changed.run();
        }
    }

    private void refresh() {
        MusicTrack musicTrack = this.player.requested();
        this.current.setText("\u5f53\u524d\u66f2\u76ee\uff1a" + musicTrack.title);
        this.current.setToolTipText(musicTrack.title + " / " + musicTrack.artist);
        this.mode.setText((this.player.isManual() ? "\u624b\u52a8\u9009\u66f2" : "\u81ea\u52a8\u64ad\u653e") + " \u00b7 " + (String)(Settings.musicEnabled ? "\u97f3\u91cf " + Settings.musicVolume + "%" : "\u97f3\u4e50\u5df2\u5173\u95ed\uff0c\u5f00\u542f\u540e\u64ad\u653e\u6240\u9009\u66f2\u76ee"));
        this.enabled.setLabel(Settings.musicEnabled ? "\u97f3\u4e50\uff1a\u5f00" : "\u97f3\u4e50\uff1a\u5173");
        this.automatic.setKind(this.player.isManual() ? FancyButton.Kind.GHOST : FancyButton.Kind.GOLD);
        for (Map.Entry<MusicTrack, FancyButton> entry : this.tracks.entrySet()) {
            boolean bl = entry.getKey() == musicTrack;
            entry.getValue().setLabel(bl ? "\u5df2\u9009\u62e9" : "\u64ad\u653e");
            entry.getValue().setKind(bl ? FancyButton.Kind.GOLD : FancyButton.Kind.GHOST);
        }
    }

    FancyButton trackButton(MusicTrack musicTrack) {
        return this.tracks.get((Object)musicTrack);
    }

    FancyButton automaticButton() {
        return this.automatic;
    }

    FancyButton enabledButton() {
        return this.enabled;
    }

    String currentText() {
        return this.current.getText();
    }

    JScrollPane songScroll() {
        return this.scroll;
    }
}
