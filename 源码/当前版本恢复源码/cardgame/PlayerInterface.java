/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Bellwether;
import cardgame.Hero;
import java.util.ArrayList;
import java.util.List;

interface PlayerInterface {
    public void playTurn(Battle var1, Hero var2);

    public List<Integer> chooseCards(Battle var1, Actor var2, int var3, String var4);

    default public List<Integer> chooseQiaobianDiscard(Battle battle, Bellwether bellwether, int n) {
        List<Integer> list = this.chooseOptions(battle, bellwether, new String[]{"\u8df3\u8fc7\uff08\u5f03 1 \u5f20\u624b\u724c\uff09", "\u4e0d\u8df3\u8fc7"}, 1, "\u3010\u5de7\u53d8\u3011\u8df3\u8fc7" + Bellwether.phaseName(n) + "\u9636\u6bb5\uff1f" + Bellwether.rewardText(n));
        if (list == null || list.isEmpty() || list.get(0) != 0) {
            return new ArrayList<Integer>();
        }
        return this.chooseCards(battle, bellwether, 1, "\u3010\u5de7\u53d8\u3011\u8df3\u8fc7" + Bellwether.phaseName(n) + "\u9636\u6bb5 \u2014\u2014 \u5f03\u7f6e1\u5f20\u624b\u724c");
    }

    default public List<Integer> chooseDistinctCards(Battle battle, Actor actor, int n, String string) {
        return this.chooseCards(battle, actor, n, string);
    }

    default public void drawPhaseDone(Battle battle, Hero hero) {
    }

    default public void cardsDiscarded(Battle battle, Hero hero) {
    }

    public int chooseNumber(Battle var1, Hero var2, int var3, int var4, String var5);

    public List<Integer> chooseOptions(Battle var1, Hero var2, String[] var3, int var4, String var5);
}

