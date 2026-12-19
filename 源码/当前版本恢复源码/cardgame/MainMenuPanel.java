/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.MusicPlayer;
import cardgame.PanelFrame;
import cardgame.SaveGame;
import cardgame.SceneArt;
import cardgame.Settings;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;

final class MainMenuPanel
extends JPanel {
    private Runnable onContinue;
    private Runnable onSinglePlayer;
    private Runnable onCompendium;
    private Runnable onSettings;
    private Runnable onExit;
    private Runnable onMusic;
    private final FancyButton musicBtn = new FancyButton("\u97f3\u4e50\u9009\u62e9", FancyButton.Kind.GHOST);
    private final JLabel nowMusic = new JLabel("\u5f53\u524d\u97f3\u4e50\uff1aSubspace");
    private final FancyButton continueBtn = new FancyButton("\u7ee7\u7eed\u5192\u9669", FancyButton.Kind.PRIMARY);
    private final FancyButton settingsBtn = new FancyButton("\u8bbe\u7f6e", FancyButton.Kind.GHOST);
    private final FancyButton startBtn = new FancyButton("\u5f00\u59cb\u5192\u9669", FancyButton.Kind.PRIMARY);
    private final FancyButton moreBtn = new FancyButton("\u66f4\u591a\u9009\u9879", FancyButton.Kind.GHOST);
    private final JPopupMenu moreMenu = new JPopupMenu();

    MainMenuPanel() {
        this.setOpaque(false);
        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createEmptyBorder(68, 88, 38, 70));
        JPanel jPanel = new JPanel();
        jPanel.setOpaque(false);
        jPanel.setLayout(new BoxLayout(jPanel, 1));
        jPanel.setPreferredSize(new Dimension(370, 500));
        JLabel jLabel = new JLabel("\u738b\u56fd\u5361\u724c");
        jLabel.setFont(Theme.font(1, 40));
        jLabel.setForeground(Theme.TEXT);
        jPanel.add(jLabel);
        jPanel.add(Box.createVerticalStrut(12));
        JLabel jLabel2 = new JLabel("\u6784\u7b51\u724c\u7ec4 \u00b7 \u63a2\u7d22\u738b\u56fd");
        jLabel2.setFont(Theme.plain(15));
        jLabel2.setForeground(Theme.TEXT_DIM);
        jPanel.add(jLabel2);
        jPanel.add(Box.createVerticalGlue());
        this.prepareButton(this.continueBtn, 52);
        this.prepareButton(this.startBtn, 52);
        this.prepareButton(this.moreBtn, 40);
        this.continueBtn.onClick(() -> MainMenuPanel.run(this.onContinue));
        this.startBtn.onClick(() -> MainMenuPanel.run(this.onSinglePlayer));
        jPanel.add(this.continueBtn);
        jPanel.add(Box.createVerticalStrut(14));
        jPanel.add(this.startBtn);
        jPanel.add(Box.createVerticalStrut(12));
        jPanel.add(this.moreBtn);
        jPanel.add(Box.createVerticalStrut(24));
        this.nowMusic.setFont(Theme.plain(12));
        this.nowMusic.setForeground(Theme.TEXT_FAINT);
        this.nowMusic.setMaximumSize(new Dimension(340, 24));
        jPanel.add(this.nowMusic);
        jPanel.add(Box.createVerticalStrut(32));
        this.add((Component)jPanel, "West");
        JLabel jLabel3 = new JLabel("designed by Freelix&xtc");
        jLabel3.setFont(Theme.plain(12));
        jLabel3.setForeground(Theme.TEXT_FAINT);
        this.add((Component)jLabel3, "South");
        this.moreMenu.setBorder(new PanelFrame(PanelFrame.Style.STONE));
        this.moreMenu.setBackground(Theme.PANEL);
        FancyButton fancyButton = new FancyButton("\u5361\u724c\u56fe\u9274", FancyButton.Kind.GHOST);
        FancyButton fancyButton2 = new FancyButton("\u9000\u51fa\u6e38\u620f", FancyButton.Kind.GHOST);
        for (FancyButton fancyButton3 : new FancyButton[]{fancyButton, this.settingsBtn, this.musicBtn, fancyButton2}) {
            fancyButton3.setPreferredSize(new Dimension(230, 42));
            this.moreMenu.add(fancyButton3);
        }
        fancyButton.onClick(() -> {
            this.moreMenu.setVisible(false);
            MainMenuPanel.run(this.onCompendium);
        });
        this.settingsBtn.onClick(() -> {
            this.moreMenu.setVisible(false);
            MainMenuPanel.run(this.onSettings);
            this.refreshSettingsText();
        });
        this.musicBtn.onClick(() -> {
            this.moreMenu.setVisible(false);
            MainMenuPanel.run(this.onMusic);
        });
        fancyButton2.onClick(() -> {
            this.moreMenu.setVisible(false);
            MainMenuPanel.run(this.onExit);
        });
        this.moreBtn.onClick(() -> {
            if (this.moreMenu.isVisible()) {
                this.moreMenu.setVisible(false);
            } else if (this.moreBtn.isShowing()) {
                this.moreMenu.show(this.moreBtn, 0, this.moreBtn.getHeight() + 6);
            }
        });
        this.refreshContinue();
        this.getInputMap(2).put(KeyStroke.getKeyStroke("ENTER"), "primary");
        this.getInputMap(2).put(KeyStroke.getKeyStroke("SPACE"), "primary");
        this.getInputMap(2).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        this.getActionMap().put("primary", new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                Sound.uiStone();
                if (MainMenuPanel.this.continueBtn.isVisible()) {
                    MainMenuPanel.run(MainMenuPanel.this.onContinue);
                } else {
                    MainMenuPanel.run(MainMenuPanel.this.onSinglePlayer);
                }
            }
        });
        this.getActionMap().put("close", new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                if (MainMenuPanel.this.moreMenu.isVisible()) {
                    MainMenuPanel.this.moreMenu.setVisible(false);
                }
            }
        });
    }

    private void prepareButton(FancyButton fancyButton, int n) {
        fancyButton.setAlignmentX(0.0f);
        fancyButton.setMaximumSize(new Dimension(340, n));
        fancyButton.setPreferredSize(new Dimension(340, n));
    }

    void setOnContinue(Runnable runnable) {
        this.onContinue = runnable;
    }

    void setOnSinglePlayer(Runnable runnable) {
        this.onSinglePlayer = runnable;
    }

    void setOnCompendium(Runnable runnable) {
        this.onCompendium = runnable;
    }

    void setOnSettings(Runnable runnable) {
        this.onSettings = runnable;
    }

    void setOnMusic(Runnable runnable) {
        this.onMusic = runnable;
    }

    void setOnExit(Runnable runnable) {
        this.onExit = runnable;
    }

    void refreshContinue() {
        SaveGame saveGame = SaveGame.exists() ? SaveGame.load() : null;
        boolean bl = saveGame != null;
        this.continueBtn.setVisible(bl);
        this.continueBtn.setEnabled(bl);
        this.continueBtn.setLabel("\u7ee7\u7eed\u5192\u9669");
        this.continueBtn.setToolTipText(bl ? saveGame.summary() : null);
        this.startBtn.setLabel(bl ? "\u5f00\u59cb\u65b0\u5192\u9669" : "\u5f00\u59cb\u5192\u9669");
        this.startBtn.setKind(bl ? FancyButton.Kind.GHOST : FancyButton.Kind.PRIMARY);
        this.prepareButton(this.startBtn, bl ? 40 : 52);
        this.revalidate();
        this.repaint();
    }

    boolean robotContinue() {
        if (this.onContinue == null || !this.continueBtn.isVisible() || !this.continueBtn.isEnabled()) {
            return false;
        }
        MainMenuPanel.run(this.onContinue);
        return true;
    }

    boolean robotSinglePlayer() {
        if (this.onSinglePlayer == null) {
            return false;
        }
        MainMenuPanel.run(this.onSinglePlayer);
        return true;
    }

    void refreshSettingsText() {
        this.settingsBtn.setLabel("\u8bbe\u7f6e");
    }

    void refreshMusic(MusicPlayer musicPlayer) {
        String string = "\u5f53\u524d\u97f3\u4e50\uff1a" + musicPlayer.requested().title + (musicPlayer.isManual() ? " \u00b7 \u624b\u52a8" : " \u00b7 \u81ea\u52a8") + (Settings.musicEnabled ? "" : "\uff08\u5df2\u5173\u95ed\uff09");
        this.nowMusic.setText(string);
        this.nowMusic.setToolTipText(string + " / " + musicPlayer.requested().artist);
    }

    FancyButton musicButton() {
        return this.musicBtn;
    }

    String musicText() {
        return this.nowMusic.getText();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (this.getWidth() <= 0 || this.getHeight() <= 0) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        SceneArt.paint(graphics2D, "exterior", this.getWidth(), this.getHeight());
        graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, new Color(12, 18, 25, 220), (float)this.getWidth() * 0.78f, 0.0f, new Color(12, 18, 25, 15)));
        graphics2D.fillRect(0, 0, this.getWidth(), this.getHeight());
        graphics2D.dispose();
    }

    private static void run(Runnable runnable) {
        if (runnable != null) {
            runnable.run();
        }
    }
}

