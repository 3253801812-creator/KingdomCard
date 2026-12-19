/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Battle;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardLibrary;
import cardgame.CardPoolCatalog;
import cardgame.CardType;
import cardgame.Hero;
import cardgame.SkillInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

final class Beggar
extends Hero {
    private int previousEndHand = -1;

    Beggar(Random random) {
        super("\u4e5e\u4e10", 80, CardLibrary.playerDeck("\u4e5e\u4e10"), random);
    }

    @Override
    List<SkillInfo> skills() {
        return Arrays.asList(new SkillInfo("\u56fa\u5b88", "\u5931\u53bb\u6700\u540e\u4e00\u5f20\u624b\u724c\u540e\uff0c\u6478 1 \u5f20\u724c", false), new SkillInfo("\u77ed\u5bf8", "\u56de\u5408\u7ed3\u675f\u65f6\uff0c\u82e5\u624b\u724c\u6570\u5c11\u4e8e\u4e0a\u56de\u5408\u7ed3\u675f\u65f6\uff0c\u968f\u673a\u83b7\u5f97 1 \u5f20\u529f\u80fd\u724c\u52a0\u5165\u624b\u724c\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09", false));
    }

    @Override
    void onBattleStart(Battle battle) {
        super.onBattleStart(battle);
        this.previousEndHand = -1;
    }

    @Override
    void afterLoseCards(Battle battle, String string, int n) {
        if (n > 0 && this.hand.isEmpty() && !this.isDead()) {
            battle.refillBeggarHand(this, string);
        }
    }

    @Override
    void endPhaseSkill(Battle battle) {
        if (!this.isDead() && this.previousEndHand >= 0 && this.hand.size() < this.previousEndHand) {
            ArrayList<Card> arrayList = new ArrayList<Card>();
            for (Card card : CardBook.shopable(CardPoolCatalog.forHero(this))) {
                if (card.type != CardType.FUNCTION) continue;
                arrayList.add(card);
            }
            if (!arrayList.isEmpty()) {
                Card card = ((Card)arrayList.get(this.rnd.nextInt(arrayList.size()))).temporaryCopy();
                this.hand.add(card);
                this.recordPassive("\u77ed\u5bf8", "\u83b7\u5f97\u529f\u80fd\u724c\u300c" + card.name + "\u300d");
                battle.log.info("  \u2605 \u4e5e\u4e10\u3010\u77ed\u5bf8\u3011\u624b\u724c\u6bd4\u4e0a\u56de\u5408\u7ed3\u675f\u65f6\u5c11\uff0c\u83b7\u5f97\u300c" + card.name + "\u300d\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09");
            }
        }
        this.previousEndHand = this.hand.size();
    }
}

