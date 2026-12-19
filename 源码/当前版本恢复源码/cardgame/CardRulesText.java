/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardType;
import cardgame.EquipKind;
import cardgame.PublicExpansion;
import cardgame.Special;
import java.util.ArrayList;
import java.util.List;

final class CardRulesText {
    private CardRulesText() {
    }

    static String describe(Card card) {
        if (card.nextUseDamageBonus > 0) {
            return CardRulesText.describe(card.afterEnhancement()) + "\u672c\u6b21\u4f7f\u7528\u4f24\u5bb3+" + card.nextUseDamageBonus + "\uff0c\u4f7f\u7528\u540e\u6d88\u5931\u3002";
        }
        String string = PublicExpansion.text(card);
        if (string != null) {
            return string;
        }
        String string2 = CardRulesText.mythic(card);
        if (string2 != null) {
            return string2;
        }
        if ("082".equals(card.id)) {
            return "\u6253\u51fa\u6216\u5f03\u7f6e\u6b64\u724c\u65f6\uff0c\u5bf9\u654c\u4eba\u9020\u62106\u70b9\u4f24\u5bb3\u3002\u88ab\u6280\u80fd\u5f03\u7f6e\u65f6\u4e5f\u4f1a\u89e6\u53d1\u3002";
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        if (card.equip != EquipKind.NONE) {
            arrayList.add("\u88c5\u5907\uff08" + card.equip.cn + "\uff09\uff0c\u4e0d\u5360\u69fd\u4f4d");
            arrayList.add(CardRulesText.equipment(card));
            return CardRulesText.join(arrayList);
        }
        if (card.slotFree) {
            arrayList.add(card.type == CardType.ATTACK ? "\u4e0d\u5360\u653b\u51fb\u69fd" : "\u4e0d\u5360\u529f\u80fd\u69fd");
        }
        if (card.dmgIfFoeUnblocked > 0) {
            arrayList.add("\u654c\u4eba\u65e0\u683c\u6321\u65f6\u9020\u6210" + card.dmgIfFoeUnblocked + "\u70b9\u4f24\u5bb3\uff0c\u5426\u5219\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3");
        } else if (card.dmgIfNoAttackInHand > 0) {
            arrayList.add("\u624b\u724c\u4e2d\u6ca1\u6709\u5176\u4ed6\u653b\u51fb\u724c\u65f6\u9020\u6210" + card.dmgIfNoAttackInHand + "\u70b9\u4f24\u5bb3\uff0c\u5426\u5219\u9020\u6210" + (card.damage + 1) / 2 + "\u70b9\u4f24\u5bb3");
        } else if (card.special == Special.CRUSH) {
            arrayList.add("\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u00d7\u5269\u4f59\u624b\u724c\u6570\u7684\u4f24\u5bb3\uff08\u4e0d\u542b\u6b64\u724c\uff09");
        } else if (card.damage > 0) {
            if (card.special == Special.PIERCE) {
                arrayList.add("\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u70b9\u771f\u5b9e\u4f24\u5bb3\uff08\u65e0\u89c6\u683c\u6321\u4e0e\u88c5\u5907\u9632\u5fa1\uff09");
            } else if (card.hits > 1) {
                arrayList.add("\u5bf9\u654c\u4eba\u9020\u6210" + card.hits + "\u6b21" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u6bcf\u6b21\u72ec\u7acb\u7ed3\u7b97");
            } else {
                arrayList.add("\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3");
            }
        }
        if (card.poison > 0) {
            arrayList.add("\u5bf9\u654c\u4eba\u65bd\u52a0" + card.poison + "\u5c42\u4e2d\u6bd2");
        }
        if (card.weaken > 0) {
            arrayList.add("\u5bf9\u654c\u4eba\u65bd\u52a0" + card.weaken + "\u56de\u5408\u865a\u5f31");
        }
        if (card.swapPiles) {
            arrayList.add("\u4ea4\u6362\u62bd\u724c\u5806\u4e0e\u5f03\u724c\u5806");
        }
        if (card.draw > 0) {
            arrayList.add("\u62bd" + card.draw + "\u5f20\u724c" + (card.swapPiles ? "\uff08\u4e0d\u4f1a\u62bd\u5230\u672c\u6b21\u4f7f\u7528\u7684\u6b64\u724c\uff09" : ""));
        }
        if (card.block > 0) {
            arrayList.add("\u83b7\u5f97" + card.block + "\u70b9\u683c\u6321\uff08\u81f3\u4e0b\u56de\u5408\u5f00\u59cb\uff09");
        }
        if (card.cleanse) {
            arrayList.add("\u6e05\u9664\u81ea\u8eab\u6240\u6709\u8d1f\u9762\u72b6\u6001\uff0c\u6062\u590d" + card.heal + "\u70b9\u751f\u547d\uff1b\u6bcf\u6e05\u9664\u4e00\u79cd\u989d\u5916\u6062\u590d2\u70b9\u751f\u547d");
        } else if (card.heal > 0) {
            arrayList.add("\u6062\u590d" + card.heal + "\u70b9\u751f\u547d");
        }
        if (card.selfDamage > 0) {
            arrayList.add("\u81ea\u8eab\u5931\u53bb" + card.selfDamage + "\u70b9\u751f\u547d");
        }
        if (card.regen > 0 && card.regenTurns > 0) {
            arrayList.add("\u4e0b\u56de\u5408\u8d77\uff0c\u8fde\u7eed" + card.regenTurns + "\u56de\u5408\u5f00\u59cb\u65f6\u6062\u590d" + card.regen + "\u70b9\u751f\u547d");
        }
        if (card.skipDraw) {
            arrayList.add("\u8df3\u8fc7\u4e0b\u56de\u5408\u7684\u62bd\u724c\u9636\u6bb5");
        }
        if (card.stripBlock > 0) {
            arrayList.add("\u79fb\u9664\u654c\u4eba" + card.stripBlock + "\u70b9\u683c\u6321");
        }
        if (!card.spawnId.isEmpty()) {
            String string3;
            Card card2 = CardBook.byId(card.spawnId);
            String string4 = string3 = card2 == null ? card.spawnId : card2.name;
            if (card.spawnToHand > 0) {
                arrayList.add("\u5c06" + card.spawnToHand + "\u5f20\u3010" + string3 + "\u3011\u52a0\u5165\u624b\u724c\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09");
            }
            if (card.spawnToDiscard > 0) {
                arrayList.add("\u5c06" + card.spawnToDiscard + "\u5f20\u3010" + string3 + "\u3011\u52a0\u5165\u5f03\u724c\u5806\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09");
            }
        }
        if (card.rampStep > 0) {
            arrayList.add("\u56de\u5408\u7ed3\u675f\u540e\u4ecd\u5728\u624b\u724c\u4e2d\u65f6\uff0c\u57fa\u7840\u4f24\u5bb3\u589e\u52a0" + card.rampStep + "\u70b9\uff0c\u6700\u9ad8" + card.rampCap + "\u70b9\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09");
        }
        if (card.nextHitBecomesHeal) {
            arrayList.add("\u4e0b\u4e00\u6b21\u53d7\u5230\u7684\u7269\u7406\u4f24\u5bb3\u6216\u4e2d\u6bd2\u4f24\u5bb3\u6539\u4e3a\u7b49\u91cf\u6062\u590d\u751f\u547d");
        }
        if (card.tripleFoeDebuffs) {
            arrayList.add("\u654c\u4eba\u4e2d\u6bd2\u5c42\u6570\u4e0e\u865a\u5f31\u56de\u5408\u6570\u53d8\u4e3a3\u500d\uff1b\u4e24\u8005\u5747\u4e3a0\u65f6\uff0c\u6539\u4e3a\u65bd\u52a02\u5c42\u4e2d\u6bd2\u4e0e2\u56de\u5408\u865a\u5f31");
        }
        if (card.slotBoostThisTurn) {
            arrayList.add("\u672c\u56de\u5408\u653b\u51fb\u69fd\u4e0e\u529f\u80fd\u69fd\u5404\u589e\u52a01");
        }
        if (card.lockPlayThisTurn) {
            arrayList.add("\u672c\u56de\u5408\u4e0d\u80fd\u518d\u4f7f\u7528\u5361\u724c");
        }
        if (card.skipDiscardThisTurn) {
            arrayList.add("\u8df3\u8fc7\u672c\u56de\u5408\u5f03\u724c\u9636\u6bb5");
        }
        if (card.endDiscard > 0) {
            arrayList.add("\u672c\u56de\u5408\u7ed3\u675f\u65f6\u968f\u673a\u5f03\u7f6e" + card.endDiscard + "\u5f20\u624b\u724c");
        }
        switch (card.special) {
            case FEINT: {
                arrayList.add("\u4e0b\u4e00\u5f20\u4f24\u5bb3\u724c\u7684\u4f24\u5bb3\u7ffb\u500d");
                break;
            }
            case SLOT_STRIKE: {
                arrayList.add("\u5bf9\u654c\u4eba\u9020\u62103\u00d7\u4f7f\u7528\u524d\u5269\u4f59\u653b\u51fb\u69fd\u6570\u7684\u4f24\u5bb3\uff08\u81f3\u5c11\u63091\u4e2a\u69fd\u8ba1\u7b97\uff09");
                break;
            }
            case DISASTER: {
                arrayList.add("\u53cc\u65b9\u6240\u6709\u8d1f\u9762\u72b6\u6001\u5c42\u6570\u7ffb\u500d\uff08\u542b\u51b0\u51bb\uff0c\u4e0d\u542b\u521a\u6027\uff09");
                break;
            }
            case MAGNET: {
                arrayList.add("\u5c06\u4e0a\u4e00\u5f20\u4f7f\u7528\u7684\u724c\u7684\u4e34\u65f6\u590d\u5236\u52a0\u5165\u624b\u724c\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09\uff1b\u4e0d\u80fd\u590d\u5236\u3010\u78c1\u94c1\u3011\u6216\u7528\u540e\u9500\u6bc1\u7684\u724c\uff1b\u6ca1\u6709\u4e0a\u4e00\u5f20\u724c\u65f6\u4e0d\u751f\u6548");
                break;
            }
            case DEATHWARD: {
                arrayList.add("\u5728\u624b\u724c\u4e2d\u65f6\uff0c\u751f\u547d\u5f52\u96f6\u540e\u5c06\u751f\u547d\u8bbe\u4e3a10\u5e76\u9500\u6bc1\u6b64\u724c");
                break;
            }
            case BLOCK_ALL: {
                arrayList.add("\u5b8c\u5168\u62b5\u6321\u4e0b\u4e00\u6b21\u7269\u7406\u4f24\u5bb3");
                break;
            }
            case HEAL_FULL: {
                arrayList.add("\u5c06\u751f\u547d\u6062\u590d\u81f3\u4e0a\u9650");
                break;
            }
        }
        if (card.restoresHp() || card.destroyAfterUse) {
            arrayList.add("\u4f7f\u7528\u540e\u672c\u573a\u6218\u6597\u9500\u6bc1");
        }
        return CardRulesText.join(arrayList);
    }

    private static String join(List<String> list) {
        return list.isEmpty() ? "\u65e0\u4e3b\u52a8\u6548\u679c\u3002" : String.join((CharSequence)"\u3002", list) + "\u3002";
    }

    static String equipment(Card card) {
        int n = card.equipAmount;
        switch (card.equipEffect) {
            case POISON_GUARD: {
                return "\u514d\u75ab\u4e2d\u6bd2\u65bd\u52a0\u4e0e\u4e2d\u6bd2\u4f24\u5bb3\uff0c\u6301\u7eed\u63a5\u4e0b\u6765" + n + "\u4e2a\u81ea\u8eab\u56de\u5408\uff08\u4f69\u6234\u65f6\u7acb\u5373\u751f\u6548\uff09";
            }
            case CICADA: {
                return "\u6bcf\u53d7\u5230\u4e00\u6b21\u654c\u65b9\u653b\u51fb\u64781\u5f20\u724c\uff08\u542b\u88ab\u683c\u6321\u6216\u514d\u75ab\u7684\u653b\u51fb\uff09\uff1b\u4ee5\u6b64\u6cd5\u6210\u529f\u6478" + n + "\u5f20\u724c\u540e\u9500\u6bc1";
            }
            case VIRTUE_BOOK: {
                return "\u6bcf\u6b21\u9020\u6210\u4f24\u5bb3\u56fa\u5b9a\u589e\u52a0" + n + "\u70b9\uff0c\u591a\u6bb5\u9010\u6bb5\u751f\u6548\uff1b\u81ea\u5df1\u65bd\u52a0\u7684\u4e2d\u6bd2\u4f24\u5bb3\u4e5f\u589e\u52a0" + n + "\u70b9";
            }
            case WINDBREAKER: {
                return "\u53d7\u5230\u4f24\u5bb3\u65f6\u6709" + n + "%\u6982\u7387\u514d\u75ab\uff0c\u5305\u62ec\u4e2d\u6bd2\u4f24\u5bb3";
            }
            case IRON_DOOR: {
                return "\u63a5\u4e0b\u6765" + n + "\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u65f6\uff0c\u82e5\u6ca1\u6709\u683c\u6321\u5219\u83b7\u5f975\u70b9\u683c\u6321\uff1b\u7b2c" + n + "\u6b21\u7ed3\u7b97\u540e\u9500\u6bc1";
            }
            case BODY_ARMOR: {
                return "\u4e0b" + String.valueOf(n == 2 ? "\u4e24" : Integer.valueOf(n)) + "\u6b21\u53d7\u5230\u7269\u7406\u4f24\u5bb3\u65f6\uff0c\u4f24\u5bb3\u51cf\u5c11" + n + "\u70b9\uff08\u6700\u4f4e\u4e3a0\uff09";
            }
            case STRAW_SHOES: 
            case BIRD_NEST: {
                return "\u53d7\u5230\u7269\u7406\u653b\u51fb\u65f6\uff0c\u6709" + n + "%\u6982\u7387\u514d\u75ab\u8be5\u6b21\u653b\u51fb";
            }
            case WOOD_SWORD: {
                return "\u6bcf\u6b21\u653b\u51fb\u7ed3\u7b97\u540e\uff0c\u82e5\u654c\u4eba\u4ecd\u6709\u683c\u6321\uff0c\u989d\u5916\u79fb\u9664" + n + "\u70b9\u683c\u6321";
            }
            case SLINGSHOT: {
                return "\u6bcf\u6b21\u653b\u51fb\u72ec\u7acb\u7ed3\u7b97\uff1a50%\u6982\u7387\u57fa\u7840\u4f24\u5bb3\u589e\u52a02\u70b9\uff0c50%\u6982\u7387\u5bf9\u81ea\u8eab\u9020\u62101\u70b9\u4f24\u5bb3";
            }
            case CHAIN_MAIL: {
                return "\u56de\u5408\u5f00\u59cb\u65f6\u83b7\u5f97" + n + "\u70b9\u683c\u6321";
            }
            case HERMIT_MASK: {
                return "\u5355\u6b21\u7269\u7406\u4f24\u5bb3\u5927\u4e8e5\u70b9\u65f6\uff0c\u8be5\u6b21\u4f24\u5bb3\u51cf\u5c11" + n + "\u70b9";
            }
            case WOODEN_BOW: {
                return "\u6bcf\u56de\u5408\u7b2c\u4e00\u5f20\u9020\u6210\u4f24\u5bb3\u7684\u653b\u51fb\u724c\uff0c\u57fa\u7840\u4f24\u5bb3\u589e\u52a0" + n + "\u70b9";
            }
            case REPEATER: {
                return "\u88c5\u5907\u5f53\u56de\u5408\u53ca\u4e0b\u56de\u5408\uff0c\u653b\u51fb\u69fd\u589e\u52a0" + n;
            }
            case VERDICT_SHIELD: {
                return "\u5b8c\u5168\u9632\u5fa1\u4e0d\u8d85\u8fc7" + n + "\u70b9\u7684\u7269\u7406\u4f24\u5bb3\u4e0e\u4e2d\u6bd2\u4f24\u5bb3";
            }
            case PIERCING_LANCE: {
                return "\u4f60\u9020\u6210\u7684\u7269\u7406\u653b\u51fb\u6539\u4e3a\u771f\u5b9e\u4f24\u5bb3\uff0c\u65e0\u89c6\u683c\u6321\u4e0e\u88c5\u5907\u9632\u5fa1";
            }
            case FULL_PLATE: {
                return "\u53d7\u5230\u7684\u7269\u7406\u4f24\u5bb3\u51cf\u5c11" + n + "\u70b9\uff08\u6700\u4f4e\u4e3a0\uff09";
            }
            case HERMES_FEATHER: {
                return "\u653b\u51fb\u724c\u4e0d\u5360\u653b\u51fb\u69fd\uff1b\u4f24\u5bb3\u51cf\u534a\uff0c\u5411\u4e0a\u53d6\u6574";
            }
            case KINGDOM_CREST: {
                return "\u6bcf\u4f7f\u7528\u4e00\u5f20\u529f\u80fd\u724c\uff0c\u83b7\u5f97" + n + "\u70b9\u683c\u6321";
            }
            case SWORD_IN_STONE: {
                return "\u672c\u56de\u5408\u5361\u724c\u9020\u6210\u7684\u6bcf\u6b21\u4f24\u5bb3\u589e\u52a0" + n + "\u70b9\uff1b\u56de\u5408\u7ed3\u675f\u65f6\u6b64\u88c5\u5907\u8fdb\u5165\u5f03\u724c\u5806";
            }
            case ANUBIS_SCALE: {
                return "\u56de\u5408\u5f00\u59cb\u65f6\uff0c\u82e5\u62bd\u724c\u5806\u4e0e\u5f03\u724c\u5806\u5f20\u6570\u4e4b\u5dee\u4e0d\u8d85\u8fc72\uff0c\u672c\u56de\u5408\u4f7f\u7528\u5361\u724c\u4e0d\u5360\u69fd\u4f4d";
            }
        }
        return "\u88c5\u5907\u751f\u6548";
    }

    static String mythic(Card card) {
        switch (card.id) {
            case "050": {
                return "\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u968f\u540e\u65bd\u52a03\u56de\u5408\u6613\u4f24\uff08\u53d7\u5230\u7684\u653b\u51fb\u4f24\u5bb3\u589e\u52a050%\uff09\u3002";
            }
            case "051": {
                return "\u5bf9\u654c\u4eba\u9020\u6210\u53cc\u65b9\u5f53\u524d\u751f\u547d\u4e4b\u5dee\u7edd\u5bf9\u503c\u7684\u4f24\u5bb3\uff0c\u6700\u591a25\u70b9\u3002";
            }
            case "052": {
                return "\u4ec5\u88c5\u5907\u6b66\u5668\u65f6\u53ef\u7528\u3002\u5bf9\u654c\u4eba\u9020\u62105\u6b21" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u6bcf\u6b21\u72ec\u7acb\u7ed3\u7b97\u7279\u6548\u3002";
            }
            case "053": {
                return "\u6d88\u8017\u5168\u90e8\u5269\u4f59\u653b\u51fb\u69fd\uff0c\u5bf9\u654c\u4eba\u9020\u62109\u00d7\u6d88\u8017\u69fd\u6570\u7684\u4f24\u5bb3\u3002\u81f3\u5c11\u9700\u89811\u4e2a\u653b\u51fb\u69fd\u3002";
            }
            case "054": {
                return "\u672c\u573a\u9996\u6b21\u4f7f\u7528\u3010\u4e03\u661f\u5251\u6cd5\u3011\uff1a\u6d88\u80172\u4e2a\u653b\u51fb\u69fd\uff0c\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\u5e76\u65bd\u52a07\u5c42\u4e2d\u6bd2\u30017\u56de\u5408\u865a\u5f31\u3002\u4e4b\u540e\u4f7f\u7528\uff1a\u6d88\u80171\u4e2a\u653b\u51fb\u69fd\uff0c\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\u3002";
            }
            case "055": {
                return "\u5c06\u3010\u51cb\u96f6\u5934\u3011\u54041\u5f20\u52a0\u5165\u62bd\u724c\u5806\u3001\u624b\u724c\u4e0e\u5f03\u724c\u5806\uff0c\u4ec5\u672c\u573a\u6218\u6597\u6709\u6548\u3002";
            }
            case "056": {
                return "\u83b7\u5f97" + card.block + "\u70b9\u683c\u6321\u3002\u4e0b\u56de\u5408\u8d77\uff0c\u8fde\u7eed3\u56de\u5408\u5f00\u59cb\u65f6\u6062\u590d8\u70b9\u751f\u547d\u3002\u4f7f\u7528\u540e\u672c\u573a\u6218\u6597\u9500\u6bc1\u3002";
            }
            case "057": {
                return "\u5c061\u5f20\u3010\u6c99\u66b4\u3011\u52a0\u5165\u624b\u724c\uff0c2\u5f20\u52a0\u5165\u62bd\u724c\u5806\uff0c\u4ec5\u672c\u573a\u6218\u6597\u6709\u6548\u3002\u4f7f\u7528\u540e\u672c\u573a\u6218\u6597\u9500\u6bc1\u3002";
            }
            case "058": {
                return "\u672c\u573a\u624b\u724c\u4e0a\u9650\u51cf\u5c112\uff0c\u653b\u51fb\u69fd\u4e0e\u529f\u80fd\u69fd\u5404\u589e\u52a03\u3002\u4e0b\u56de\u5408\u8d77\u8fde\u7eed3\u56de\u5408\uff1a\u624b\u724c\u4e0a\u9650\u589e\u52a01\uff0c\u4e24\u7c7b\u69fd\u5404\u51cf\u5c111\u3002\u6700\u7ec8\u672c\u573a\u624b\u724c\u4e0a\u9650\u589e\u52a01\u3002\u4f7f\u7528\u540e\u672c\u573a\u6218\u6597\u9500\u6bc1\u3002";
            }
            case "059": {
                return "\u62bd6\u5f20\u724c\u3002\u9009\u62e9\u5f03\u7f6e1\uff5e4\u5f20\u724c\u540d\u5404\u4e0d\u76f8\u540c\u7684\u624b\u724c\uff0c\u672c\u56de\u5408\u653b\u51fb\u69fd\u589e\u52a0\u5f03\u7f6e\u5f20\u6570\u51cf1\u3002";
            }
            case "060": {
                return "\u5c062\u5f20\u3010\u70b8\u5f39\u3011\u52a0\u5165\u5f03\u724c\u5806\uff0c\u4ec5\u672c\u573a\u6218\u6597\u6709\u6548\u3002\u4f7f\u7528\u540e\u672c\u573a\u6218\u6597\u9500\u6bc1\u3002";
            }
            case "083": {
                return "\u4e0d\u5360\u529f\u80fd\u69fd\u3002\u5bf9\u654c\u4eba\u65bd\u52a0" + card.poison + "\u5c42\u4e2d\u6bd2\uff0c\u672c\u56de\u5408\u653b\u51fb\u69fd\u4e0e\u529f\u80fd\u69fd\u5404\u589e\u52a01\u3002";
            }
            case "084": {
                return "\u4e0d\u5360\u653b\u51fb\u69fd\u3002\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u72ec\u7acb\u7ed3\u7b97\u7279\u6548\u3002\u4ece\u62bd\u724c\u5806\u968f\u673a\u83b7\u5f971\u5f20\u653b\u51fb\u724c\u52a0\u5165\u624b\u724c\uff0c\u8be5\u724c\u4ec5\u672c\u573a\u6218\u6597\u4e0d\u5360\u653b\u51fb\u69fd\u3002";
            }
            case "085": {
                return "\u5bf9\u654c\u4eba\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u5f03\u7f6e\u5176\u4f59\u6240\u6709\u624b\u724c\u3002\u6b64\u724c\u88ab\u5f03\u7f6e\u65f6\uff0c\u81ea\u8eab\u5931\u53bb10\u70b9\u751f\u547d\uff1b\u6b63\u5e38\u4f7f\u7528\u4e0d\u89e6\u53d1\u6b64\u81ea\u4f24\u3002";
            }
        }
        return null;
    }

    static String face(Card card) {
        if (card.nextUseDamageBonus > 0) {
            return CardRulesText.describe(card);
        }
        if (card.equip != EquipKind.NONE) {
            return CardRulesText.equipment(card) + "\u3002";
        }
        switch (card.id) {
            case "082": {
                return "\u6253\u51fa\u6216\u5f03\u7f6e\u6b64\u724c\u65f6\uff0c\u5bf9\u654c\u4eba\u9020\u62106\u70b9\u4f24\u5bb3\u3002";
            }
            case "054": {
                return "\u672c\u573a\u9996\u7528\uff1a2\u653b\u51fb\u69fd\uff0c" + card.damage + "\u70b9\u4f24\u5bb3\u30017\u5c42\u4e2d\u6bd2\u4e0e7\u56de\u5408\u865a\u5f31\u3002\u4e4b\u540e\uff1a1\u653b\u51fb\u69fd\uff0c" + card.damage + "\u70b9\u4f24\u5bb3\u3002";
            }
            case "058": {
                return "\u672c\u573a\u624b\u724c\u4e0a\u9650-2\uff0c\u4e24\u7c7b\u69fd\u5404+3\u3002\u4e0b\u56de\u5408\u8d77\u8fde\u7eed3\u56de\u5408\uff1a\u4e0a\u9650+1\uff0c\u4e24\u7c7b\u69fd\u5404-1\u3002\u4f7f\u7528\u540e\u672c\u573a\u9500\u6bc1\u3002";
            }
            case "084": {
                return "\u4e0d\u5360\u653b\u51fb\u69fd\u3002\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\u3002\u4ece\u62bd\u724c\u5806\u968f\u673a\u83b7\u5f971\u5f20\u653b\u51fb\u724c\uff0c\u8be5\u724c\u672c\u573a\u4e0d\u5360\u653b\u51fb\u69fd\u3002";
            }
            case "085": {
                return "\u9020\u6210" + card.damage + "\u70b9\u4f24\u5bb3\uff0c\u5f03\u7f6e\u5176\u4f59\u624b\u724c\u3002\u6b64\u724c\u88ab\u5f03\u7f6e\u65f6\uff0c\u81ea\u8eab\u5931\u53bb10\u70b9\u751f\u547d\u3002";
            }
        }
        if (card.special == Special.MAGNET) {
            return "\u590d\u5236\u4e0a\u4e00\u5f20\u4f7f\u7528\u7684\u724c\u52a0\u5165\u624b\u724c\uff0c\u4ec5\u672c\u573a\u6709\u6548\uff1b\u4e0d\u80fd\u590d\u5236\u3010\u78c1\u94c1\u3011\u6216\u7528\u540e\u9500\u6bc1\u7684\u724c\u3002";
        }
        String string = CardRulesText.describe(card);
        return string.replace("\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09", "\uff08\u4ec5\u672c\u573a\uff09").replace("\u4f7f\u7528\u540e\u672c\u573a\u6218\u6597\u9500\u6bc1", "\u4f7f\u7528\u540e\u672c\u573a\u9500\u6bc1");
    }
}

