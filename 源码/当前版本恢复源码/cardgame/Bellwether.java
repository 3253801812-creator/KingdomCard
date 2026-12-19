/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardLibrary;
import cardgame.Hero;
import cardgame.SkillInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class Bellwether
extends Hero {
    static final int BASE_USES = 2;
    static final int LOW_HP_PERCENT = 40;
    static final int LOW_HP_USES = 3;
    static final int PHASE_DRAW = 1;
    static final int PHASE_PLAY = 2;
    static final int PHASE_DISCARD = 3;
    private int qiaobianUsed = 0;
    private boolean lowHpShown;

    @Override
    void resetBattleState() {
        super.resetBattleState();
        this.lowHpShown = false;
    }

    @Override
    synchronized void syncPassiveState() {
        boolean bl;
        boolean bl2 = bl = !this.isDead() && this.lowHp();
        if (bl && !this.lowHpShown) {
            this.recordPassive("\u4ea2\u6b4c", "\u4f4e\u8840\u91cf\uff1a\u5de7\u53d8\u4e0a\u9650\u63d0\u5347\u81f33\u6b21");
        }
        this.lowHpShown = bl;
    }

    Bellwether(Random random) {
        super("\u9886\u5934\u7f8a", 75, CardLibrary.playerDeck("\u9886\u5934\u7f8a"), random);
    }

    @Override
    List<SkillInfo> skills() {
        ArrayList<SkillInfo> arrayList = new ArrayList<SkillInfo>();
        arrayList.add(new SkillInfo("\u4ea2\u6b4c", "\u8840\u91cf\u5c11\u4e8e 40% \u65f6\uff0c\u3010\u5de7\u53d8\u3011\u6539\u4e3a\u6bcf\u56de\u5408\u81f3\u591a 3 \u6b21", false));
        arrayList.add(new SkillInfo("\u5de7\u53d8", "\u6478\u724c/\u51fa\u724c/\u5f03\u724c\u9636\u6bb5\u5f00\u59cb\u524d\uff0c\u53ef\u5f03 1 \u5f20\u624b\u724c\u8df3\u8fc7\u8be5\u9636\u6bb5\uff1a\u8df3\u8fc7\u6478\u724c\u2192\u4ece\u5f03\u724c\u5806\u62ff 2 \u5f20\uff1b\u8df3\u8fc7\u51fa\u724c\u2192\u6e05\u4e00\u79cd\u8d1f\u9762\u5e76\u56de\u590d 8 \u8840\uff1b\u8df3\u8fc7\u5f03\u724c\u2192\u770b\u724c\u5806\u9876 2 \u5f20\u5e76\u51b3\u5b9a\u662f\u5426\u7f6e\u5165\u5f03\u724c\u5806\u3002\u6bcf\u56de\u5408\u81f3\u591a 2 \u6b21", true, true));
        return arrayList;
    }

    @Override
    void beginTurn() {
        super.beginTurn();
        this.qiaobianUsed = 0;
    }

    boolean lowHp() {
        return this.maxHp > 0 && this.hp * 100 < this.maxHp * 40;
    }

    int qiaobianLimit() {
        return this.lowHp() ? 3 : 2;
    }

    int qiaobianLeft() {
        return Math.max(0, this.qiaobianLimit() - this.qiaobianUsed);
    }

    int qiaobianUsedCount() {
        return this.qiaobianUsed;
    }

    void useQiaobian() {
        ++this.qiaobianUsed;
    }

    static String phaseName(int n) {
        if (n == 1) {
            return "\u6478\u724c";
        }
        if (n == 2) {
            return "\u51fa\u724c";
        }
        if (n == 3) {
            return "\u5f03\u724c";
        }
        return "?";
    }

    static String rewardText(int n) {
        if (n == 1) {
            return "\u8df3\u8fc7\u5219\u4ece\u5f03\u724c\u5806\u62ff 2 \u5f20\u724c";
        }
        if (n == 2) {
            return "\u8df3\u8fc7\u5219\u6e05\u9664\u4e00\u79cd\u8d1f\u9762\u72b6\u6001\u5e76\u56de\u590d 8 \u70b9\u751f\u547d";
        }
        if (n == 3) {
            return "\u8df3\u8fc7\u5219\u770b\u724c\u5806\u9876 2 \u5f20\uff0c\u53ef\u628a\u5b83\u4eec\u7f6e\u5165\u5f03\u724c\u5806";
        }
        return "";
    }
}

