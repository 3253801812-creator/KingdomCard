/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardLibrary;
import cardgame.CardRarity;
import cardgame.Hero;
import cardgame.HeroKind;
import cardgame.Potion;
import cardgame.PotionLibrary;
import cardgame.RunMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

final class Shop {
    static final int REMOVE_BASE = 75;
    static final int REMOVE_STEP = 25;
    final List<CardOffer> cards = new ArrayList<CardOffer>();
    final List<PotionOffer> potions = new ArrayList<PotionOffer>();
    int removePrice = 75;
    private static final int EPIC_WEIGHT = 2;

    Shop(Random random) {
        this(random, null);
    }

    Shop(Random random, HeroKind heroKind) {
        Object object;
        ArrayList<Card> arrayList = new ArrayList<Card>(heroKind == null ? CardBook.shopable() : CardBook.shopable(heroKind));
        while (this.cards.size() < 3 && !arrayList.isEmpty()) {
            int n = Shop.weightedIndex(arrayList, random);
            object = (Card)arrayList.remove(n);
            this.cards.add(new CardOffer((Card)object, Shop.cardPrice((Card)object, random)));
        }
        HashSet<String> hashSet = new HashSet<String>();
        while (this.potions.size() < 2) {
            object = PotionLibrary.random(random);
            if (!hashSet.add(((Potion)object).id)) continue;
            this.potions.add(new PotionOffer((Potion)object, ((Potion)object).priceMin + random.nextInt(((Potion)object).priceMax - ((Potion)object).priceMin + 1)));
        }
    }

    String buyCard(int n, Hero hero, RunMap runMap) {
        if (n < 0 || n >= this.cards.size()) {
            return "\u6ca1\u6709\u8fd9\u5f20\u5361";
        }
        CardOffer cardOffer = this.cards.get(n);
        if (cardOffer.sold) {
            return "\u5df2\u7ecf\u552e\u51fa";
        }
        if (runMap.gold() < cardOffer.price) {
            return "\u91d1\u5e01\u4e0d\u8db3";
        }
        runMap.spendGold(cardOffer.price);
        hero.addCardToMasterDeck(cardOffer.card);
        cardOffer.sold = true;
        return null;
    }

    String buyPotion(int n, Hero hero, RunMap runMap) {
        if (n < 0 || n >= this.potions.size()) {
            return "\u6ca1\u6709\u8fd9\u74f6\u836f\u6c34";
        }
        PotionOffer potionOffer = this.potions.get(n);
        if (potionOffer.sold) {
            return "\u5df2\u7ecf\u552e\u51fa";
        }
        if (hero.potionSlotsFull()) {
            return "\u836f\u6c34\u69fd\u5df2\u6ee1\uff08" + hero.potionCount() + "/" + hero.potionSlotCount() + "\uff09";
        }
        if (runMap.gold() < potionOffer.price) {
            return "\u91d1\u5e01\u4e0d\u8db3";
        }
        runMap.spendGold(potionOffer.price);
        hero.addPotion(potionOffer.potion);
        potionOffer.sold = true;
        return null;
    }

    void afterRemove() {
        this.removePrice += 25;
    }

    private static int weightedIndex(List<Card> list, Random random) {
        int n;
        int n2 = 0;
        for (n = 0; n < list.size(); ++n) {
            n2 += Shop.cardWeight(list.get(n));
        }
        n = random.nextInt(n2);
        for (int i = 0; i < list.size(); ++i) {
            if ((n -= Shop.cardWeight(list.get(i))) >= 0) continue;
            return i;
        }
        return list.size() - 1;
    }

    private static int cardWeight(Card card) {
        return CardLibrary.rarity(card) == CardRarity.EPIC ? 2 : 1;
    }

    private static int cardPrice(Card card, Random random) {
        CardRarity cardRarity = CardLibrary.rarity(card);
        if (cardRarity == CardRarity.LEGEND || cardRarity == CardRarity.MYTH) {
            return 135 + random.nextInt(31);
        }
        if (cardRarity == CardRarity.EPIC) {
            return 68 + random.nextInt(15);
        }
        return 45 + random.nextInt(11);
    }

    static final class CardOffer {
        final Card card;
        final int price;
        boolean sold;

        CardOffer(Card card, int n) {
            this.card = card;
            this.price = n;
        }
    }

    static final class PotionOffer {
        final Potion potion;
        final int price;
        boolean sold;

        PotionOffer(Potion potion, int n) {
            this.potion = potion;
            this.price = n;
        }
    }
}

