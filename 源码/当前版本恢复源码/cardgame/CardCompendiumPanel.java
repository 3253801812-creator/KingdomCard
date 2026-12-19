/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardDialog;
import cardgame.CardRarity;
import cardgame.HeroKind;
import cardgame.NightBackground;
import cardgame.PanelFrame;
import cardgame.SceneArt;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;

final class CardCompendiumPanel
extends JPanel {
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(this.pageLayout);
    private final ButtonGroup selection = new ButtonGroup();
    private final List<JToggleButton> buttons = new ArrayList<JToggleButton>();
    private final List<JScrollPane> categoryPages = new ArrayList<JScrollPane>();
    private final List<String> descriptions = new ArrayList<String>();
    private final JLabel description = new JLabel();

    CardCompendiumPanel() {
        super(new BorderLayout(0, 8));
        List<Card> list;
        this.setBackground(Theme.BG_BOTTOM);
        NightBackground.watch(this);
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel jPanel = new JPanel(new BorderLayout(0, 8));
        jPanel.setOpaque(false);
        JPanel jPanel2 = new JPanel(new GridLayout(2, 1, 0, 6));
        jPanel2.setOpaque(false);
        JPanel jPanel3 = new JPanel(new GridLayout(1, 4, 6, 0));
        JPanel jPanel4 = new JPanel(new GridLayout(1, 5, 6, 0));
        jPanel3.setName("rarityCategories");
        jPanel4.setName("heroCategories");
        jPanel3.setOpaque(false);
        jPanel4.setOpaque(false);
        for (CardRarity enum_ : new CardRarity[]{CardRarity.COMMON, CardRarity.RARE, CardRarity.EPIC, CardRarity.MYTH}) {
            list = CardBook.byRarity(enum_);
            this.addCategory(jPanel3, enum_.cn + " (" + list.size() + ")", list, enum_.cn + "\uff1a" + list.size() + " \u79cd\u724c\uff0c\u6240\u6709\u89d2\u8272\u5747\u53ef\u83b7\u5f97\u3002");
        }
        for (Enum enum_ : HeroKind.values()) {
            list = CardBook.deck(((HeroKind)enum_).cn);
            this.addCategory(jPanel4, ((HeroKind)enum_).cn + " (" + list.size() + ")", list, ((HeroKind)enum_).cn + "\u521d\u59cb\u724c\u7ec4\uff1a" + list.size() + " \u5f20\uff08\u542b\u91cd\u590d\u724c\uff09\u3002\u6240\u6709\u6b63\u5f0f\u724c\u5171\u7528\uff0c\u65e0\u89d2\u8272\u4e13\u5c5e\u9650\u5236\u3002");
        }
        jPanel2.add(jPanel3);
        jPanel2.add(jPanel4);
        this.description.setFont(Theme.plain(14));
        this.description.setForeground(Theme.TEXT_FAINT);
        jPanel.add((Component)jPanel2, "Center");
        jPanel.add((Component)this.description, "South");
        this.add((Component)jPanel, "North");
        this.add((Component)this.pages, "Center");
        this.selectCategory(0);
    }

    private void addCategory(JPanel jPanel, String string, List<Card> list, String string2) {
        int n = this.buttons.size();
        JToggleButton jToggleButton = new JToggleButton(string);
        jToggleButton.setFont(Theme.bold(16));
        jToggleButton.setContentAreaFilled(false);
        jToggleButton.setOpaque(true);
        CardCompendiumPanel.updateButtonStyle(jToggleButton);
        jToggleButton.addItemListener(itemEvent -> CardCompendiumPanel.updateButtonStyle(jToggleButton));
        jToggleButton.setFocusPainted(true);
        jToggleButton.setPreferredSize(new Dimension(150, 38));
        jToggleButton.setToolTipText(string2);
        jToggleButton.addActionListener(actionEvent -> {
            Sound.uiStone();
            this.selectCategory(n);
        });
        this.selection.add(jToggleButton);
        this.buttons.add(jToggleButton);
        jPanel.add(jToggleButton);
        JScrollPane jScrollPane = CardDialog.sortedGrid(list);
        this.categoryPages.add(jScrollPane);
        this.descriptions.add(string2);
        this.pages.add((Component)jScrollPane, Integer.toString(n));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        SceneArt.paint(graphics2D, "interior", this.getWidth(), this.getHeight());
        graphics2D.dispose();
    }

    private static void updateButtonStyle(JToggleButton jToggleButton) {
        jToggleButton.setBackground(jToggleButton.isSelected() ? Theme.PANEL_HI : Theme.PANEL);
        jToggleButton.setForeground(jToggleButton.isSelected() ? Theme.GOLD : Theme.TEXT);
        jToggleButton.setBorder(new PanelFrame(jToggleButton.isSelected() ? PanelFrame.Style.GOLD : PanelFrame.Style.STONE));
    }

    int getCategoryCount() {
        return this.buttons.size();
    }

    String getCategoryTitle(int n) {
        return this.buttons.get(n).getText();
    }

    JScrollPane getCategoryPage(int n) {
        return this.categoryPages.get(n);
    }

    void selectCategory(int n) {
        this.buttons.get(n).setSelected(true);
        this.pageLayout.show(this.pages, Integer.toString(n));
        this.description.setText(this.descriptions.get(n));
    }
}

