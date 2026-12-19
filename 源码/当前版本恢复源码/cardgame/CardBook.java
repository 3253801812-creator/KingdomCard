/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardLibrary;
import cardgame.CardPoolCatalog;
import cardgame.CardRarity;
import cardgame.CardType;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.HeroKind;
import cardgame.MythicRules;
import cardgame.PublicExpansion;
import cardgame.Special;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

final class CardBook {
    private static final List<Card> ALL = new ArrayList<Card>();
    private static final Map<String, Card> BY_ID = new LinkedHashMap<String, Card>();
    private static final Map<String, Card> BY_NAME = new LinkedHashMap<String, Card>();

    private CardBook() {
    }

    private static void define() {
        CardBook.add(Card.build("\u65a9", CardType.ATTACK).id("001").rarity(CardRarity.COMMON).dmg(3));
        CardBook.add(Card.build("\u95ea\u51fb", CardType.ATTACK).id("002").rarity(CardRarity.COMMON).dmg(2).slotFree());
        CardBook.add(Card.build("\u5168\u529b\u4e00\u51fb", CardType.ATTACK).id("003").rarity(CardRarity.COMMON).special(Special.SLOT_STRIKE));
        CardBook.add(Card.build("\u653b\u5b88\u517c\u5907", CardType.ATTACK).id("004").rarity(CardRarity.COMMON).dmg(2).block(10));
        CardBook.add(Card.build("\u5170\u82b1\u8349", CardType.FUNCTION).id("005").rarity(CardRarity.COMMON).heal(2));
        CardBook.add(Card.build("\u7834\u635f\u76d4\u7532", CardType.FUNCTION).id("006").rarity(CardRarity.COMMON).block(10));
        CardBook.add(Card.build("\u706b\u67f4", CardType.FUNCTION).id("007").rarity(CardRarity.COMMON).regen(2, 3));
        CardBook.add(Card.build("\u7269\u8d44", CardType.FUNCTION).id("008").rarity(CardRarity.COMMON).draw(2));
        CardBook.add(Card.equipment("009", CardRarity.COMMON, "\u5e03\u8863", EquipKind.ARMOR, EquipEffect.BODY_ARMOR, 2));
        CardBook.add(Card.equipment("010", CardRarity.COMMON, "\u8349\u978b", EquipKind.ARMOR, EquipEffect.STRAW_SHOES, 10));
        CardBook.add(Card.equipment("011", CardRarity.COMMON, "\u6728\u5251", EquipKind.WEAPON, EquipEffect.WOOD_SWORD, 5));
        CardBook.add(Card.build("\u82b1\u8611\u83c7", CardType.FUNCTION).id("012").rarity(CardRarity.COMMON).poison(1));
        CardBook.add(Card.build("\u8ff7\u836f", CardType.FUNCTION).id("013").rarity(CardRarity.COMMON).weaken(1));
        CardBook.add(Card.build("\u80cc\u6c34", CardType.ATTACK).id("014").rarity(CardRarity.COMMON).dmg(8).selfDamage(2));
        CardBook.add(Card.equipment("015", CardRarity.COMMON, "\u5f39\u5f13", EquipKind.WEAPON, EquipEffect.SLINGSHOT, 50));
        CardBook.add(Card.build("\u65a9\uff01", CardType.ATTACK).id("016").rarity(CardRarity.RARE).dmg(5));
        CardBook.add(Card.build("\u95ea\u51fb\uff01", CardType.ATTACK).id("017").rarity(CardRarity.RARE).dmg(3).slotFree());
        CardBook.add(Card.build("\u4f6f\u653b", CardType.ATTACK).id("018").rarity(CardRarity.RARE).special(Special.FEINT));
        CardBook.add(Card.build("\u80cc\u88ad", CardType.ATTACK).id("019").rarity(CardRarity.RARE).dmg(3).special(Special.PIERCE));
        CardBook.add(Card.build("\u5de8\u77f3", CardType.ATTACK).id("020").rarity(CardRarity.RARE).dmg(10).skipDraw());
        CardBook.add(Card.build("\u786b\u9178", CardType.FUNCTION).id("021").rarity(CardRarity.RARE).stripBlock(30));
        CardBook.add(Card.build("\u836f\u8349", CardType.FUNCTION).id("022").rarity(CardRarity.RARE).heal(4));
        CardBook.add(Card.build("\u7b80\u6613\u76d4\u7532", CardType.FUNCTION).id("023").rarity(CardRarity.RARE).block(20));
        CardBook.add(Card.build("\u5fe7\u90c1\u83c7", CardType.FUNCTION).id("024").rarity(CardRarity.RARE).weaken(2));
        CardBook.add(Card.build("\u78c1\u94c1", CardType.FUNCTION).id("025").rarity(CardRarity.RARE).special(Special.MAGNET));
        CardBook.add(Card.build("\u6709\u501f\u6709\u8fd8", CardType.FUNCTION).id("026").rarity(CardRarity.RARE).draw(3).endDiscard(3));
        CardBook.add(Card.equipment("027", CardRarity.RARE, "\u9e1f\u7a9d", EquipKind.ARMOR, EquipEffect.BIRD_NEST, 20));
        CardBook.add(Card.equipment("028", CardRarity.RARE, "\u9501\u5b50\u7532", EquipKind.ARMOR, EquipEffect.CHAIN_MAIL, 5));
        CardBook.add(Card.equipment("029", CardRarity.RARE, "\u9690\u8005\u9762\u7f69", EquipKind.ARMOR, EquipEffect.HERMIT_MASK, 2));
        CardBook.add(Card.equipment("030", CardRarity.RARE, "\u6728\u8d28\u5f13", EquipKind.WEAPON, EquipEffect.WOODEN_BOW, 2));
        CardBook.add(Card.equipment("031", CardRarity.RARE, "\u8fde\u5f29", EquipKind.WEAPON, EquipEffect.REPEATER, 1));
        CardBook.add(Card.build("\u5f71\u88ad", CardType.ATTACK).id("032").rarity(CardRarity.EPIC).spawn("082", 2, 0));
        CardBook.add(Card.build("\u7cbe\u51c6\u6253\u51fb", CardType.ATTACK).id("033").rarity(CardRarity.EPIC).dmg(8).dmgIfFoeUnblocked(12));
        CardBook.add(Card.build("\u5251\u8d70\u504f\u950b", CardType.ATTACK).id("034").rarity(CardRarity.EPIC).dmg(10).dmgIfNoAttackInHand(10));
        CardBook.add(Card.build("\u786b\u78fa\u706b", CardType.ATTACK).id("035").rarity(CardRarity.EPIC).dmg(7).ramp(3, 21));
        CardBook.add(Card.build("\u98d3\u98ce", CardType.ATTACK).id("036").rarity(CardRarity.EPIC).dmg(2).hits(6).slotFree());
        CardBook.add(Card.build("\u4e71\u6b66", CardType.FUNCTION).id("037").rarity(CardRarity.EPIC).nextHitBecomesHeal());
        CardBook.add(Card.build("Duo", CardType.FUNCTION).id("038").rarity(CardRarity.EPIC).tripleFoeDebuffs());
        CardBook.add(Card.build("\u5b88\u62a4\u4e4b\u7075", CardType.FUNCTION).id("039").rarity(CardRarity.EPIC).spawn("022", 0, 4).destroyAfterUse());
        CardBook.add(Card.build("\u52ab\u63a0", CardType.FUNCTION).id("040").rarity(CardRarity.EPIC).draw(3).slotBoostThisTurn());
        CardBook.add(Card.build("\u5361\u724c\u9b54\u672f", CardType.FUNCTION).id("041").rarity(CardRarity.EPIC).swapPiles().draw(2));
        CardBook.add(Card.build("\u9884\u77e5", CardType.FUNCTION).id("042").rarity(CardRarity.EPIC).draw(6).lockPlayThisTurn().skipDiscardThisTurn());
        CardBook.add(Card.equipment("043", CardRarity.EPIC, "\u4ec1\u738b\u76fe", EquipKind.ARMOR, EquipEffect.VERDICT_SHIELD, 5));
        CardBook.add(Card.equipment("044", CardRarity.EPIC, "\u7a7f\u523a\u8005\u4e4b\u77db", EquipKind.WEAPON, EquipEffect.PIERCING_LANCE, 0));
        CardBook.add(Card.equipment("045", CardRarity.EPIC, "\u5168\u8eab\u94e0\u7532", EquipKind.ARMOR, EquipEffect.FULL_PLATE, 2));
        CardBook.add(Card.equipment("046", CardRarity.EPIC, "\u8d6b\u8033\u58a8\u65af\u4e4b\u7fbd", EquipKind.WEAPON, EquipEffect.HERMES_FEATHER, 0));
        CardBook.add(Card.equipment("047", CardRarity.EPIC, "\u738b\u56fd\u81c2\u7ae0", EquipKind.ARMOR, EquipEffect.KINGDOM_CREST, 5));
        CardBook.add(Card.equipment("048", CardRarity.EPIC, "\u77f3\u4e2d\u5251", EquipKind.WEAPON, EquipEffect.SWORD_IN_STONE, 6));
        CardBook.add(Card.equipment("049", CardRarity.EPIC, "\u963f\u52aa\u6bd4\u65af\u5929\u5e73", EquipKind.WEAPON, EquipEffect.ANUBIS_SCALE, 0));
        MythicRules.define();
        PublicExpansion.define();
        CardBook.add(Card.build("\u5f71", CardType.ATTACK).id("082").rarity(CardRarity.RARE).token());
    }

    private static void add(Card card) {
        if (BY_ID.containsKey(card.id)) {
            throw new IllegalStateException("\u5361\u724c id \u91cd\u590d\uff1a" + card.id);
        }
        if (BY_NAME.containsKey(card.name)) {
            throw new IllegalStateException("\u5361\u724c\u540d\u5b57\u91cd\u590d\uff1a" + card.name);
        }
        ALL.add(card);
        BY_ID.put(card.id, card);
        BY_NAME.put(card.name, card);
    }

    static void add(Card.Builder builder) {
        CardBook.add(builder.build());
    }

    static List<Card> all() {
        return new ArrayList<Card>(ALL);
    }

    static Card byId(String string) {
        return BY_ID.get(string);
    }

    static Card byName(String string) {
        return string == null ? null : BY_NAME.get(string);
    }

    static List<Card> byRarity(CardRarity cardRarity) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        for (int i = 0; i < ALL.size(); ++i) {
            Card card = ALL.get(i);
            if (card.rarity != cardRarity || card.token) continue;
            arrayList.add(card);
        }
        return arrayList;
    }

    static List<Card> shopable() {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        for (int i = 0; i < ALL.size(); ++i) {
            if (CardBook.ALL.get((int)i).token) continue;
            arrayList.add(ALL.get(i));
        }
        return arrayList;
    }

    static List<Card> shopable(HeroKind heroKind) {
        return CardPoolCatalog.availableCards(heroKind);
    }

    static Card rehydrate(Card card) {
        if (card == null) {
            return null;
        }
        String string = card.name;
        boolean bl = string.endsWith("+");
        Card card2 = CardBook.byName(bl ? string.substring(0, string.length() - 1) : string);
        if (card2 == null) {
            return null;
        }
        return bl ? CardLibrary.upgraded(card2) : card2;
    }

    static List<Card> deck(String string) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        if ("\u9a91\u58eb".equals(string)) {
            CardBook.attack(arrayList, "001", 3, "003", 4, "014", 2, "004", 2, "002", 1);
            CardBook.function(arrayList, "005", 1, "006", 3, "008", 2, "007", 1, "013", 1, "012", 1);
            CardBook.put(arrayList, "011", 1);
            CardBook.put(arrayList, "009", 1);
            CardBook.put(arrayList, "015", 1);
        } else if ("\u4e5e\u4e10".equals(string)) {
            CardBook.attack(arrayList, "001", 1, "004", 3, "002", 3, "003", 1, "014", 1, "019", 2, "016", 1);
            CardBook.function(arrayList, "005", 1, "006", 1, "008", 2, "013", 1, "022", 2, "023", 2);
            CardBook.put(arrayList, "009", 1);
            CardBook.put(arrayList, "011", 1);
            CardBook.put(arrayList, "027", 1);
        } else if ("\u9886\u5934\u7f8a".equals(string)) {
            CardBook.attack(arrayList, "002", 5, "001", 2, "003", 1, "004", 3, "014", 1);
            CardBook.function(arrayList, "008", 3, "006", 2, "005", 1, "007", 1, "012", 1, "013", 1);
            CardBook.put(arrayList, "010", 1);
            CardBook.put(arrayList, "009", 1);
            CardBook.put(arrayList, "015", 1);
        } else if ("\u5927\u796d\u53f8".equals(string)) {
            CardBook.attack(arrayList, "014", 4, "001", 2, "003", 2, "004", 2, "002", 2);
            CardBook.function(arrayList, "012", 3, "013", 3, "005", 1, "006", 1, "008", 1);
            CardBook.put(arrayList, "009", 1);
            CardBook.put(arrayList, "011", 1);
            CardBook.put(arrayList, "010", 1);
        } else {
            CardBook.attack(arrayList, "001", 3, "002", 3, "003", 2, "004", 3, "014", 1);
            CardBook.function(arrayList, "008", 4, "005", 1, "006", 1, "007", 1, "012", 1, "013", 1);
            CardBook.put(arrayList, "009", 1);
            CardBook.put(arrayList, "011", 1);
            CardBook.put(arrayList, "010", 1);
        }
        return arrayList;
    }

    static String[] heroNames() {
        return new String[]{"\u5bcc\u5546", "\u9a91\u58eb", "\u4e5e\u4e10", "\u9886\u5934\u7f8a", "\u5927\u796d\u53f8"};
    }

    private static void attack(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4) {
        CardBook.put(list, string, n);
        CardBook.put(list, string2, n2);
        CardBook.put(list, string3, n3);
        CardBook.put(list, string4, n4);
    }

    private static void attack(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4, String string5, int n5) {
        CardBook.attack(list, string, n, string2, n2, string3, n3, string4, n4);
        CardBook.put(list, string5, n5);
    }

    private static void attack(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4, String string5, int n5, String string6, int n6, String string7, int n7) {
        CardBook.attack(list, string, n, string2, n2, string3, n3, string4, n4, string5, n5);
        CardBook.put(list, string6, n6);
        CardBook.put(list, string7, n7);
    }

    private static void function(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4) {
        CardBook.put(list, string, n);
        CardBook.put(list, string2, n2);
        CardBook.put(list, string3, n3);
        CardBook.put(list, string4, n4);
    }

    private static void function(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4, String string5, int n5) {
        CardBook.function(list, string, n, string2, n2, string3, n3, string4, n4);
        CardBook.put(list, string5, n5);
    }

    private static void function(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4, String string5, int n5, String string6, int n6) {
        CardBook.function(list, string, n, string2, n2, string3, n3, string4, n4, string5, n5);
        CardBook.put(list, string6, n6);
    }

    private static void equip(List<Card> list, String string, int n, String string2, int n2, String string3, int n3, String string4, int n4) {
        CardBook.put(list, string, n);
        CardBook.put(list, string2, n2);
        CardBook.put(list, string3, n3);
        CardBook.put(list, string4, n4);
    }

    private static void put(List<Card> list, String string, int n) {
        Card card = CardBook.byId(string);
        if (card == null) {
            throw new IllegalArgumentException("\u724c\u518c\u91cc\u6ca1\u6709 id=" + string);
        }
        for (int i = 0; i < n; ++i) {
            list.add(card);
        }
    }

    static List<Card> rewardChoices(Random random, int n, boolean bl) {
        return CardBook.rewardChoices(random, n, bl, null);
    }

    static List<Card> rewardChoices(Random random, int n, boolean bl, HeroKind heroKind) {
        List<Card> list;
        List<Card> list2 = CardBook.rewardChoices(random, n, heroKind);
        if ((n == 11 || bl && random.nextInt(100) < 25) && !(list = CardBook.cardsByRarity(heroKind, CardRarity.MYTH)).isEmpty() && !list2.isEmpty()) {
            list2.set(random.nextInt(list2.size()), list.get(random.nextInt(list.size())));
        }
        return list2;
    }

    static List<Card> rewardChoices(Random random, int n) {
        return CardBook.rewardChoices(random, n, null);
    }

    static List<Card> rewardChoices(Random random, int n, HeroKind heroKind) {
        CardRarity cardRarity = CardRarity.RARE;
        List<Card> list = CardBook.cardsByRarity(heroKind, cardRarity);
        List<Card> list2 = CardBook.cardsByRarity(heroKind, CardRarity.EPIC);
        if (random.nextInt(10) == 0 && list2.size() >= 3) {
            list = list2;
        }
        if (list.size() < 3) {
            list = heroKind == null ? CardBook.shopable() : CardBook.shopable(heroKind);
        }
        return CardBook.pick(random, list, 3);
    }

    static List<Card> starterBlessingChoices(Random random) {
        return CardBook.starterBlessingChoices(random, null);
    }

    static List<Card> starterBlessingChoices(Random random, HeroKind heroKind) {
        List<Card> list;
        List<Card> list2 = CardBook.byRarity(CardRarity.RARE);
        List<Card> list3 = CardBook.byRarity(CardRarity.EPIC);
        List<Card> list4 = list = heroKind == null ? CardBook.shopable() : CardBook.shopable(heroKind);
        if (heroKind != null) {
            list2 = CardBook.cardsByRarity(heroKind, CardRarity.RARE);
            list3 = CardBook.cardsByRarity(heroKind, CardRarity.EPIC);
        }
        ArrayList<Card> arrayList = new ArrayList<Card>();
        while (arrayList.size() < 6 && arrayList.size() < list.size()) {
            List<Card> list5;
            List<Card> list6 = list5 = random.nextInt(100) < 70 ? list2 : list3;
            if (list5.isEmpty()) {
                list5 = list;
            }
            ArrayList<Card> arrayList2 = new ArrayList<Card>();
            for (Card card : list5) {
                if (arrayList.contains(card)) continue;
                arrayList2.add(card);
            }
            if (arrayList2.isEmpty()) {
                arrayList2 = new ArrayList();
                for (Card card : list) {
                    if (arrayList.contains(card)) continue;
                    arrayList2.add(card);
                }
            }
            if (arrayList2.isEmpty()) break;
            arrayList.add((Card)arrayList2.get(random.nextInt(arrayList2.size())));
        }
        return arrayList;
    }

    private static List<Card> cardsByRarity(HeroKind heroKind, CardRarity cardRarity) {
        List<Card> list = heroKind == null ? CardBook.byRarity(cardRarity) : CardBook.shopable(heroKind);
        ArrayList<Card> arrayList = new ArrayList<Card>();
        for (Card card : list) {
            if (card.rarity != cardRarity) continue;
            arrayList.add(card);
        }
        return arrayList;
    }

    private static List<Card> pick(Random random, List<Card> list, int n) {
        ArrayList<Card> arrayList = new ArrayList<Card>(list);
        ArrayList<Card> arrayList2 = new ArrayList<Card>();
        while (arrayList2.size() < n && !arrayList.isEmpty()) {
            arrayList2.add((Card)arrayList.remove(random.nextInt(arrayList.size())));
        }
        return arrayList2;
    }

    static {
        CardBook.define();
    }
}

