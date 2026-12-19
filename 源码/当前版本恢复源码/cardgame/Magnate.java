/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Battle;
import cardgame.Card;
import cardgame.CardLibrary;
import cardgame.Hero;
import cardgame.SkillInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class Magnate
extends Hero {
    private boolean usedCardThisTurn = false;
    private boolean usedCardLastTurn = false;

    Magnate(Random random) {
        super("\u5bcc\u5546", 70, CardLibrary.playerDeck("\u5bcc\u5546"), random);
        this.passiveHandLimit = 1;
    }

    @Override
    List<SkillInfo> skills() {
        ArrayList<SkillInfo> arrayList = new ArrayList<SkillInfo>();
        arrayList.add(new SkillInfo("\u62e5\u8d22", "\u624b\u724c\u4e0a\u9650 +1\uff1b\u4e0a\u56de\u5408\u6ca1\u51fa\u8fc7\u724c\u7684\u8bdd\uff0c\u56de\u5408\u5f00\u59cb\u591a\u6478 1 \u5f20", false));
        arrayList.add(new SkillInfo("\u8d22\u4ee4", "\u6bcf\u56de\u5408\u9650\u4e00\u6b21\uff1a\u5f03\u7f6e 3 \u5f20\u624b\u724c\uff0c\u7136\u540e\u6478 3 \u5f20\uff1b\u624b\u724c\u4e0d\u8db3 3 \u5f20\u65e0\u6cd5\u53d1\u52a8", true));
        return arrayList;
    }

    @Override
    void onBattleStart(Battle battle) {
        super.onBattleStart(battle);
        this.usedCardThisTurn = false;
        this.usedCardLastTurn = false;
        this.recordPassive("\u62e5\u8d22", "\u624b\u724c\u4e0a\u9650 +1");
    }

    @Override
    void beginTurn() {
        super.beginTurn();
        this.usedCardLastTurn = this.usedCardThisTurn;
        this.usedCardThisTurn = false;
    }

    @Override
    int turnStartDrawBonus() {
        return this.usedCardLastTurn ? 0 : 1;
    }

    @Override
    void afterPlay(Battle battle, Card card, Card card2) {
        this.usedCardThisTurn = true;
    }

    @Override
    String skillBlockedReason() {
        return this.hand.size() < 3 ? "\u9700\u8981\u81f3\u5c11 3 \u5f20\u624b\u724c" : null;
    }
}

