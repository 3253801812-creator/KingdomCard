/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.AiBrain;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardMotion;
import cardgame.CardRarity;
import cardgame.CardRulesText;
import cardgame.CardType;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.List;

final class MythicRules {
    MythicRules() {
    }

    static void define() {
        CardBook.add(MythicRules.add("050", "\u5965\u672f\u6fc0\u5149", CardType.ATTACK).dmg(15));
        CardBook.add(MythicRules.add("051", "\u6151\u5fc3", CardType.ATTACK).dmg(1));
        CardBook.add(MythicRules.add("052", "\u7bad\u7fbd", CardType.ATTACK).dmg(4).hits(5));
        CardBook.add(MythicRules.add("053", "\u8c61\u4e4b\u8df5\u8e0f", CardType.ATTACK).dmg(1));
        CardBook.add(MythicRules.add("054", "\u4e03\u661f\u5251\u6cd5", CardType.ATTACK).dmg(7));
        CardBook.add(MythicRules.add("055", "\u51cb\u96f6\u9ab7\u9ac5\u5934", CardType.FUNCTION));
        CardBook.add(MythicRules.add("056", "\u963f\u8499\u62c9", CardType.FUNCTION).regen(8, 3).block(50));
        CardBook.add(MythicRules.add("057", "\u8d5b\u7279", CardType.FUNCTION).destroyAfterUse());
        CardBook.add(MythicRules.add("058", "\u8d85\u524d\u6d88\u8d39", CardType.FUNCTION).destroyAfterUse());
        CardBook.add(MythicRules.add("059", "\u6709\u501f\u6709\u8fd8\uff01", CardType.FUNCTION).draw(6));
        CardBook.add(MythicRules.add("060", "\u65e0\u653f\u5e9c\u4e3b\u4e49", CardType.FUNCTION).destroyAfterUse());
        CardBook.add(MythicRules.add("083", "\u51cb\u96f6\u5934", CardType.FUNCTION).slotFree().poison(2).token());
        CardBook.add(MythicRules.add("084", "\u6c99\u66b4", CardType.ATTACK).dmg(6).slotFree().token());
        CardBook.add(MythicRules.add("085", "\u70b8\u5f39", CardType.FUNCTION).dmg(25).token());
    }

    private static Card.Builder add(String string, String string2, CardType cardType) {
        return Card.build(string2, cardType).id(string).rarity(CardRarity.MYTH);
    }

    static String text(String string) {
        Card card = CardBook.byId(string);
        return card == null ? null : CardRulesText.mythic(card);
    }

    static void resolve(Battle battle, Actor actor, Actor actor2, Card card) {
        switch (card.id) {
            case "050": {
                actor2.addStatus(StatusType.VULNERABLE, 3);
                break;
            }
            case "054": {
                if (!actor.sevenUsed) {
                    battle.applyPoison(actor, actor2, 7);
                    actor2.addStatus(StatusType.WEAKEN, 7);
                }
                actor.sevenUsed = true;
                break;
            }
            case "055": {
                actor.insertDrawCard(CardBook.byId("083").temporaryCopy());
                actor.hand.add(CardBook.byId("083").temporaryCopy());
                actor.discardCard(CardBook.byId("083").temporaryCopy());
                break;
            }
            case "057": {
                actor.hand.add(CardBook.byId("084").temporaryCopy());
                actor.insertDrawCard(CardBook.byId("084").temporaryCopy());
                actor.insertDrawCard(CardBook.byId("084").temporaryCopy());
                break;
            }
            case "058": {
                actor.battleHandDelta -= 2;
                actor.battleAttackDelta += 3;
                actor.battleFunctionDelta += 3;
                actor.debts.add(3);
                break;
            }
            case "059": {
                int n;
                actor.drawCards(6);
                if (actor == battle.hero) {
                    battle.player.drawPhaseDone(battle, battle.hero);
                }
                if ((n = Math.min(4, Battle.distinctNameCount(actor.hand))) <= 0) break;
                int n2 = actor == battle.hero ? battle.player.chooseNumber(battle, battle.hero, 1, n, "\u6709\u501f\u6709\u8fd8\uff01\u9009\u62e9\u5f03\u7f6e\u5f20\u6570\uff08\u4e0d\u540c\u724c\u540d\uff09") : n;
                n2 = Math.max(1, Math.min(n, n2));
                List<Integer> list = actor == battle.hero ? battle.player.chooseDistinctCards(battle, actor, n2, "\u6709\u501f\u6709\u8fd8\uff01\u5f03\u7f6e\u4e0d\u540c\u724c\u540d\u7684\u724c") : AiBrain.pickWorst(actor, actor.hand.size());
                list = Battle.keepDistinct(actor, list, n2);
                for (int i = 0; list.size() < n2 && i < actor.hand.size(); ++i) {
                    ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
                    arrayList.add(i);
                    list = Battle.keepDistinct(actor, arrayList, n2);
                }
                battle.removeIndices(actor, list);
                actor.turnAttackCapBonus += list.size() - 1;
                break;
            }
            case "060": {
                actor.discardCard(CardBook.byId("085").temporaryCopy());
                actor.discardCard(CardBook.byId("085").temporaryCopy());
                break;
            }
            case "083": {
                ++actor.turnAttackCapBonus;
                ++actor.turnFunctionCapBonus;
                break;
            }
            case "084": {
                Card card2 = actor.takeRandomAttack();
                if (card2 == null) break;
                Card card3 = card2.temporaryFreeCopy();
                actor.hand.add(card3);
                actor.recordCardMotion(card3, CardMotion.Kind.DRAW);
                break;
            }
            case "085": {
                ArrayList<Integer> arrayList = new ArrayList<Integer>();
                for (int i = 0; i < actor.hand.size(); ++i) {
                    arrayList.add(i);
                }
                battle.removeIndices(actor, arrayList);
                break;
            }
        }
    }
}

