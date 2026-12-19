/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardLibrary;
import cardgame.CardRarity;
import cardgame.CardType;
import cardgame.Hero;
import cardgame.HeroKind;
import cardgame.SkillInfo;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class HighPriest
extends Hero {
    static final int BLOOD_STEP = 10;
    static final int BLOOD_HEAL = 3;
    static final int SEALS_PER_BATTLE = 3;
    int battleSeals = 0;
    int dealtTotal = 0;
    private int healedSteps = 0;

    HighPriest(Random random) {
        super("\u5927\u796d\u53f8", 80, CardLibrary.playerDeck("\u5927\u796d\u53f8"), random);
    }

    @Override
    List<SkillInfo> skills() {
        ArrayList<SkillInfo> arrayList = new ArrayList<SkillInfo>();
        arrayList.add(new SkillInfo("\u51ed\u8840", "\u7d2f\u8ba1\u6bcf\u9020\u621010\u70b9\u4f24\u5bb3\u56de\u590d3\u8840\uff1b\u6bcf\u4f7f\u7528\u4e00\u5f20\u653b\u51fb\u724c\uff0c\u989d\u5916\u65bd\u52a01\u5c42\u4e2d\u6bd2\uff0870%\uff09\u62161\u56de\u5408\u865a\u5f31\uff0830%\uff09", false));
        arrayList.add(new SkillInfo("\u795e\u5370", "\u9500\u6bc1\u624b\u4e2d\u4efb\u610f\u4e24\u5f20\u540c\u7a00\u6709\u5ea6\u7684\u724c\uff0c\u968f\u673a\u83b7\u5f97\u4e00\u5f20\u66f4\u9ad8\u7a00\u6709\u5ea6\u7684\u4e34\u65f6\u724c\uff1b\u6750\u6599\u672c\u573a\u4e0d\u518d\u51fa\u73b0\uff1b\u6bcf\u56de\u54081\u6b21\uff0c\u6bcf\u573a\u6700\u591a3\u6b21", true));
        return arrayList;
    }

    @Override
    void resetBattleState() {
        super.resetBattleState();
        this.dealtTotal = 0;
        this.healedSteps = 0;
        this.battleSeals = 0;
        this.skillUsesThisTurn = 0;
    }

    @Override
    int skillUsesPerTurn() {
        return 1;
    }

    @Override
    int skillUsesLeft() {
        return Math.min(super.skillUsesLeft(), Math.max(0, 3 - this.battleSeals));
    }

    @Override
    void markSkillUsed() {
        super.markSkillUsed();
        ++this.battleSeals;
    }

    @Override
    String skillUsesText() {
        return "\u56de\u5408\u5269" + this.skillUsesLeft() + "/1\u6b21 \u00b7 \u672c\u573a\u5269" + Math.max(0, 3 - this.battleSeals) + "/3\u6b21";
    }

    static List<Card> higherCards(CardRarity cardRarity) {
        return HighPriest.higherCards(cardRarity, HeroKind.HIGH_PRIEST);
    }

    static List<Card> higherCards(CardRarity cardRarity, HeroKind heroKind) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        for (Card card : CardBook.shopable(heroKind)) {
            if (card.token || CardLibrary.rarity(card).tier() <= cardRarity.tier()) continue;
            arrayList.add(card);
        }
        return arrayList;
    }

    static List<Integer> sealPair(Actor actor) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < actor.hand.size(); ++i) {
            CardRarity cardRarity = CardLibrary.rarity(actor.hand.get(i));
            if (HighPriest.higherCards(cardRarity).isEmpty()) continue;
            for (int j = i + 1; j < actor.hand.size(); ++j) {
                if (CardLibrary.rarity(actor.hand.get(j)) != cardRarity) continue;
                arrayList.add(i);
                arrayList.add(j);
                return arrayList;
            }
        }
        return arrayList;
    }

    @Override
    String skillBlockedReason() {
        if (this.battleSeals >= 3) {
            return "\u672c\u573a\u795e\u5370\u5df2\u4f7f\u75283\u6b21";
        }
        if (super.skillUsesLeft() == 0) {
            return "\u672c\u56de\u5408\u795e\u5370\u5df2\u4f7f\u75281\u6b21";
        }
        return HighPriest.sealPair(this).isEmpty() ? "\u9700\u8981\u4e24\u5f20\u540c\u7a00\u6709\u5ea6\u624b\u724c\uff0c\u4e14\u724c\u5e93\u4e2d\u6709\u66f4\u9ad8\u7a00\u6709\u5ea6\u7684\u724c" : null;
    }

    @Override
    void afterPlay(Battle battle, Card card, Card card2) {
        if (card.type != CardType.ATTACK) {
            return;
        }
        StatusType statusType = this.rnd.nextInt(10) < 7 ? StatusType.POISON : StatusType.WEAKEN;
        battle.other(this).addStatus(statusType, 1);
        this.recordPassive("\u51ed\u8840", "\u65bd\u52a01" + (statusType == StatusType.POISON ? "\u5c42\u4e2d\u6bd2" : "\u56de\u5408\u865a\u5f31"));
        battle.log.info("  \u2605 \u5927\u796d\u53f8\u3010\u51ed\u8840\u3011\uff1a\u653b\u51fb\u724c\u4f7f\u7528\u540e\uff0c\u989d\u5916\u65bd\u52a01" + (statusType == StatusType.POISON ? "\u5c42" : "\u56de\u5408") + statusType.cn);
    }

    @Override
    void onDamageDealt(Battle battle, Actor actor, int n) {
        this.dealtTotal += Math.max(0, n);
        int n2 = this.dealtTotal / 10;
        if (n2 <= this.healedSteps) {
            return;
        }
        int n3 = n2 - this.healedSteps;
        this.healedSteps = n2;
        int n4 = this.hp;
        this.heal(3 * n3);
        this.recordPassive("\u51ed\u8840", "\u7d2f\u8ba1\u4f24\u5bb3\u56de\u8840 +" + (this.hp - n4));
        battle.log.info("  \u2605 \u5927\u796d\u53f8\u3010\u51ed\u8840\u3011\u7d2f\u8ba1\u4f24\u5bb3\u8fbe\u5230" + n2 * 10 + "\uff0c\u56de\u590d" + (this.hp - n4) + "\u70b9\u751f\u547d");
    }
}

