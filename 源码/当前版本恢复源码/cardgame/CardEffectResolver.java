/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardType;
import cardgame.EquipEffect;
import cardgame.Hit;
import cardgame.MythicRules;
import cardgame.PublicExpansion;
import cardgame.Special;
import cardgame.StatusType;

final class CardEffectResolver {
    private final Battle battle;

    CardEffectResolver(Battle battle) {
        this.battle = battle;
    }

    void resolve(Actor actor, Actor actor2, Card card, Card card2) {
        int n;
        int n2;
        if (card.damage > 0 || card.special == Special.SLOT_STRIKE) {
            boolean bl;
            int n3;
            n2 = card.damage;
            int n4 = n = card.type == CardType.ATTACK ? actor.nextAttackPotionBonus : 0;
            if (card.type == CardType.ATTACK) {
                actor.nextAttackPotionBonus = 0;
            }
            if ("051".equals(card.id)) {
                n2 = Math.min(25, Math.abs(actor.hp - actor2.hp));
            }
            if ("053".equals(card.id)) {
                n2 = 9 * actor.mythicSlots;
            }
            if (card.special == Special.CRUSH) {
                n2 = card.damage * actor.hand.size();
                this.battle.log.info("  \u2192 \u538b\u5236\u6309\u5269\u4f59\u624b\u724c " + actor.hand.size() + " \u5f20\u7ed3\u7b97\uff0c\u57fa\u7840\u4f24\u5bb3 " + n2);
            }
            if (card.dmgIfFoeUnblocked > 0) {
                if (actor2.blockPoints <= 0) {
                    n2 = card.dmgIfFoeUnblocked;
                    this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011" + actor2.name + " \u6ca1\u6709\u683c\u6321\uff0c\u6309 " + card.dmgIfFoeUnblocked + " \u70b9\u7ed3\u7b97");
                } else {
                    this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011" + actor2.name + " \u6709\u683c\u6321\uff08" + actor2.blockPoints + " \u5c42\uff09\uff0c\u6309 " + n2 + " \u70b9\u7ed3\u7b97");
                }
            }
            if (card.dmgIfNoAttackInHand > 0) {
                if (!this.battle.handHasAttackCard(actor)) {
                    n2 = card.dmgIfNoAttackInHand;
                    this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011\u624b\u724c\u91cc\u6ca1\u6709\u522b\u7684\u653b\u51fb\u724c\uff0c\u6309 " + card.dmgIfNoAttackInHand + " \u70b9\u7ed3\u7b97");
                } else {
                    n2 = (n2 + 1) / 2;
                    this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011\u624b\u724c\u91cc\u8fd8\u6709\u653b\u51fb\u724c\uff0c\u4f24\u5bb3\u51cf\u534a\u4e3a " + n2 + " \u70b9");
                }
            }
            int n5 = this.battle.relicAttackBonus(actor, card);
            if (card.rampStep > 0 && (n3 = this.battle.rampHold(actor, card)) > 0) {
                n2 = Math.min(card.rampCap, n2 + n3);
                this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011\u5df2\u7ecf\u6512\u4e86 +" + n3 + "\uff0c\u672c\u6b21\u6309 " + n2 + " \u70b9\u7ed3\u7b97");
            }
            if (card.special == Special.SLOT_STRIKE) {
                n3 = Math.max(1, actor.effectiveAttackCap() - actor.playedAttacks + 1);
                n2 = 3 * n3;
                this.battle.log.info("  \u2192 \u5168\u529b\u4e00\u51fb\u6309\u5269\u4f59\u653b\u51fb\u69fd " + n3 + " \u4e2a\u7ed3\u7b97\uff0c\u57fa\u7840\u4f24\u5bb3 " + n2);
            }
            if (card.type == CardType.ATTACK && !actor.bowUsedThisTurn && actor.hasEquipEffect(EquipEffect.WOODEN_BOW)) {
                actor.bowUsedThisTurn = true;
                n2 += actor.equipAmount(EquipEffect.WOODEN_BOW);
                this.battle.log.info("  \u2192 \u3010\u6728\u8d28\u5f13\u3011\u672c\u56de\u5408\u7b2c\u4e00\u5f20\u4f24\u5bb3\u724c +" + actor.equipAmount(EquipEffect.WOODEN_BOW));
            }
            n2 += card.nextUseDamageBonus;
            if (actor.doubleNextAttack) {
                n2 *= 2;
                n *= 2;
                actor.doubleNextAttack = false;
                this.battle.log.info("  \u2192 \u4f6f\u653b\u751f\u6548\uff1a\u672c\u6b21\u4f24\u5bb3\u7ffb\u500d");
            }
            n3 = card.type == CardType.ATTACK ? 1 : 0;
            boolean bl2 = bl = n3 != 0 && (card.special == Special.PIERCE || actor.hasEquipEffect(EquipEffect.PIERCING_LANCE));
            if (card.hits > 1) {
                int n6 = 0;
                for (int i = 0; i < card.hits && !actor2.isDead(); ++i) {
                    double d = actor.damagePower(n2 + this.battle.slingshotBonus(actor, card) + (i == 0 ? n + n5 : 0), n3 != 0);
                    Hit hit = bl ? actor2.receivePiercingAttack(d) : (n3 != 0 ? actor2.receiveAttack(d) : actor2.receiveEffectDamage(d));
                    n6 += hit.dealt;
                    this.battle.hitSound(actor2, hit);
                    this.battle.afterDamage(actor, actor2, hit, n3 != 0);
                    if (actor == this.battle.hero) {
                        this.battle.heroDealtDamage(actor2, hit.dealt);
                    }
                    this.battle.applyWeaponOnHit(actor, actor2, card);
                }
                this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011\u5206 " + card.hits + " \u6b21\u7ed3\u7b97\uff0c\u5bf9 " + actor2.name + " \u5171\u9020\u6210 " + n6 + " \u70b9\u4f24\u5bb3");
            } else {
                Hit hit;
                double d;
                double d2 = d = "051".equals(card.id) && n2 == 0 && n == 0 && n5 == 0 ? 0.0 : actor.damagePower(n2 + n + n5 + this.battle.slingshotBonus(actor, card), n3 != 0);
                Hit hit2 = bl ? actor2.receivePiercingAttack(d) : (hit = n3 != 0 ? actor2.receiveAttack(d) : actor2.receiveEffectDamage(d));
                if (actor == this.battle.hero) {
                    this.battle.heroDealtDamage(actor2, hit.dealt);
                }
                this.battle.hitSound(actor2, hit);
                this.battle.afterDamage(actor, actor2, hit, n3 != 0);
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("  \u2192 \u5bf9 ").append(actor2.name).append(" \u9020\u6210 ").append(hit.dealt).append(" \u70b9\u4f24\u5bb3");
                if (bl) {
                    stringBuilder.append("\uff08\u771f\u5b9e\u4f24\u5bb3\uff0c\u65e0\u89c6\u683c\u6321\uff09");
                } else if (hit.blocked > 0) {
                    stringBuilder.append("\uff08\u683c\u6321\u5438\u6536 ").append(hit.blocked).append("\uff09");
                }
                this.battle.log.info(stringBuilder.toString());
                this.battle.applyWeaponOnHit(actor, actor2, card);
            }
        }
        MythicRules.resolve(this.battle, actor, actor2, card);
        PublicExpansion.resolve(this.battle, actor, actor2, card);
        if (card.poison > 0) {
            n2 = card.poison;
            n2 = this.battle.applyPoison(actor, actor2, n2);
            this.battle.log.info("  \u2192 " + actor2.name + " \u4e2d\u6bd2 +" + n2 + "\uff08\u73b0 " + actor2.statusOf(StatusType.POISON) + " \u5c42\uff09");
        }
        if (card.weaken > 0) {
            n2 = card.weaken;
            actor2.addStatus(StatusType.WEAKEN, n2);
            this.battle.log.info("  \u2192 " + actor2.name + " \u865a\u5f31 +" + n2 + "\uff08\u73b0 " + actor2.statusOf(StatusType.WEAKEN) + " \u56de\u5408\uff09");
        }
        if (card.swapPiles) {
            n2 = actor.drawPileView().size();
            n = actor.discardPileView().size();
            actor.swapPiles();
            this.battle.log.info("  \u2192 \u3010\u5361\u724c\u9b54\u672f\u3011\u5f03\u724c\u5806\u4e0e\u6478\u724c\u5806\u4e92\u6362\uff08\u6478\u724c\u5806 " + n2 + " \u2194 \u5f03\u724c\u5806 " + n + "\uff09");
        }
        if (card.draw > 0 && !"059".equals(card.id)) {
            actor.drawCards(card.draw);
            this.battle.log.info("  \u2192 \u62bd " + card.draw + " \u5f20\u724c\uff08\u624b\u724c " + actor.hand.size() + "\uff09");
        }
        if (card.block > 0) {
            actor.blockPoints += card.block;
            this.battle.log.info("  \u2192 \u83b7\u5f97 " + card.block + " \u70b9\u683c\u6321\uff08\u5171 " + actor.blockPoints + "\uff09");
        }
        if (card.heal > 0 && !card.cleanse) {
            n2 = actor.hp;
            actor.heal(card.heal);
            this.battle.log.info("  \u2192 \u56de\u590d " + (actor.hp - n2) + " \u70b9\u751f\u547d\uff08" + actor.hp + "/" + actor.maxHp + "\uff09");
        }
        if (card.cleanse) {
            n2 = actor.hp;
            n = actor.clearNegativeStatuses();
            actor.heal(card.heal + 2 * n);
            this.battle.log.info("  \u2192 \u51c0\u5316\uff1a\u6e05\u9664 " + n + " \u79cd\u8d1f\u9762\u72b6\u6001\uff0c\u56de\u590d " + (actor.hp - n2) + " \u70b9\u751f\u547d\uff08" + actor.hp + "/" + actor.maxHp + "\uff09");
        }
        if (card.selfDamage > 0) {
            actor.hp = Math.max(0, actor.hp - card.selfDamage);
            this.battle.log.info("  \u2192 \u3010\u80cc\u6c34\u3011\u81ea\u8eab\u5931\u53bb " + card.selfDamage + " \u70b9\u751f\u547d\uff08" + actor.hp + "/" + actor.maxHp + "\uff09");
        }
        if (card.regen > 0 && card.regenTurns > 0) {
            actor.regenPerTurn = card.regen;
            actor.regenTurns = card.regenTurns;
            this.battle.log.info("  \u2192 \u3010\u706b\u67f4\u3011\u63a5\u4e0b\u6765 " + card.regenTurns + " \u56de\u5408\u6bcf\u56de\u5408\u56de\u590d " + card.regen + " \u70b9\u751f\u547d");
        }
        if (card.stripBlock > 0) {
            n2 = actor2.blockPoints;
            actor2.blockPoints = Math.max(0, actor2.blockPoints - card.stripBlock);
            this.battle.log.info("  \u2192 \u3010\u786b\u9178\u3011\u524a\u51cf " + actor2.name + " " + (n2 - actor2.blockPoints) + " \u70b9\u683c\u6321\uff08\u5269 " + actor2.blockPoints + "\uff09");
        }
        if (card.skipDraw) {
            actor.skipDrawNextTurn = true;
            this.battle.log.info("  \u2192 \u3010\u5de8\u77f3\u3011\u4e0b\u56de\u5408\u8df3\u8fc7\u6478\u724c\u9636\u6bb5");
        }
        if (card.endDiscard > 0) {
            actor.endDiscardPending += card.endDiscard;
            this.battle.log.info("  \u2192 \u3010\u6709\u501f\u6709\u8fd8\u3011\u672c\u56de\u5408\u7ed3\u675f\u65f6\u968f\u673a\u5f03\u7f6e " + card.endDiscard + " \u5f20\u724c");
        }
        if (card.spawnId.length() > 0) {
            Card card3 = CardBook.byId(card.spawnId);
            if (card3 == null) {
                this.battle.log.info("!! \u751f\u6210\u7684\u724c id=" + card.spawnId + " \u4e0d\u5728\u724c\u518c\u91cc\uff0c\u6548\u679c\u8df3\u8fc7");
            } else {
                for (n = 0; n < card.spawnToHand; ++n) {
                    actor.hand.add(card3);
                }
                if (card.spawnToHand > 0) {
                    this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011\u52a0\u5165 " + card.spawnToHand + " \u5f20\u300c" + card3.name + "\u300d\u5230\u624b\u724c\uff08\u624b\u724c " + actor.hand.size() + "\uff09");
                }
                for (n = 0; n < card.spawnToDiscard; ++n) {
                    actor.discardCard(card3);
                }
                if (card.spawnToDiscard > 0) {
                    this.battle.log.info("  \u2192 \u3010" + card.name + "\u3011\u52a0\u5165 " + card.spawnToDiscard + " \u5f20\u300c" + card3.name + "\u300d\u5230\u5f03\u724c\u5806\uff08\u5f03\u724c\u5806 " + actor.discardPileView().size() + "\uff09");
                }
            }
        }
        if (card.nextHitBecomesHeal) {
            actor.nextHitBecomesHeal = true;
            this.battle.log.info("  \u2192 \u3010\u4e71\u6b66\u3011\u4f60\u4e0b\u4e00\u6b21\u53d7\u5230\u7684\u4f24\u5bb3\u5c06\u53d8\u6210\u56de\u8840");
        }
        if (card.tripleFoeDebuffs) {
            int n7 = actor2.statusOf(StatusType.POISON);
            if (n7 + (n = actor2.statusOf(StatusType.WEAKEN)) > 0) {
                this.battle.applyPoison(actor, actor2, n7 * 2);
                actor2.addStatus(StatusType.WEAKEN, n * 2);
                this.battle.log.info("  \u2192 \u3010Duo\u3011" + actor2.name + " \u8d1f\u9762\u5c42\u6570 \u00d73\uff08\u4e2d\u6bd2 " + n7 + "\u2192" + actor2.statusOf(StatusType.POISON) + "\uff0c\u865a\u5f31 " + n + "\u2192" + actor2.statusOf(StatusType.WEAKEN) + "\uff09");
            } else {
                this.battle.applyPoison(actor, actor2, 2);
                actor2.addStatus(StatusType.WEAKEN, 2);
                this.battle.log.info("  \u2192 \u3010Duo\u3011" + actor2.name + " \u539f\u672c\u6ca1\u6709\u8d1f\u9762\u72b6\u6001\uff0c\u65bd\u52a0 2\u5c42\u4e2d\u6bd2 + 2\u56de\u5408\u865a\u5f31");
            }
        }
        if (card.slotBoostThisTurn) {
            ++actor.turnAttackCapBonus;
            ++actor.turnFunctionCapBonus;
            this.battle.log.info("  \u2192 \u3010\u52ab\u63a0\u3011\u672c\u56de\u5408\u653b\u51fb\u69fd\u4e0e\u529f\u80fd\u69fd\u5404 +1\uff08\u5269\u4f59 " + actor.slotSummary() + "\uff09");
        }
        if (card.lockPlayThisTurn) {
            actor.noMoreCardsThisTurn = true;
            this.battle.log.info("  \u2192 \u3010\u9884\u77e5\u3011\u672c\u56de\u5408\u4e0d\u80fd\u518d\u51fa\u724c");
        }
        if (card.skipDiscardThisTurn) {
            actor.skipDiscardThisTurn = true;
            this.battle.log.info("  \u2192 \u3010\u9884\u77e5\u3011\u672c\u56de\u5408\u8df3\u8fc7\u5f03\u724c\u9636\u6bb5");
        }
        switch (card.special) {
            case FEINT: {
                actor.doubleNextAttack = true;
                this.battle.log.info("  \u2192 \u4f6f\u653b\uff1a\u4e0b\u4e00\u6b21\u9020\u6210\u7684\u4f24\u5bb3\u7ffb\u500d");
                break;
            }
            case DISASTER: {
                actor.doubleStatuses();
                actor2.doubleStatuses();
                this.battle.log.info("  \u2192 \u5929\u707e\uff1a\u573a\u4e0a\u6240\u6709\u89d2\u8272\u8d1f\u9762\u72b6\u6001\u5c42\u6570\u7ffb\u500d\uff08" + actor.name + " \u4e2d\u6bd2" + actor.statusOf(StatusType.POISON) + "/\u865a\u5f31" + actor.statusOf(StatusType.WEAKEN) + "\uff0c" + actor2.name + " \u4e2d\u6bd2" + actor2.statusOf(StatusType.POISON) + "/\u865a\u5f31" + actor2.statusOf(StatusType.WEAKEN) + "\uff09");
                break;
            }
            case MAGNET: {
                if (card2 == null) {
                    this.battle.log.info("  \u2192 \u78c1\u94c1\uff1a\u672c\u573a\u8fd8\u6ca1\u6709\u4e0a\u4e00\u5f20\u724c\uff0c\u65e0\u6548\u679c");
                    break;
                }
                if (card2.special == Special.MAGNET) {
                    this.battle.log.info("  \u2192 \u78c1\u94c1\uff1a\u4e0d\u80fd\u83b7\u5f97\u78c1\u94c1\u672c\u8eab\uff0c\u65e0\u6548\u679c");
                    break;
                }
                if (card2.destroysOnUse()) {
                    this.battle.log.info("  \u2192 \u78c1\u94c1\uff1a\u4e0d\u80fd\u590d\u5236\u7528\u540e\u9500\u6bc1\u7684\u724c\uff0c\u65e0\u6548\u679c");
                    break;
                }
                actor.hand.add(card2.temporaryCopy());
                this.battle.log.info("  \u2192 \u78c1\u94c1\uff1a\u83b7\u5f97\u4e0a\u4e00\u5f20\u4f7f\u7528\u7684\u724c\u300c" + card2.name + "\u300d\uff08\u624b\u724c " + actor.hand.size() + "\uff09");
                break;
            }
            case BLOCK_ALL: {
                actor.blockAllNext = true;
                this.battle.log.info("  \u2192 \u94f6\u4e1d\u7fbd\u8863\uff1a\u5b8c\u5168\u62b5\u6321\u4e0b\u4e00\u6b21\u7269\u7406\u4f24\u5bb3");
                break;
            }
            case HEAL_FULL: {
                int n8 = actor.hp;
                actor.hp = actor.maxHp;
                this.battle.log.info("  \u2192 \u91d1\u4e1d\u7fbd\u8863\uff1a\u56de\u590d " + (actor.hp - n8) + " \u70b9\u751f\u547d\uff08" + actor.hp + "/" + actor.maxHp + "\uff09");
                break;
            }
        }
    }
}

