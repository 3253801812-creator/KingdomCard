/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.AiBrain;
import cardgame.Battle;
import cardgame.Hero;
import cardgame.HighPriest;
import cardgame.PlayerInterface;
import cardgame.Settings;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class AiPlayer
implements PlayerInterface {
    private final Random rnd;
    private final double aggression;

    AiPlayer(Random random, double d) {
        this.rnd = random;
        this.aggression = d;
    }

    @Override
    public void playTurn(Battle battle, Hero hero) {
        AiBrain.playTurn(battle, hero, this.aggression, battle.log);
    }

    @Override
    public List<Integer> chooseCards(Battle battle, Actor actor, int n, String string) {
        if (string != null && string.startsWith("\u3010\u795e\u5370\u3011")) {
            return HighPriest.sealPair(actor);
        }
        return AiBrain.pickWorst(actor, n);
    }

    @Override
    public List<Integer> chooseDistinctCards(Battle battle, Actor actor, int n, String string) {
        return AiBrain.pickWorstDistinct(actor, n);
    }

    @Override
    public int chooseNumber(Battle battle, Hero hero, int n, int n2, String string) {
        int n3;
        int n4 = n3 = hero.hand.size() <= 3 ? n2 : 2;
        if (n3 < n) {
            n3 = n;
        }
        if (n3 > n2) {
            n3 = n2;
        }
        return n3;
    }

    @Override
    public List<Integer> chooseOptions(Battle battle, Hero hero, String[] stringArray, int n, String string) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        if (string != null && string.startsWith("\u3010\u5de7\u53d8\u3011\u6e05\u9664")) {
            arrayList.add(hero.statusOf(StatusType.POISON) >= hero.statusOf(StatusType.WEAKEN) ? 0 : 1);
            return arrayList;
        }
        if (string != null && string.startsWith("\u3010\u5de7\u53d8\u3011")) {
            if (string.indexOf("\u8df3\u8fc7\u5f03\u724c\u9636\u6bb5") > 0) {
                arrayList.add(hero.hand.size() > Settings.endTurnKeep + 1 ? 0 : 1);
            } else if (string.indexOf("\u8df3\u8fc7") > 0) {
                arrayList.add(1);
            } else {
                arrayList.add(1);
            }
            return arrayList;
        }
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        int n2 = hero.maxHp - hero.hp;
        if (n2 >= 5) {
            arrayList2.add(0);
        }
        arrayList2.add(2);
        arrayList2.add(1);
        if (n2 > 0 && n2 < 5) {
            arrayList2.add(0);
        }
        for (int i = 0; i < arrayList2.size() && arrayList.size() < n; ++i) {
            int n3 = (Integer)arrayList2.get(i);
            if (n3 >= stringArray.length || arrayList.contains(n3)) continue;
            arrayList.add(n3);
        }
        return arrayList;
    }
}

