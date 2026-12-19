/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardRarity;
import cardgame.DeckSpec;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.WeightedCard;
import java.util.List;
import java.util.Random;

final class CardLibrary {
    CardLibrary() {
    }

    static DeckSpec playerDeck() {
        return CardLibrary.playerDeck("\u5bcc\u5546");
    }

    static DeckSpec playerDeck(String string) {
        DeckSpec deckSpec = new DeckSpec();
        for (Card card : CardBook.deck(string)) {
            WeightedCard weightedCard = deckSpec.find(card.name);
            if (weightedCard == null) {
                deckSpec.add(card, 5);
                continue;
            }
            deckSpec.entries.set(deckSpec.entries.indexOf(weightedCard), new WeightedCard(card, weightedCard.weight + 5));
        }
        int n = deckSpec.totalWeight();
        int n2 = 0;
        int n3 = 0;
        for (int i = 0; i < deckSpec.entries.size(); ++i) {
            WeightedCard weightedCard = deckSpec.entries.get(i);
            int n4 = ((n2 += weightedCard.weight) * 100 + n / 2) / n;
            deckSpec.entries.set(i, new WeightedCard(weightedCard.card, n4 - n3));
            n3 = n4;
        }
        return deckSpec;
    }

    static Card upgraded(Card card) {
        int n;
        if (card == null || card.name.endsWith("+")) {
            return card;
        }
        String string = card.name + "+";
        int n2 = card.damage > 0 ? card.damage + 3 : card.damage;
        int n3 = card.poison > 0 ? card.poison + 1 : card.poison;
        int n4 = card.weaken > 0 ? card.weaken + 1 : card.weaken;
        int n5 = card.draw;
        int n6 = card.heal > 0 ? card.heal + 2 : card.heal;
        int n7 = n = card.block > 0 ? card.block + 5 : card.block;
        if (card.id.isEmpty() && card.equip == EquipKind.NONE) {
            return Card.of(string, card.type, n2, n3, n4, n5, n6, card.cleanse, n, card.special);
        }
        Card.Builder builder = Card.build(string, card.type).id(card.id).rarity(card.rarity).dmg(n2).poison(n3).weaken(n4).draw(n5).heal(n6).block(n).special(card.special).selfDamage(card.selfDamage).regen(card.regen, card.regenTurns).stripBlock(card.stripBlock).endDiscard(card.endDiscard).spawn(card.spawnId, card.spawnToHand, card.spawnToDiscard).dmgIfFoeUnblocked(card.dmgIfFoeUnblocked).dmgIfNoAttackInHand(card.dmgIfNoAttackInHand).hits(card.hits).ramp(card.rampStep, card.rampCap);
        if (card.nextHitBecomesHeal) {
            builder.nextHitBecomesHeal();
        }
        if (card.tripleFoeDebuffs) {
            builder.tripleFoeDebuffs();
        }
        if (card.destroyAfterUse) {
            builder.destroyAfterUse();
        }
        if (card.token) {
            builder.token();
        }
        if (card.slotBoostThisTurn) {
            builder.slotBoostThisTurn();
        }
        if (card.swapPiles) {
            builder.swapPiles();
        }
        if (card.lockPlayThisTurn) {
            builder.lockPlayThisTurn();
        }
        if (card.skipDiscardThisTurn) {
            builder.skipDiscardThisTurn();
        }
        if (card.cleanse) {
            builder.cleanse();
        }
        if (card.slotFree) {
            builder.slotFree();
        }
        if (card.skipDraw) {
            builder.skipDraw();
        }
        if (card.equip != EquipKind.NONE) {
            int n8 = card.equipEffect == EquipEffect.CHAIN_MAIL || card.equipEffect == EquipEffect.KINGDOM_CREST || card.equipEffect == EquipEffect.WOOD_SWORD ? 5 : 1;
            builder.equip(card.equip, card.equipEffect, card.equipAmount + n8);
        }
        return builder.build();
    }

    static CardRarity rarity(Card card) {
        if (card == null) {
            return CardRarity.COMMON;
        }
        return card.rarity != null ? card.rarity : CardLibrary.rarity(card.name);
    }

    static CardRarity rarity(String string) {
        if (string == null) {
            return CardRarity.COMMON;
        }
        String string2 = string.endsWith("+") ? string.substring(0, string.length() - 1) : string;
        Card card = CardBook.byName(string2);
        return card == null ? CardRarity.COMMON : card.rarity;
    }

    static List<Card> rewardChoices(Random random) {
        return CardBook.rewardChoices(random, 1);
    }
}

