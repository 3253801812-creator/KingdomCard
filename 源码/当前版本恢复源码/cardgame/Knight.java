/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Battle;
import cardgame.Card;
import cardgame.CardLibrary;
import cardgame.Hero;
import cardgame.SkillInfo;
import cardgame.Special;
import cardgame.StatusType;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

final class Knight
extends Hero {
    Knight(Random random) {
        super("\u9a91\u58eb", 88, CardLibrary.playerDeck("\u9a91\u58eb"), random);
        this.cardDamageBonus = 2;
        this.statusStackLimit = 1;
    }

    @Override
    void onBattleStart(Battle battle) {
        super.onBattleStart(battle);
        this.recordPassive("\u94a2\u58c1", "\u4f24\u5bb3 +2 \u00b7 \u8d1f\u9762\u6700\u591a1\u5c42 \u00b7 \u62bd\u724c -1");
    }

    @Override
    void afterPlay(Battle battle, Card card, Card card2) {
        if (card.damage > 0 || card.special == Special.SLOT_STRIKE) {
            this.recordPassive("\u94a2\u58c1", "\u4f24\u5bb3\u724c\u6570\u503c +2");
        }
    }

    @Override
    void addStatus(StatusType statusType, int n) {
        boolean bl = statusType.negative() && n > 0 && this.statusOf(statusType) + n > this.statusLimit(statusType);
        super.addStatus(statusType, n);
        if (bl) {
            this.recordPassive("\u94a2\u58c1", "\u62b5\u5fa1\u8d1f\u9762\u53e0\u5c42\uff1a" + statusType.cn);
        }
    }

    @Override
    int normalTurnDrawCount() {
        return Math.max(0, this.drawPerTurn - 1);
    }

    @Override
    List<SkillInfo> skills() {
        return Arrays.asList(new SkillInfo("\u94a2\u58c1", "\u4f24\u5bb3\u7c7b\u578b\u724c\u6570\u503c +2\uff1b\u81ea\u8eab\u6240\u6709\u8d1f\u9762\u6548\u679c\u6700\u591a 1 \u5c42\uff1b\u6bcf\u56de\u5408\u62bd\u724c\u6570 -1", false), new SkillInfo("\u7a81\u56f4", "\u5f03\u7f6e 1 \u5f20\u624b\u724c\uff0c\u672c\u56de\u5408\u653b\u51fb\u69fd +1\uff1b\u82e5\u5f03\u7f6e\u7684\u662f\u653b\u51fb\u724c\uff0c\u518d\u6478 1 \u5f20\uff08\u4e0d\u9650\u6b21\u6570\uff09", true));
    }

    @Override
    int skillUsesPerTurn() {
        return -1;
    }

    @Override
    String skillBlockedReason() {
        return this.hand.isEmpty() ? "\u624b\u724c\u4e3a\u7a7a\uff0c\u6ca1\u6709\u724c\u53ef\u4ee5\u5f03\u7f6e" : null;
    }
}

