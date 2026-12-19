/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.FancyButton;
import cardgame.Settings;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicSliderUI;

final class SettingsPanel
extends JPanel {
    private Runnable onBack;
    private final FancyButton soundBtn = new FancyButton("\u97f3\u6548\uff1a\u5f00", FancyButton.Kind.GHOST);
    private final FancyButton testBtn = new FancyButton("\u8bd5\u542c\u97f3\u6548", FancyButton.Kind.GHOST);
    private final FancyButton backBtn = new FancyButton("\u8fd4\u56de\u4e3b\u83dc\u5355", FancyButton.Kind.PRIMARY);
    private final FancyButton musicBtn = new FancyButton("\u97f3\u4e50\uff1a\u5f00", FancyButton.Kind.GOLD);
    private final JLabel musicLevel = new JLabel();
    private final JSlider musicVolume = new JSlider(0, 100, Settings.musicVolume);

    SettingsPanel() {
        this.setOpaque(false);
        this.setLayout(new BorderLayout());
        JLabel jLabel = new JLabel("\u8bbe\u7f6e");
        jLabel.setForeground(Theme.GOLD);
        jLabel.setFont(Theme.bold(42));
        jLabel.setHorizontalAlignment(0);
        jLabel.setBorder(BorderFactory.createEmptyBorder(72, 0, 12, 0));
        this.add((Component)jLabel, "North");
        JPanel jPanel = new JPanel();
        jPanel.setOpaque(false);
        jPanel.setLayout(new BoxLayout(jPanel, 1));
        this.musicBtn.setPreferredSize(new Dimension(300, 52));
        this.musicBtn.setMaximumSize(new Dimension(300, 52));
        this.musicBtn.setAlignmentX(0.5f);
        this.musicBtn.onClick(() -> {
            Settings.musicEnabled = !Settings.musicEnabled;
            this.refreshSound();
        });
        jPanel.add(this.musicBtn);
        jPanel.add(Box.createVerticalStrut(12));
        this.musicLevel.setForeground(Theme.TEXT_DIM);
        this.musicLevel.setFont(Theme.plain(14));
        this.musicLevel.setAlignmentX(0.5f);
        jPanel.add(this.musicLevel);
        this.musicVolume.setOpaque(false);
        this.musicVolume.setUI(new BasicSliderUI(this.musicVolume){

            @Override
            protected Dimension getThumbSize() {
                return new Dimension(18, 22);
            }

            @Override
            public void paintFocus(Graphics graphics) {
            }

            @Override
            public void paintTrack(Graphics graphics) {
                Graphics2D graphics2D = (Graphics2D)graphics.create();
                Theme.aa(graphics2D);
                int n = this.trackRect.y + this.trackRect.height / 2 - 4;
                Theme.roundFill(graphics2D, this.trackRect.x, n, this.trackRect.width, 8, 2, Theme.BG_BOTTOM);
                Theme.roundFill(graphics2D, this.trackRect.x, n, Math.max(0, this.xPositionForValue(this.slider.getValue()) - this.trackRect.x), 8, 2, Theme.BORDER);
                Theme.roundOutline(graphics2D, this.trackRect.x, n, this.trackRect.width, 8, 2, Theme.BORDER_SOFT, 1.0f);
                graphics2D.dispose();
            }

            @Override
            public void paintThumb(Graphics graphics) {
                Graphics2D graphics2D = (Graphics2D)graphics.create();
                Theme.aa(graphics2D);
                int n = this.thumbRect.x + this.thumbRect.width / 2;
                int n2 = this.thumbRect.y + this.thumbRect.height / 2;
                Polygon polygon = new Polygon(new int[]{n, n + 7, n, n - 7}, new int[]{n2 - 10, n2, n2 + 10, n2}, 4);
                graphics2D.setColor(Theme.GOLD);
                graphics2D.fill(polygon);
                graphics2D.setColor(Theme.TEXT_DIM);
                graphics2D.draw(polygon);
                graphics2D.dispose();
            }
        });
        this.musicVolume.setPreferredSize(new Dimension(300, 38));
        this.musicVolume.setMaximumSize(new Dimension(300, 38));
        this.musicVolume.setAlignmentX(0.5f);
        this.musicVolume.setFocusable(false);
        this.musicVolume.addChangeListener(changeEvent -> {
            Settings.musicVolume = this.musicVolume.getValue();
            this.musicLevel.setText("\u97f3\u4e50\u97f3\u91cf\uff1a" + Settings.musicVolume + "%");
        });
        this.musicVolume.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (SwingUtilities.isLeftMouseButton(mouseEvent) && SettingsPanel.this.musicVolume.isEnabled()) {
                    Sound.uiStone();
                }
            }
        });
        jPanel.add(this.musicVolume);
        jPanel.add(Box.createVerticalStrut(18));
        this.soundBtn.setPreferredSize(new Dimension(300, 52));
        this.soundBtn.setMaximumSize(new Dimension(300, 52));
        this.soundBtn.setAlignmentX(0.5f);
        this.soundBtn.setClickSound(false);
        this.soundBtn.onClick(() -> {
            Sound.setEnabled(!Sound.enabled());
            Sound.uiStone();
            this.refreshSound();
        });
        jPanel.add(this.soundBtn);
        jPanel.add(Box.createVerticalStrut(16));
        this.testBtn.setPreferredSize(new Dimension(300, 46));
        this.testBtn.setMaximumSize(new Dimension(300, 46));
        this.testBtn.setAlignmentX(0.5f);
        this.testBtn.onClick(Sound::blip);
        jPanel.add(this.testBtn);
        jPanel.add(Box.createVerticalStrut(16));
        JLabel jLabel2 = new JLabel("\u5f53\u524d\u7248\u672c\uff1atv1.74");
        jLabel2.setForeground(Theme.TEXT_DIM);
        jLabel2.setFont(Theme.plain(14));
        jLabel2.setAlignmentX(0.5f);
        jPanel.add(jLabel2);
        jPanel.add(Box.createVerticalStrut(34));
        this.backBtn.setPreferredSize(new Dimension(260, 48));
        this.backBtn.setMaximumSize(new Dimension(260, 48));
        this.backBtn.setAlignmentX(0.5f);
        this.backBtn.onClick(() -> {
            if (this.onBack != null) {
                this.onBack.run();
            }
        });
        jPanel.add(this.backBtn);
        JPanel jPanel2 = new JPanel(new BorderLayout());
        jPanel2.setOpaque(false);
        jPanel2.add((Component)jPanel, "North");
        jPanel2.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        this.add((Component)jPanel2, "Center");
        this.refreshSound();
    }

    void setOnBack(Runnable runnable) {
        this.onBack = runnable;
    }

    void refreshSound() {
        this.musicBtn.setLabel(Settings.musicEnabled ? "\u97f3\u4e50\uff1a\u5f00" : "\u97f3\u4e50\uff1a\u5173");
        this.musicLevel.setText("\u97f3\u4e50\u97f3\u91cf\uff1a" + Settings.musicVolume + "%");
        this.musicVolume.setValue(Settings.musicVolume);
        this.soundBtn.setLabel(Sound.enabled() ? "\u97f3\u6548\uff1a\u5f00" : "\u97f3\u6548\uff1a\u5173");
        this.soundBtn.fitPreferredSize();
        this.soundBtn.setPreferredSize(new Dimension(300, 52));
        this.soundBtn.setMaximumSize(new Dimension(300, 52));
    }

    FancyButton soundButton() {
        return this.soundBtn;
    }

    FancyButton musicButton() {
        return this.musicBtn;
    }

    JSlider musicVolumeSlider() {
        return this.musicVolume;
    }

    FancyButton backButton() {
        return this.backBtn;
    }

    boolean robotToggleSound() {
        BattlePanel.click(this.soundBtn);
        return true;
    }
}

