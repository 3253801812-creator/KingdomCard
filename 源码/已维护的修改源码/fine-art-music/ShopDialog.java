/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cardgame.CardPoolCatalog
 *  cardgame.Hero
 *  cardgame.RunMap
 *  cardgame.Shop
 *  cardgame.ShopDialog$ShopScreen
 */
package cardgame;

import cardgame.CardPoolCatalog;
import cardgame.Hero;
import cardgame.RunMap;
import cardgame.Shop;
import cardgame.ShopDialog;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Window;
import java.lang.reflect.InvocationTargetException;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

final class ShopDialog {
    private ShopDialog() {
    }

    static void show(Component component, Hero hero, RunMap runMap) {
        ShopDialog.show(component, hero, runMap, new Shop(hero.rnd, CardPoolCatalog.forHero((Hero)hero)));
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

    private static void openNow(Component component, Hero hero, RunMap runMap, Shop shop) {
        Window window = component == null ? null : SwingUtilities.getWindowAncestor(component);
        JDialog jDialog = new JDialog(window, "\u5e9f\u589f\u5546\u5e97", Dialog.ModalityType.APPLICATION_MODAL);
        jDialog.setDefaultCloseOperation(2);
        jDialog.setContentPane((Container)new ShopDialog$ShopScreen(jDialog, hero, runMap, shop));
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        jDialog.setSize(Math.min(1080, dimension.width - 60), Math.min(760, dimension.height - 60));
        jDialog.setMinimumSize(new Dimension(760, 540));
        jDialog.setLocationRelativeTo(component);
        ScenePlaylist.ShopVisit visit=ScenePlaylist.shop(component);
        try { jDialog.setVisible(true); } finally { visit.close(); }
    }
}
