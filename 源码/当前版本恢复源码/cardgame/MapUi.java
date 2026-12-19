/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardDialog;
import cardgame.CardLibrary;
import cardgame.CardPoolCatalog;
import cardgame.CardRarity;
import cardgame.Enemy;
import cardgame.EventChoiceDialog;
import cardgame.Hero;
import cardgame.Intent;
import cardgame.MapEventType;
import cardgame.Potion;
import cardgame.Relic;
import cardgame.RelicDialog;
import cardgame.RelicLibrary;
import cardgame.RunMap;
import cardgame.Shop;
import cardgame.ShopDialog;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

final class MapUi {
    private MapUi() {
    }

    static RunMap.Choice chooseNode(Component component, RunMap runMap, List<RunMap.Choice> list) {
        int n;
        String[] stringArray = new String[list.size()];
        for (n = 0; n < list.size(); ++n) {
            RunMap.Choice choice = list.get(n);
            stringArray[n] = choice.shortText() + (String)(choice.gold > 0 ? "\uff08+" + choice.gold + " \u91d1\u5e01\uff09" : "");
        }
        n = MapUi.option(component, "\u5730\u56fe \u00b7 \u4e8c\u9009\u4e00", "\u7b2c " + runMap.nodeNumber() + " / 12 \u8282\u70b9\n\u9009\u62e9\u4e0b\u4e00\u7ad9\uff1a", stringArray, 0);
        if (n < 0 || n >= list.size()) {
            return list.get(0);
        }
        return list.get(n);
    }

    static EventBattle resolveNode(Component component, Hero hero, RunMap runMap, RunMap.Choice choice) {
        if (choice == null || hero == null) {
            return null;
        }
        switch (choice.type) {
            case CAMPFIRE: {
                MapUi.campfire(component, hero);
                break;
            }
            case CHEST: {
                MapUi.chest(component, hero, runMap);
                break;
            }
            case SHOP: {
                MapUi.shop(component, hero, runMap);
                break;
            }
            case EVENT: {
                return MapUi.event(component, hero, runMap);
            }
            default: {
                return null;
            }
        }
        return null;
    }

    private static void campfire(Component component, Hero hero) {
        int n = Math.max(1, hero.maxHp * 30 / 100) + RelicLibrary.campfireHealing(hero);
        int n2 = MapUi.option(component, "\u706b\u5806", "\u8981\u4f11\u606f\u8fd8\u662f\u5347\u7ea7\u5361\u724c\uff1f\n\uff08\u56de\u590d " + n + " \u70b9\u751f\u547d\uff0c\u6216\u5347\u7ea7\u4e00\u5f20\u724c\uff09", new String[]{"\u56de\u590d\u751f\u547d", "\u5347\u7ea7\u5361\u724c"}, 0);
        if (n2 == 0) {
            hero.heal(n);
            MapUi.info(component, "\u706b\u5806", "\u56de\u590d\u4e86 " + n + " \u70b9\u751f\u547d\u3002\n\u5f53\u524d\u751f\u547d\uff1a" + hero.hp + "/" + hero.maxHp);
        } else if (n2 == 1) {
            List<Card> list = hero.masterDeckView();
            int n3 = CardDialog.chooseCard(component, "\u9009\u62e9\u8981\u5347\u7ea7\u7684\u5361\u724c", list);
            if (n3 >= 0 && hero.upgradeMasterDeckCard(n3)) {
                MapUi.info(component, "\u706b\u5806", "\u5347\u7ea7\u6210\u529f\uff1a" + hero.masterDeckView().get((int)n3).name);
            } else if (n3 >= 0) {
                MapUi.info(component, "\u706b\u5806", "\u8fd9\u5f20\u724c\u5df2\u7ecf\u5347\u7ea7\u8fc7\u4e86\u3002");
            }
        }
    }

    private static void chest(Component component, Hero hero, RunMap runMap) {
        List<Relic> list = RelicLibrary.choices(hero, false, hero.rnd, 3);
        if (list.isEmpty()) {
            MapUi.info(component, "\u5b9d\u7bb1", "\u5b9d\u7bb1\u91cc\u6ca1\u6709\u65b0\u7684\u9057\u7269\u4e86\u3002");
            return;
        }
        int n = RelicDialog.choose(component, "\u5b9d\u7bb1 \u00b7 \u9009\u62e9\u4e00\u4ef6\u9057\u7269", list);
        if (n < 0) {
            return;
        }
        Relic relic = list.get(n);
        hero.addRelic(relic);
        MapUi.info(component, "\u5b9d\u7bb1", "\u83b7\u5f97\u9057\u7269\u3010" + relic.name + "\u3011\n" + relic.description);
    }

    private static void shop(Component component, Hero hero, RunMap runMap) {
        ShopDialog.show(component, hero, runMap);
    }

    private static EventBattle event(Component component, Hero hero, RunMap runMap) {
        MapEventType mapEventType = MapEventType.draw(hero.rnd);
        switch (mapEventType) {
            case ALTAR: {
                MapUi.altar(component, hero, runMap);
                return null;
            }
            case OLD_MERCHANT: {
                MapUi.oldMerchant(component, hero, runMap);
                return null;
            }
            case GRINDSTONE: {
                MapUi.grindstone(component, hero);
                return null;
            }
            case TRAPPER: {
                return MapUi.trapper(component, hero);
            }
            case SPRING: {
                MapUi.spring(component, hero);
                return null;
            }
        }
        return null;
    }

    private static void altar(Component component, Hero hero, RunMap runMap) {
        int n = EventChoiceDialog.choose(component, MapEventType.ALTAR, MapEventType.ALTAR.displayName, "\u8def\u8fb9\u6709\u4e00\u5ea7\u7834\u65e7\u796d\u575b\u3002\n\u8981\u732e\u796d 5 \u70b9\u751f\u547d\u6362 25 \u91d1\u5e01\u5417\uff1f", new String[]{"\u732e\u796d\uff1a\u5931\u53bb 5 \u70b9\u751f\u547d\uff0c\u83b7\u5f97 25 \u91d1\u5e01", "\u79bb\u5f00"});
        if (n == 0) {
            if (hero.hp <= 5) {
                MapUi.info(component, MapEventType.ALTAR.displayName, "\u751f\u547d\u592a\u4f4e\uff0c\u796d\u575b\u6ca1\u6709\u56de\u5e94\u3002");
            } else {
                hero.hp -= 5;
                runMap.addGold(25);
                MapUi.info(component, MapEventType.ALTAR.displayName, "\u751f\u547d -5\uff0c\u91d1\u5e01 +25\u3002\n\u5f53\u524d\u91d1\u5e01\uff1a" + runMap.gold());
            }
        }
    }

    private static void oldMerchant(Component component, Hero hero, RunMap runMap) {
        Shop shop = new Shop(hero.rnd, CardPoolCatalog.forHero(hero));
        boolean bl = true;
        while (bl) {
            String string;
            Object object;
            int n;
            ArrayList<Object> arrayList = new ArrayList<Object>();
            ArrayList<Object> arrayList2 = new ArrayList<Object>();
            for (n = 0; n < shop.cards.size(); ++n) {
                object = shop.cards.get(n);
                if (((Shop.CardOffer)object).sold) continue;
                arrayList.add("\u5361\u724c\uff1a" + ((Shop.CardOffer)object).card.name + "\uff08" + ((Shop.CardOffer)object).price + " \u91d1\u5e01\uff09");
                arrayList2.add("card:" + n);
            }
            for (n = 0; n < shop.potions.size(); ++n) {
                object = shop.potions.get(n);
                if (((Shop.PotionOffer)object).sold || hero.potionSlotsFull()) continue;
                arrayList.add("\u836f\u6c34\uff1a" + ((Shop.PotionOffer)object).potion.name + "\uff08" + ((Shop.PotionOffer)object).price + " \u91d1\u5e01\uff09");
                arrayList2.add("potion:" + n);
            }
            arrayList.add("\u79bb\u5f00");
            arrayList2.add("leave");
            n = EventChoiceDialog.choose(component, MapEventType.OLD_MERCHANT, MapEventType.OLD_MERCHANT.displayName, "\u884c\u5546\u5728\u5e9f\u589f\u8fb9\u6446\u51fa\u51e0\u4ef6\u4e1c\u897f\u3002\n\u5f53\u524d\u91d1\u5e01\uff1a" + runMap.gold() + "\n\u4e70\u5b8c\u8fd8\u53ef\u4ee5\u7ee7\u7eed\u6311\u3002", arrayList.toArray(new String[0]));
            if (n < 0 || n >= arrayList2.size() - 1) {
                bl = false;
                continue;
            }
            object = (String)arrayList2.get(n);
            int n2 = Integer.parseInt(((String)object).substring(((String)object).indexOf(58) + 1));
            String string2 = string = ((String)object).startsWith("card:") ? shop.buyCard(n2, hero, runMap) : shop.buyPotion(n2, hero, runMap);
            if (string != null) {
                MapUi.info(component, MapEventType.OLD_MERCHANT.displayName, string);
                continue;
            }
            MapUi.info(component, MapEventType.OLD_MERCHANT.displayName, "\u4ea4\u6613\u6210\u529f\u3002\u5269\u4f59\u91d1\u5e01\uff1a" + runMap.gold());
        }
    }

    private static void grindstone(Component component, Hero hero) {
        int n = EventChoiceDialog.choose(component, MapEventType.GRINDSTONE, MapEventType.GRINDSTONE.displayName, "\u65e0\u4e3b\u7684\u78e8\u5200\u77f3\u65c1\u7559\u7740\u4e00\u628a\u5c0f\u5200\u3002\n\u53ef\u4ee5\u79fb\u9664\u4e00\u5f20\u724c\uff0c\u6216\u652f\u4ed8 8 \u70b9\u751f\u547d\u5f3a\u5316\u4e00\u5f20\u724c\u3002", new String[]{"\u79fb\u9664\u4e00\u5f20\u724c", "\u652f\u4ed8 8 \u70b9\u751f\u547d\u5f3a\u5316\u4e00\u5f20\u724c", "\u79bb\u5f00"});
        if (n == 0) {
            List<Card> list = hero.masterDeckView();
            if (list.isEmpty()) {
                MapUi.info(component, MapEventType.GRINDSTONE.displayName, "\u724c\u5e93\u91cc\u6ca1\u6709\u53ef\u4ee5\u79fb\u9664\u7684\u724c\u3002");
                return;
            }
            int n2 = CardDialog.chooseCard(component, "\u9009\u62e9\u8981\u79fb\u9664\u7684\u5361\u724c", list);
            if (n2 >= 0 && hero.removeMasterDeckCard(n2)) {
                MapUi.info(component, MapEventType.GRINDSTONE.displayName, "\u5df2\u79fb\u9664\u3010" + list.get((int)n2).name + "\u3011\u3002");
            }
        } else if (n == 1) {
            int n3;
            if (hero.hp <= 8) {
                MapUi.info(component, MapEventType.GRINDSTONE.displayName, "\u751f\u547d\u4e0d\u8db3\uff0c\u65e0\u6cd5\u652f\u4ed8 8 \u70b9\u751f\u547d\u3002");
                return;
            }
            ArrayList<Card> arrayList = new ArrayList<Card>();
            ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
            List<Card> list = hero.masterDeckView();
            for (n3 = 0; n3 < list.size(); ++n3) {
                if (CardLibrary.upgraded(list.get(n3)) == list.get(n3)) continue;
                arrayList.add(list.get(n3));
                arrayList2.add(n3);
            }
            if (arrayList.isEmpty()) {
                MapUi.info(component, MapEventType.GRINDSTONE.displayName, "\u724c\u5e93\u91cc\u6ca1\u6709\u53ef\u4ee5\u5f3a\u5316\u7684\u724c\u3002");
                return;
            }
            n3 = CardDialog.chooseCard(component, "\u9009\u62e9\u8981\u5f3a\u5316\u7684\u5361\u724c\uff08\u751f\u547d -8\uff09", arrayList);
            if (n3 >= 0 && hero.upgradeMasterDeckCard((Integer)arrayList2.get(n3))) {
                hero.hp -= 8;
                MapUi.info(component, MapEventType.GRINDSTONE.displayName, "\u5f3a\u5316\u6210\u529f\uff0c\u751f\u547d -8\u3002");
            }
        }
    }

    private static EventBattle trapper(Component component, Hero hero) {
        String[] stringArray;
        if (hero.hp > 6) {
            String[] stringArray2 = new String[2];
            stringArray2[0] = "\u652f\u4ed8 6 \u70b9\u751f\u547d\u79bb\u5f00";
            stringArray = stringArray2;
            stringArray2[1] = "\u63a5\u53d7\u7279\u6b8a\u6218\u6597";
        } else {
            String[] stringArray3 = new String[1];
            stringArray = stringArray3;
            stringArray3[0] = "\u63a5\u53d7\u7279\u6b8a\u6218\u6597";
        }
        String[] stringArray4 = stringArray;
        int n = EventChoiceDialog.choose(component, MapEventType.TRAPPER, MapEventType.TRAPPER.displayName, "\u6355\u517d\u5939\u540e\u4f20\u6765\u6c89\u91cd\u7684\u811a\u6b65\u58f0\u3002\n\u53ef\u4ee5\u4ed8\u51fa\u751f\u547d\u8131\u8eab\uff0c\u6216\u8fce\u6218\u9677\u9631\u5b88\u536b\u5e76\u9886\u53d6\u989d\u5916\u91d1\u5e01\u3002", stringArray4);
        if (n < 0) {
            return null;
        }
        if (hero.hp > 6 && n == 0) {
            hero.hp -= 6;
            MapUi.info(component, MapEventType.TRAPPER.displayName, "\u751f\u547d -6\uff0c\u6210\u529f\u8131\u8eab\u3002");
            return null;
        }
        Enemy enemy = new Enemy("\u9677\u9631\u5b88\u536b", 58, 0.0, CardLibrary.playerDeck(), null, Arrays.asList(Intent.attack(8), Intent.block(8), Intent.attack(12)), hero.rnd);
        enemy.catalogId = "event_trap_guard";
        enemy.description = "\u5288\u780d8 \u2192 \u67b6\u76fe8\u70b9 \u2192 \u91cd\u51fb12\uff0c\u5faa\u73af\u3002";
        return new EventBattle(enemy, 35);
    }

    private static void spring(Component component, Hero hero) {
        Object object;
        int n;
        if (hero.hp >= hero.maxHp) {
            EventChoiceDialog.choose(component, MapEventType.SPRING, MapEventType.SPRING.displayName, "\u6cc9\u6c34\u6cdb\u7740\u5fae\u5149\uff0c\u4f46\u4f60\u7684\u751f\u547d\u5df2\u7ecf\u56de\u6ee1\u4e86\u3002", new String[]{"\u79bb\u5f00"});
            return;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Object> arrayList2 = new ArrayList<Object>();
        for (n = 0; n < hero.potionSlotCount(); ++n) {
            object = hero.potionAt(n);
            if (object == null) continue;
            arrayList.add(n);
            arrayList2.add("\u4ea4\u51fa\u300c" + ((Potion)object).name + "\u300d\u56de\u590d 20 \u70b9\u751f\u547d");
        }
        if (arrayList.isEmpty()) {
            EventChoiceDialog.choose(component, MapEventType.SPRING, MapEventType.SPRING.displayName, "\u6cc9\u6c34\u53ef\u4ee5\u7528\u836f\u6c34\u4ea4\u6362\u56de\u590d\uff0c\u53ef\u4f60\u8eab\u4e0a\u6ca1\u6709\u836f\u6c34\uff0c\u53ea\u597d\u7ee7\u7eed\u8d76\u8def\u3002", new String[]{"\u79bb\u5f00"});
            return;
        }
        arrayList2.add("\u4fdd\u7559\u836f\u6c34\u5e76\u79bb\u5f00");
        n = EventChoiceDialog.choose(component, MapEventType.SPRING, MapEventType.SPRING.displayName, "\u6e05\u6f88\u7684\u6cc9\u6c34\u6563\u53d1\u7740\u6de1\u6de1\u836f\u9999\u3002\n\u53ef\u4ee5\u7528\u4e00\u74f6\u836f\u6c34\u6362\u53d6\u56de\u590d\u3002", arrayList2.toArray(new String[0]));
        if (n >= 0 && n < arrayList.size()) {
            object = hero.potionAt((int)((Integer)arrayList.get((int)n)).intValue()).name;
            if (!hero.removePotion((Integer)arrayList.get(n))) {
                return;
            }
            int n2 = hero.hp;
            hero.heal(20);
            MapUi.info(component, MapEventType.SPRING.displayName, "\u6d88\u8017\u836f\u6c34\u300c" + (String)object + "\u300d\uff0c\u56de\u590d\u4e86 " + (hero.hp - n2) + " \u70b9\u751f\u547d\u3002");
        }
    }

    static Card chestCard(Hero hero, int n) {
        if (n == 11) {
            ArrayList<Card> arrayList = new ArrayList<Card>();
            for (Card card : CardBook.shopable(CardPoolCatalog.forHero(hero))) {
                if (card.rarity != CardRarity.MYTH) continue;
                arrayList.add(card);
            }
            return (Card)arrayList.get(hero.rnd.nextInt(arrayList.size()));
        }
        return MapUi.randomCard(hero);
    }

    private static Card randomCard(Hero hero) {
        return CardBook.rewardChoices(hero.rnd, 1, CardPoolCatalog.forHero(hero)).get(0);
    }

    private static int option(Component component, final String string, final String string2, final String[] stringArray, final int n) {
        final int[] nArray = new int[]{-1};
        final Component component2 = component;
        Runnable runnable = new Runnable(){

            @Override
            public void run() {
                nArray[0] = JOptionPane.showOptionDialog(component2, string2, string, -1, -1, null, stringArray, stringArray[n]);
            }
        };
        MapUi.runOnEdt(runnable);
        return nArray[0];
    }

    private static void info(Component component, final String string, final String string2) {
        final Component component2 = component;
        MapUi.runOnEdt(new Runnable(){

            @Override
            public void run() {
                JOptionPane.showMessageDialog(component2, string2, string, 1);
            }
        });
    }

    private static void runOnEdt(Runnable runnable) {
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(runnable);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    static final class EventBattle {
        final Enemy enemy;
        final int bonusGold;

        EventBattle(Enemy enemy, int n) {
            this.enemy = enemy;
            this.bonusGold = n;
        }
    }
}

