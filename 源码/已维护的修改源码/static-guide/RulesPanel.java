/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.PanelFrame;
import cardgame.RuleGuide;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

final class RulesPanel
extends JPanel {
    private Runnable onBack;
    private final FancyButton backBtn = new FancyButton("\u8fd4\u56de\u9009\u89d2", FancyButton.Kind.PRIMARY);
    private final JTextArea text = new JTextArea(RuleGuide.overview());
    private final JScrollPane scroll = new JScrollPane(this.text, 20, 31);

    RulesPanel() {
        this.setOpaque(false);
        this.setLayout(new BorderLayout(0, 10));
        this.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));
        TextLabel textLabel = new TextLabel("新手须知", Theme.bold(34), Theme.TEXT, TextLabel.Align.CENTER);
        textLabel.setPreferredSize(new Dimension(100, 70));
        this.add((Component)textLabel, "North");
        this.text.setEditable(false);
        this.text.setLineWrap(true);
        this.text.setWrapStyleWord(true);
        this.text.setFont(Theme.plain(16));
        this.text.setForeground(Theme.TEXT);
        this.text.setBackground(Theme.PANEL);
        this.text.setMargin(new Insets(22, 26, 22, 26));
        this.text.setCaretPosition(0);
        this.scroll.setBorder(new PanelFrame(PanelFrame.Style.STONE));
        this.scroll.getViewport().setBackground(Theme.PANEL);
        this.scroll.getVerticalScrollBar().setUnitIncrement(28);
        javax.swing.JTabbedPane tabs=new javax.swing.JTabbedPane();
        tabs.setFont(Theme.plain(16));tabs.setForeground(Theme.TEXT);tabs.setBackground(Theme.PANEL);
        tabs.addTab("新手须知",this.scroll);
        JTextArea details=new JTextArea(RuleGuide.details());details.setEditable(false);details.setLineWrap(true);details.setWrapStyleWord(true);
        details.setFont(Theme.plain(16));details.setForeground(Theme.TEXT);details.setBackground(Theme.PANEL);details.setMargin(new Insets(22,26,22,26));details.setCaretPosition(0);
        JScrollPane detailScroll=new JScrollPane(details);detailScroll.setBorder(new PanelFrame(PanelFrame.Style.STONE));detailScroll.getVerticalScrollBar().setUnitIncrement(28);
        tabs.addTab("规则详情",detailScroll);this.add(tabs,"Center");
        JPanel jPanel = new JPanel();
        jPanel.setOpaque(false);
        this.backBtn.setPreferredSize(new Dimension(180, 44));
        jPanel.add(this.backBtn);
        this.add((Component)jPanel, "South");
        this.backBtn.onClick(() -> {
            if (this.onBack != null) {
                this.onBack.run();
            }
        });
    }

    void setOnBack(Runnable runnable) {
        this.onBack = runnable;
    }

    FancyButton backButton() {
        return this.backBtn;
    }

    JScrollPane rulesScroll() {
        return this.scroll;
    }
}

