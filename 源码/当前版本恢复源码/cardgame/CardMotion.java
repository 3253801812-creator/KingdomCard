/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;

final class CardMotion {
    final Card card;
    final Kind kind;

    CardMotion(Card card, Kind kind) {
        this.card = card;
        this.kind = kind;
    }

    static enum Kind {
        DRAW,
        DISCARD,
        PLAY;

    }
}

