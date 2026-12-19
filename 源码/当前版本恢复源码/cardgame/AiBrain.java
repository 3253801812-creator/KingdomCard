/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardType;
import cardgame.Hero;
import cardgame.HighPriest;
import cardgame.Knight;
import cardgame.Log;
import cardgame.Magnate;
import cardgame.Settings;
import cardgame.Special;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.List;

final class AiBrain {
    private AiBrain() {
    }

    static void playTurn(Battle battle, Actor actor, double d, Log log) {
        Hero hero;
        Actor actor2 = battle.other(actor);
        if ((double)actor.hp <= (double)actor.maxHp * 0.45) {
            AiBrain.tryFunction(battle, actor, true);
        }
        if (actor instanceof Magnate) {
            hero = (Magnate)actor;
            if (hero.canUseSkill() && ((Magnate)hero).hand.size() >= 3 && battle.rnd.nextDouble() < 0.45) {
                battle.useActiveSkill(hero);
            }
        } else if (actor instanceof Knight) {
            hero = (Knight)actor;
            if (hero.canUseSkill() && ((Knight)hero).hand.size() >= 2 && !actor2.isDead()) {
                battle.useActiveSkill(hero);
            }
        } else if (actor instanceof HighPriest && (hero = (HighPriest)actor).canUseSkill() && ((HighPriest)hero).skillBlockedReason() == null && ((HighPriest)hero).hand.size() >= 3 && !actor2.isDead()) {
            battle.useActiveSkill(hero);
        }
        if (d > 0.0 && battle.rnd.nextDouble() < d) {
            AiBrain.tryAttack(battle, actor);
        }
        AiBrain.tryEquip(battle, actor);
        int n = 0;
        while (battle.rnd.nextDouble() < Math.min(1.0, d + 0.1) && n++ < 2 && AiBrain.tryDebuff(battle, actor, actor2)) {
        }
        AiBrain.tryFunction(battle, actor, false);
        if (actor.hand.size() <= 2) {
            AiBrain.tryFunction(battle, actor, false);
        }
    }

    private static void tryEquip(Battle battle, Actor actor) {
        for (int i = 0; i < 2; ++i) {
            for (int j = 0; j < actor.hand.size(); ++j) {
                boolean bl;
                Card card = actor.hand.get(j);
                if (card.type != CardType.EQUIPMENT || !actor.canPlay(card)) continue;
                Card card2 = actor.equipped(card.equip);
                boolean bl2 = bl = card2 == null || card2.equipEffect == card.equipEffect && card.equipAmount > card2.equipAmount;
                if (!bl || !battle.playCard(actor, j)) continue;
                j = -1;
            }
        }
    }

    private static int attackValue(Actor actor, Card card, Actor actor2) {
        if (card.special == Special.CRUSH) {
            return card.damage * (actor.hand.size() - 1);
        }
        if (card.special == Special.FEINT) {
            int n = 0;
            for (int i = 0; i < actor.hand.size(); ++i) {
                Card card2 = actor.hand.get(i);
                if (card2 == card || card2.type != CardType.ATTACK || card2.damage <= n) continue;
                n = AiBrain.attackBase(actor, card2);
            }
            return n >= 5 ? n / 2 : 0;
        }
        return card.damage;
    }

    private static int attackBase(Actor actor, Card card) {
        if (card.special == Special.CRUSH) {
            return card.damage * Math.max(0, actor.hand.size() - 1);
        }
        return card.damage;
    }

    private static void tryAttack(Battle battle, Actor actor) {
        boolean bl = actor.flatDamageBonus > 0;
        block0: for (int i = 0; i < 2; ++i) {
            boolean bl2 = i == 0 != bl;
            int n = bl2 ? 1 : Math.max(1, actor.effectiveAttackCap());
            for (int j = 0; j < n; ++j) {
                int n2 = -1;
                int n3 = 0;
                for (int k = 0; k < actor.hand.size(); ++k) {
                    int n4;
                    Card card = actor.hand.get(k);
                    if (card.type != CardType.ATTACK || !actor.canPlay(card) || card.slotFree != bl2 || (n4 = AiBrain.attackValue(actor, card, battle.other(actor))) <= n3) continue;
                    n3 = n4;
                    n2 = k;
                }
                if (n2 < 0 || !battle.playCard(actor, n2)) continue block0;
            }
        }
    }

    private static boolean tryDebuff(Battle battle, Actor actor, Actor actor2) {
        int n = -1;
        int n2 = 0;
        for (int i = 0; i < actor.hand.size(); ++i) {
            int n3;
            boolean bl;
            Card card = actor.hand.get(i);
            boolean bl2 = bl = card.isDebuff() || card.cleanse || card.special == Special.DISASTER;
            if (!bl || !actor.canPlay(card)) continue;
            int n4 = 0;
            if (card.poison > 0 && actor2.statusOf(StatusType.POISON) < Settings.statusCap) {
                n4 = card.poison * 2 + (actor2.hp < actor2.maxHp / 3 ? 6 : 0);
            }
            if (card.weaken > 0 && actor2.statusOf(StatusType.WEAKEN) < Settings.statusCap) {
                n4 = Math.max(n4, card.weaken * 3 + 2);
            }
            if (card.cleanse) {
                n3 = actor.statusOf(StatusType.POISON) + actor.statusOf(StatusType.WEAKEN);
                int n5 = n4 = n3 > 0 || (double)actor.hp < (double)actor.maxHp * 0.6 ? 8 + 2 * n3 : 0;
            }
            if (card.special == Special.DISASTER) {
                n3 = actor2.statusOf(StatusType.POISON) + actor2.statusOf(StatusType.WEAKEN);
                int n6 = actor.statusOf(StatusType.POISON) + actor.statusOf(StatusType.WEAKEN);
                n4 = n3 * 3 - n6 * 4;
                if (n3 < 2) {
                    n4 = 0;
                }
            }
            if (n4 <= n2) continue;
            n2 = n4;
            n = i;
        }
        if (n >= 0 && n2 > 0) {
            return battle.playCard(actor, n);
        }
        return false;
    }

    private static void tryFunction(Battle battle, Actor actor, boolean bl) {
        int n = -1;
        int n2 = 0;
        for (int i = 0; i < actor.hand.size(); ++i) {
            Card card = actor.hand.get(i);
            if (card.type != CardType.FUNCTION || card.isDebuff() || card.cleanse || card.special == Special.DISASTER || !actor.canPlay(card)) continue;
            int n3 = 0;
            double d = 1.0 - (double)actor.hp / (double)actor.maxHp;
            if (card.special == Special.DEATHWARD) {
                n3 = 0;
            } else if (card.special == Special.HEAL_FULL) {
                n3 = (int)(d * 100.0);
            } else if (card.heal > 0) {
                n3 = Math.min(card.heal, actor.maxHp - actor.hp) * 6 + (bl ? 20 : 0);
            } else if (card.draw > 0) {
                n3 = card.draw * 5 + (bl ? 0 : 15);
            } else if (card.block > 0) {
                n3 = actor.blockPoints == 0 ? 18 + card.block * 4 : 6;
            } else if (card.special == Special.BLOCK_ALL) {
                n3 = actor.blockAllNext ? 0 : 22;
            } else if (card.special == Special.MAGNET) {
                Card card2 = actor.lastPlayed;
                n3 = card2 == null || card2.special == Special.MAGNET || card2.special == Special.DEATHWARD ? 0 : 14 + Math.max(card2.damage, card2.heal) + card2.draw * 4;
            }
            if (n3 > 0 && d < 0.25 && !bl && card.special != Special.MAGNET && card.draw == 0) {
                n3 = Math.max(1, n3 - 26);
            }
            if (n3 <= n2) continue;
            n2 = n3;
            n = i;
        }
        if (n >= 0 && n2 > 0) {
            battle.playCard(actor, n);
        }
    }

    static int discardScore(Actor actor, Card card) {
        if (card.special == Special.DEATHWARD) {
            return -10000;
        }
        if (card.special == Special.HEAL_FULL) {
            return (double)actor.hp > (double)actor.maxHp * 0.6 ? 80 : -60;
        }
        if (card.cleanse) {
            return 70;
        }
        if (card.heal > 0) {
            return (double)actor.hp > (double)actor.maxHp * 0.7 ? 90 : -50;
        }
        if (card.draw > 0) {
            return actor.hand.size() >= 4 ? 70 : -10;
        }
        if (card.special == Special.BLOCK_ALL) {
            return actor.blockAllNext ? 60 : -30;
        }
        if (card.block > 0) {
            return actor.blockPoints > 0 ? 55 : 20;
        }
        if (card.weaken > 0) {
            return 40;
        }
        if (card.poison > 0) {
            return 35;
        }
        if (card.special == Special.DISASTER) {
            return 45;
        }
        if (card.special == Special.MAGNET) {
            return actor.lastPlayed == null ? 65 : 30;
        }
        if (card.special == Special.FEINT) {
            return 42;
        }
        if (card.damage > 0) {
            return 10;
        }
        return 50;
    }

    static List<Integer> pickWorst(Actor actor, int n3) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < actor.hand.size(); ++i) {
            arrayList.add(i);
        }
        Actor actor2 = actor;
        List<Card> list = actor.hand;
        arrayList.sort((n, n2) -> Integer.compare(AiBrain.discardScore(actor2, (Card)list.get((int)n2)), AiBrain.discardScore(actor2, (Card)list.get((int)n))));
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (int i = 0; i < n3 && i < arrayList.size(); ++i) {
            arrayList2.add((Integer)arrayList.get(i));
        }
        return arrayList2;
    }

    static List<Integer> pickWorstDistinct(Actor actor, int n) {
        List<Integer> list = AiBrain.pickWorst(actor, actor.hand.size());
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        for (int i = 0; i < list.size() && arrayList.size() < n; ++i) {
            int n2 = list.get(i);
            String string = actor.hand.get((int)n2).name;
            if (arrayList2.contains(string)) continue;
            arrayList2.add(string);
            arrayList.add(n2);
        }
        return arrayList;
    }
}

