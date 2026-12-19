/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardType;
import cardgame.Hero;
import cardgame.HeroKind;
import java.util.ArrayList;
import java.util.List;

final class CardPoolCatalog {
    private CardPoolCatalog() {
    }

    static List<Card> heroCards(HeroKind heroKind) {
        return new ArrayList<Card>();
    }

    static List<Card> colorlessCards() {
        return CardBook.shopable();
    }

    static List<Card> availableCards(HeroKind heroKind) {
        return CardPoolCatalog.colorlessCards();
    }

    static HeroKind forHero(Hero hero) {
        for (HeroKind heroKind : HeroKind.values()) {
            if (!heroKind.cn.equals(hero.name)) continue;
            return heroKind;
        }
        return null;
    }

    static List<Card> colorlessByType(CardType cardType) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        for (Card card : CardPoolCatalog.colorlessCards()) {
            if (card.type != cardType) continue;
            arrayList.add(card);
        }
        return arrayList;
    }

    static String categoryOf(String string) {
        Card card = CardBook.byId(string);
        return card == null || card.token ? null : "\u65e0\u8272";
    }

    static List<String> uncategorizedIds() {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Card card : CardBook.shopable()) {
            if (CardPoolCatalog.categoryOf(card.id) != null) continue;
            arrayList.add(card.id);
        }
        return arrayList;
    }
}

