/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cardgame.ScenePlaylist
 *  cardgame.ScenePlaylist$ShopVisit
 */
package cardgame;

import cardgame.CardDialog;
import cardgame.CardFace;
import cardgame.CardPoolCatalog;
import cardgame.FancyButton;
import cardgame.Hero;
import cardgame.NightBackground;
import cardgame.PanelFrame;
import cardgame.PotionArt;
import cardgame.RunMap;
import cardgame.SceneArt;
import cardgame.ScenePlaylist;
import cardgame.Shop;
import cardgame.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

final class ShopDialog {
    private ShopDialog() {
    }

    static void show(Component component, Hero hero, RunMap runMap) {
        ShopDialog.show(component, hero, runMap, new Shop(hero.rnd, CardPoolCatalog.forHero(hero)));
    }

    static void show(Component component, Hero hero, RunMap runMap, Shop shop) {
        Runnable runnable = () -> ShopDialog.openNow(component, hero, runMap, shop);
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(runnable);
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
        catch (InvocationTargetException invocationTargetException) {
            throw new IllegalStateException("\u65e0\u6cd5\u663e\u793a\u5546\u5e97", invocationTargetException.getCause());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void openNow(Component component, Hero hero, RunMap runMap, Shop shop) {
        Window window = component == null ? null : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, "\u5e9f\u589f\u5546\u5e97", Dialog.ModalityType.APPLICATION_MODAL);
        jDialog.setDefaultCloseOperation(2);
        jDialog.setContentPane(new ShopScreen(jDialog, hero, runMap, shop));
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        jDialog.setSize(Math.min(1080, dimension.width - 60), Math.min(760, dimension.height - 60));
        jDialog.setMinimumSize(new Dimension(760, 540));
        jDialog.setLocationRelativeTo(component);
        try (ScenePlaylist.ShopVisit shopVisit = ScenePlaylist.shop((Component)component);){
            jDialog.setVisible(true);
        }
    }

    private static final class ShopScreen
    extends JPanel {
        private final JDialog dialog;
        private final Hero hero;
        private final RunMap map;
        private final Shop shop;
        private final JLabel gold = new JLabel();
        private final JLabel status = new JLabel("\u6311\u9009\u5361\u724c\u3001\u836f\u6c34\uff0c\u6216\u6574\u7406\u724c\u7ec4\u3002");
        private final JPanel offers = new JPanel();
        private final JScrollPane scroll;

        ShopScreen(JDialog jDialog, Hero hero, RunMap runMap, Shop shop) {
            NightBackground.watch(this);
            this.dialog = jDialog;
            this.hero = hero;
            this.map = runMap;
            this.shop = shop;
            this.setLayout(new BorderLayout());
            this.setOpaque(false);
            JPanel jPanel = new JPanel(new BorderLayout(0, 4));
            jPanel.setOpaque(false);
            jPanel.setBorder(BorderFactory.createEmptyBorder(22, 30, 12, 30));
            JLabel jLabel = new JLabel("\u5e9f\u589f\u5546\u5e97");
            jLabel.setFont(Theme.bold(34));
            jLabel.setForeground(Theme.GOLD);
            jPanel.add((Component)jLabel, "West");
            this.gold.setFont(Theme.bold(26));
            this.gold.setForeground(Theme.GOLD);
            jPanel.add((Component)this.gold, "East");
            this.status.setFont(Theme.plain(16));
            this.status.setForeground(Theme.TEXT_DIM);
            jPanel.add((Component)this.status, "South");
            this.add((Component)jPanel, "North");
            this.offers.setLayout(new BoxLayout(this.offers, 1));
            this.offers.setOpaque(false);
            this.offers.setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));
            this.scroll = new JScrollPane(this.offers);
            this.scroll.setOpaque(false);
            this.scroll.getViewport().setOpaque(false);
            this.scroll.setBorder(null);
            this.scroll.getVerticalScrollBar().setUnitIncrement(24);
            this.add((Component)this.scroll, "Center");
            FancyButton fancyButton = new FancyButton("\u79bb\u5f00\u5546\u5e97", FancyButton.Kind.GHOST);
            fancyButton.setPreferredSize(new Dimension(190, 46));
            fancyButton.onClick(jDialog::dispose);
            JPanel jPanel2 = new JPanel();
            jPanel2.setOpaque(false);
            jPanel2.setBorder(BorderFactory.createEmptyBorder(6, 0, 14, 0));
            jPanel2.add(fancyButton);
            this.add((Component)jPanel2, "South");
            this.refresh();
        }

        private void refresh() {
            int n = this.scroll.getVerticalScrollBar().getValue();
            this.gold.setText("\u25cf  " + this.map.gold() + " \u91d1\u5e01");
            this.offers.removeAll();
            this.offers.add(ShopScreen.section("\u5361\u724c", "\u6240\u6709\u89d2\u8272\u5171\u7528\u5361\u724c"));
            JPanel jPanel = ShopScreen.grid(3, 295);
            for (int i = 0; i < this.shop.cards.size(); ++i) {
                jPanel.add(this.cardTile(i));
            }
            this.offers.add(jPanel);
            this.offers.add(Box.createVerticalStrut(14));
            this.offers.add(ShopScreen.section("\u836f\u6c34", "\u643a\u5e26 " + this.hero.potionCount() + "/" + this.hero.potionSlotCount()));
            JPanel jPanel2 = ShopScreen.grid(2, 148);
            for (int i = 0; i < this.shop.potions.size(); ++i) {
                jPanel2.add(this.potionTile(i));
            }
            this.offers.add(jPanel2);
            this.offers.add(Box.createVerticalStrut(14));
            this.offers.add(ShopScreen.section("\u670d\u52a1", "\u8ba9\u724c\u7ec4\u66f4\u7cbe\u7b80"));
            this.offers.add(this.removeTile());
            this.offers.revalidate();
            this.offers.repaint();
            SwingUtilities.invokeLater(() -> this.scroll.getVerticalScrollBar().setValue(n));
        }

        private JPanel cardTile(int n) {
            final Shop.CardOffer cardOffer = this.shop.cards.get(n);
            JPanel jPanel = ShopScreen.tile(new BorderLayout(0, 5));
            JPanel jPanel2 = new JPanel(new GridBagLayout());
            jPanel2.setOpaque(false);
            JComponent jComponent = new JComponent(){

                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D graphics2D = (Graphics2D)graphics.create();
                    CardFace.paint(graphics2D, cardOffer.card, 0, 0, 148, 200);
                    graphics2D.dispose();
                }
            };
            jComponent.setPreferredSize(new Dimension(148, 200));
            jComponent.setToolTipText(cardOffer.card.name + "\uff1a" + cardOffer.card.fullText());
            jPanel2.add(jComponent);
            jPanel.add((Component)jPanel2, "Center");
            jPanel.add((Component)this.purchaseFooter(cardOffer.price, cardOffer.sold, false, "\u8d2d\u4e70", () -> {
                String string = this.shop.buyCard(n, this.hero, this.map);
                this.status.setText((String)(string == null ? "\u5df2\u8d2d\u5165\u3010" + cardOffer.card.name + "\u3011\u3002" : string));
                this.refresh();
            }), "South");
            return jPanel;
        }

        private JPanel potionTile(int n) {
            Shop.PotionOffer potionOffer = this.shop.potions.get(n);
            JPanel jPanel = ShopScreen.tile(new BorderLayout(14, 4));
            BufferedImage bufferedImage = PotionArt.image(potionOffer.potion, 76);
            JLabel jLabel = new JLabel(bufferedImage == null ? "\u2726" : "", 0);
            if (bufferedImage != null) {
                jLabel.setIcon(new ImageIcon(bufferedImage));
            }
            jLabel.setPreferredSize(new Dimension(88, 88));
            jLabel.setForeground(Theme.GOLD);
            jLabel.setFont(Theme.bold(34));
            jPanel.add((Component)jLabel, "West");
            JLabel jLabel2 = new JLabel("<html><b>" + potionOffer.potion.name + "</b><br>" + potionOffer.potion.desc + "</html>");
            jLabel2.setForeground(Theme.TEXT);
            jLabel2.setFont(Theme.plain(15));
            jPanel.add((Component)jLabel2, "Center");
            jPanel.add((Component)this.purchaseFooter(potionOffer.price, potionOffer.sold, this.hero.potionSlotsFull(), "\u8d2d\u4e70", () -> {
                String string = this.shop.buyPotion(n, this.hero, this.map);
                this.status.setText((String)(string == null ? "\u5df2\u8d2d\u5165\u3010" + potionOffer.potion.name + "\u3011\u3002" : string));
                this.refresh();
            }), "South");
            return jPanel;
        }

        private JPanel removeTile() {
            JPanel jPanel = ShopScreen.tile(new BorderLayout(16, 0));
            jPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));
            JLabel jLabel = new JLabel("<html><b>\u79fb\u9664\u4e00\u5f20\u5361\u724c</b><br>\u4ece\u672c\u5c40\u724c\u7ec4\u4e2d\u6c38\u4e45\u79fb\u9664\u4e00\u5f20\u724c</html>");
            jLabel.setForeground(Theme.TEXT);
            jLabel.setFont(Theme.plain(16));
            jPanel.add((Component)jLabel, "Center");
            JPanel jPanel2 = this.purchaseFooter(this.shop.removePrice, false, false, "\u79fb\u9664", this::removeCard);
            jPanel.add((Component)jPanel2, "East");
            return jPanel;
        }

        private void removeCard() {
            if (this.map.gold() < this.shop.removePrice) {
                this.status.setText("\u91d1\u5e01\u4e0d\u8db3\u3002");
                return;
            }
            if (this.hero.masterDeckView().isEmpty()) {
                this.status.setText("\u724c\u7ec4\u91cc\u6ca1\u6709\u53ef\u4ee5\u79fb\u9664\u7684\u5361\u724c\u3002");
                return;
            }
            int n = CardDialog.chooseCard(this.dialog, "\u9009\u62e9\u8981\u79fb\u9664\u7684\u5361\u724c", this.hero.masterDeckView());
            if (n < 0) {
                return;
            }
            String string = this.hero.masterDeckView().get((int)n).name;
            if (this.hero.removeMasterDeckCard(n)) {
                this.map.spendGold(this.shop.removePrice);
                this.shop.afterRemove();
                this.status.setText("\u5df2\u79fb\u9664\u3010" + string + "\u3011\u3002");
                this.refresh();
            }
        }

        private JPanel purchaseFooter(int n, boolean bl, boolean bl2, String string, Runnable runnable) {
            JPanel jPanel = new JPanel(new BorderLayout(8, 0));
            jPanel.setOpaque(false);
            JLabel jLabel = new JLabel(n + " \u91d1\u5e01", 0);
            jLabel.setFont(Theme.bold(17));
            jLabel.setForeground(this.map.gold() < n ? Theme.TEXT_FAINT : Theme.GOLD);
            jPanel.add((Component)jLabel, "Center");
            String string2 = bl ? "\u5df2\u552e" : (bl2 ? "\u836f\u6c34\u5df2\u6ee1" : (this.map.gold() < n ? "\u91d1\u5e01\u4e0d\u8db3" : string));
            FancyButton fancyButton = new FancyButton(string2, FancyButton.Kind.GOLD);
            fancyButton.setPreferredSize(new Dimension(112, 38));
            fancyButton.setEnabled(!bl && !bl2 && this.map.gold() >= n);
            fancyButton.onClick(runnable);
            jPanel.add((Component)fancyButton, "East");
            return jPanel;
        }

        private static JPanel section(String string, String string2) {
            JPanel jPanel = new JPanel(new BorderLayout(10, 0));
            jPanel.setOpaque(false);
            jPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            jPanel.setPreferredSize(new Dimension(100, 42));
            JLabel jLabel = new JLabel(string);
            jLabel.setFont(Theme.bold(23));
            jLabel.setForeground(Theme.GOLD);
            jPanel.add((Component)jLabel, "West");
            JLabel jLabel2 = new JLabel(string2);
            jLabel2.setFont(Theme.plain(14));
            jLabel2.setForeground(Theme.TEXT_DIM);
            jPanel.add((Component)jLabel2, "East");
            return jPanel;
        }

        private static JPanel grid(int n, int n2) {
            JPanel jPanel = new JPanel(new GridLayout(1, n, 14, 0));
            jPanel.setOpaque(false);
            jPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, n2));
            jPanel.setPreferredSize(new Dimension(650, n2));
            return jPanel;
        }

        private static JPanel tile(LayoutManager layoutManager) {
            JPanel jPanel = new JPanel(layoutManager);
            jPanel.setBackground(new Color(25, 32, 39, 240));
            jPanel.setBorder(BorderFactory.createCompoundBorder(new PanelFrame(PanelFrame.Style.GOLD), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
            return jPanel;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D graphics2D = (Graphics2D)graphics.create();
            int n = this.getWidth();
            int n2 = this.getHeight();
            SceneArt.paint(graphics2D, "events/old_merchant", n, n2);
            graphics2D.setColor(new Color(5, 9, 14, 145));
            graphics2D.fillRect(0, 0, n, n2);
            graphics2D.dispose();
        }
    }
}

