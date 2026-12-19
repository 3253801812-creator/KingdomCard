/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardPool;
import cardgame.CardType;
import cardgame.WeightedCard;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class DeckSpec {
    final List<WeightedCard> entries = new ArrayList<WeightedCard>();

    DeckSpec() {
    }

    void add(Card card, int n) {
        this.entries.add(new WeightedCard(card, n));
    }

    WeightedCard find(String string) {
        for (int i = 0; i < this.entries.size(); ++i) {
            if (!this.entries.get((int)i).card.name.equals(string)) continue;
            return this.entries.get(i);
        }
        return null;
    }

    int size() {
        return this.entries.size();
    }

    int totalWeight() {
        int n = 0;
        for (int i = 0; i < this.entries.size(); ++i) {
            n += this.entries.get((int)i).weight;
        }
        return n;
    }

    int typeWeight(CardType cardType) {
        int n = 0;
        for (int i = 0; i < this.entries.size(); ++i) {
            if (this.entries.get((int)i).card.type != cardType) continue;
            n += this.entries.get((int)i).weight;
        }
        return n;
    }

    boolean replace(String string, Card card) {
        for (int i = 0; i < this.entries.size(); ++i) {
            if (!this.entries.get((int)i).card.name.equals(string)) continue;
            this.entries.set(i, new WeightedCard(card, this.entries.get((int)i).weight));
            return true;
        }
        return false;
    }

    void bumpWeight(String string, int n) {
        for (int i = 0; i < this.entries.size(); ++i) {
            if (!this.entries.get((int)i).card.name.equals(string)) continue;
            int n2 = Math.max(1, this.entries.get((int)i).weight + n);
            this.entries.set(i, new WeightedCard(this.entries.get((int)i).card, n2));
            return;
        }
    }

    CardPool toPool(Random random, int n, int n2) {
        return new CardPool(this.entries, n, n2, random);
    }

    String render() {
        int n = 0;
        for (int i = 0; i < this.entries.size(); ++i) {
            n += this.entries.get((int)i).weight;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < this.entries.size(); ++i) {
            WeightedCard weightedCard = this.entries.get(i);
            if (i > 0) {
                stringBuilder.append("  ");
            }
            stringBuilder.append(weightedCard.card.name).append(' ').append(String.format("%.1f%%", 100.0 * (double)weightedCard.weight / (double)n));
        }
        return stringBuilder.toString();
    }
}

