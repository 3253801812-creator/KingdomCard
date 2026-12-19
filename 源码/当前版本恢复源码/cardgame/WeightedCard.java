/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;

final class WeightedCard {
    final Card card;
    final int weight;

    WeightedCard(Card card, int n) {
        this.card = card;
        this.weight = n;
    }
}

