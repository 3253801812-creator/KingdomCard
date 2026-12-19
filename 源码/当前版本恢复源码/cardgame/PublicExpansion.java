/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardRarity;
import cardgame.CardType;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.Hit;
import cardgame.StatusType;

final class PublicExpansion {
    private PublicExpansion() {
    }

    static void resolve(Battle battle, Actor actor, Actor actor2, Card card) {
        switch (card.id) {
            case "088": {
                int n = Math.max(0, actor.effectiveAttackCap() - actor.playedAttacks);
                int n2 = Math.max(0, actor.effectiveFunctionCap() - actor.playedFunctions);
                actor.playedAttacks = actor.effectiveAttackCap() - Math.min(actor.effectiveAttackCap(), n2);
                actor.playedFunctions = actor.effectiveFunctionCap() - Math.min(actor.effectiveFunctionCap(), n);
                battle.log.info("  \u2192 \u3010\u4f3a\u673a\u800c\u52a8\u3011\u4ea4\u6362\u5269\u4f59\u69fd\u4f4d\uff1a" + actor.slotSummary());
                break;
            }
            case "089": {
                actor.addStatus(StatusType.POISON, 1);
                if (actor.statusOf(StatusType.POISON) <= 0) break;
                actor.poisonSource = actor;
                break;
            }
            case "090": {
                for (int i = 0; i < actor.hand.size(); ++i) {
                    Card card2 = actor.hand.get(i);
                    if (card2.type != CardType.ATTACK) continue;
                    actor.hand.set(i, card2.sharpenedCopy(2));
                }
                battle.log.info("  \u2192 \u3010\u70bc\u5203\u3011\u5f53\u524d\u624b\u4e2d\u653b\u51fb\u724c\u5404\u81ea\u4e0b\u4e00\u6b21\u4f7f\u7528\u4f24\u5bb3 +2");
                break;
            }
            case "094": {
                actor.parryReady = true;
                break;
            }
            case "095": {
                actor2.addStatus(StatusType.FROZEN, 1);
                break;
            }
            case "096": {
                actor.addStatus(StatusType.RIGIDITY, 1);
                break;
            }
            case "097": {
                int n = actor.blockPoints / 5 * 2;
                actor.blockPoints = 0;
                if (n <= 0) break;
                Hit hit = actor2.receiveEffectDamage(actor.damagePower(n, false));
                battle.afterDamage(actor, actor2, hit, false);
                battle.hitSound(actor2, hit);
                if (actor == battle.hero) {
                    battle.heroDealtDamage(actor2, hit.dealt);
                }
                battle.log.info("  \u2192 \u3010\u523a\u76fe\u3011\u6e05\u7a7a\u683c\u6321\uff0c\u9020\u6210 " + hit.dealt + " \u70b9\u4f24\u5bb3");
                break;
            }
            case "098": {
                actor.shuffleDiscardIntoDraw();
                break;
            }
        }
    }

    static String text(Card card) {
        switch (card.id) {
            case "086": {
                return "\u989d\u5916\u5360\u75281\u4e2a\u529f\u80fd\u69fd\u3002\u5bf9\u654c\u4eba\u9020\u62102\u6b21" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u6bcf\u6b21\u72ec\u7acb\u7ed3\u7b97\u3002";
            }
            case "088": {
                return "\u4ea4\u6362\u5f53\u524d\u5269\u4f59\u653b\u51fb\u69fd\u4e0e\u529f\u80fd\u69fd\u7684\u6570\u91cf\uff0c\u4e0d\u8d85\u8fc7\u5404\u81ea\u4e0a\u9650\uff08\u5148\u652f\u4ed8\u6b64\u724c\u529f\u80fd\u69fd\uff09\u3002";
            }
            case "089": {
                return "\u81ea\u8eab\u589e\u52a01\u5c42\u4e2d\u6bd2\uff0c\u5bf9\u654c\u4eba\u65bd\u52a0" + card.poison + "\u5c42\u4e2d\u6bd2\u3002";
            }
            case "090": {
                return "\u5f53\u524d\u624b\u4e2d\u7684\u653b\u51fb\u724c\u5404\u81ea\u4e0b\u4e00\u6b21\u4f7f\u7528\u65f6\u4f24\u5bb3\u589e\u52a02\u70b9\uff0c\u53ef\u53e0\u52a0\uff1b\u4f7f\u7528\u540e\u52a0\u6210\u6d88\u5931\u3002";
            }
            case "094": {
                return "\u4e0b\u4e00\u6b21\u5b9e\u9645\u53d7\u5230\u4f24\u5bb3\u65f6\uff0c\u5411\u654c\u4eba\u53cd\u5f39\u7b49\u91cf\u4f24\u5bb3\uff0c\u6700\u591a12\u70b9\uff1b\u53ea\u89e6\u53d1\u4e00\u6b21\u3002\u53cd\u5f39\u4e0d\u80fd\u8fde\u9501\u3002";
            }
            case "095": {
                return "\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u65bd\u52a01\u5c42\u51b0\u51bb\uff08\u4e0b\u56de\u5408\u4e0d\u80fd\u884c\u52a8\uff0c\u7136\u540e\u524a\u51cf1\u5c42\uff09\u3002";
            }
            case "096": {
                return "\u83b7\u5f971\u5c42\u521a\u6027\uff1a\u4e0b\u56de\u5408\u8d77\u6240\u6709\u8d1f\u9762\u72b6\u6001\u5931\u6548\u4e00\u56de\u5408\uff0c\u521a\u6027\u524a\u51cf1\u5c42\uff1b\u4e0d\u6e05\u9664\u8d1f\u9762\u72b6\u6001\u3002";
            }
            case "097": {
                return "\u6e05\u7a7a\u81ea\u8eab\u5168\u90e8\u683c\u6321\uff0c\u6bcf\u6e05\u96645\u70b9\u683c\u6321\uff0c\u5bf9\u654c\u4eba\u9020\u62102\u70b9\u4f24\u5bb3\uff08\u4e0d\u8db35\u70b9\u4e0d\u8ba1\uff09\u3002";
            }
            case "098": {
                return "\u5c06\u5f03\u724c\u5806\u5168\u90e8\u6d17\u5165\u62bd\u724c\u5806\u5e76\u6253\u4e71\uff1b\u6b64\u724c\u7ed3\u7b97\u540e\u8fdb\u5165\u5f03\u724c\u5806\u3002";
            }
        }
        return null;
    }

    static void define() {
        CardBook.add(Card.build("\u5341\u5b57\u65a9", CardType.ATTACK).id("086").rarity(CardRarity.COMMON).dmg(3).hits(2));
        CardBook.add(Card.build("\u56de\u65cb", CardType.ATTACK).id("087").rarity(CardRarity.COMMON).dmg(3).block(3));
        CardBook.add(Card.build("\u4f3a\u673a\u800c\u52a8", CardType.FUNCTION).id("088").rarity(CardRarity.COMMON));
        CardBook.add(Card.build("\u653e\u5c04\u6e90", CardType.FUNCTION).id("089").rarity(CardRarity.COMMON).poison(2));
        CardBook.add(Card.build("\u70bc\u5203", CardType.FUNCTION).id("090").rarity(CardRarity.COMMON));
        CardBook.add(Card.build("\u76ae\u9769\u62a4\u624b", CardType.EQUIPMENT).id("091").rarity(CardRarity.COMMON).equip(EquipKind.ARMOR, EquipEffect.POISON_GUARD, 2));
        CardBook.add(Card.build("\u8749", CardType.EQUIPMENT).id("092").rarity(CardRarity.COMMON).equip(EquipKind.ARMOR, EquipEffect.CICADA, 3));
        CardBook.add(Card.build("\u6c34\u51b2\u6ce2", CardType.ATTACK).id("093").rarity(CardRarity.RARE).dmg(5).weaken(2));
        CardBook.add(Card.build("\u632f\u5200", CardType.ATTACK).id("094").rarity(CardRarity.RARE));
        CardBook.add(Card.build("\u971c\u523a", CardType.ATTACK).id("095").rarity(CardRarity.RARE).dmg(4));
        CardBook.add(Card.build("\u6fc0\u52b1", CardType.FUNCTION).id("096").rarity(CardRarity.RARE));
        CardBook.add(Card.build("\u523a\u76fe", CardType.FUNCTION).id("097").rarity(CardRarity.RARE));
        CardBook.add(Card.build("\u6d17\u724c", CardType.FUNCTION).id("098").rarity(CardRarity.RARE));
        CardBook.add(Card.build("\u7f8e\u5fb7\u4e4b\u4e66", CardType.EQUIPMENT).id("099").rarity(CardRarity.RARE).equip(EquipKind.WEAPON, EquipEffect.VIRTUE_BOOK, 1));
        CardBook.add(Card.build("\u98ce\u8863", CardType.EQUIPMENT).id("100").rarity(CardRarity.RARE).equip(EquipKind.ARMOR, EquipEffect.WINDBREAKER, 25));
        CardBook.add(Card.build("\u94c1\u95e8", CardType.EQUIPMENT).id("101").rarity(CardRarity.RARE).equip(EquipKind.ARMOR, EquipEffect.IRON_DOOR, 3));
    }
}

