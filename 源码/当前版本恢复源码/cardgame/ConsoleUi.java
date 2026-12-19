/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.AiBrain;
import cardgame.Battle;
import cardgame.Card;
import cardgame.Hero;
import cardgame.HighPriest;
import cardgame.PlayerInterface;
import cardgame.Settings;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

final class ConsoleUi
implements PlayerInterface {
    private final Scanner sc;
    private final PrintStream out;

    ConsoleUi(Scanner scanner, PrintStream printStream) {
        this.sc = scanner;
        this.out = printStream;
    }

    private String readLine() {
        if (!this.sc.hasNextLine()) {
            return null;
        }
        return this.sc.nextLine();
    }

    @Override
    public void playTurn(Battle battle, Hero hero) {
        while (!battle.isFinished()) {
            this.printState(battle, hero);
            this.out.print("\u6307\u4ee4> ");
            String string = this.readLine();
            if (string == null) {
                return;
            }
            this.out.println();
            if ((string = string.trim().toLowerCase()).isEmpty()) continue;
            if (string.equals("e")) {
                return;
            }
            if (string.equals("?")) {
                this.printHelp(hero);
                continue;
            }
            if (string.equals("s")) {
                if (hero.hasActiveSkill()) {
                    battle.useActiveSkill(hero);
                    continue;
                }
                this.out.println("\u8be5\u89d2\u8272\u6ca1\u6709\u4e3b\u52a8\u6280\u80fd\u3002");
                continue;
            }
            if (string.equals("q")) {
                this.out.println("\u5df2\u9000\u51fa\u3002");
                System.exit(0);
            }
            try {
                int n = Integer.parseInt(string);
                if (n < 1 || n > hero.hand.size()) {
                    this.out.println("\u65e0\u6548\u7f16\u53f7\uff081~" + hero.hand.size() + "\uff09\u3002");
                    continue;
                }
                battle.playCard(hero, n - 1);
            }
            catch (NumberFormatException numberFormatException) {
                this.out.println("\u65e0\u6cd5\u8bc6\u522b\uff0c\u8f93\u5165 ? \u67e5\u770b\u5e2e\u52a9\u3002");
            }
        }
    }

    @Override
    public List<Integer> chooseCards(Battle battle, Actor actor, int n, String string) {
        return this.pickCards(battle, actor, n, string, false);
    }

    @Override
    public List<Integer> chooseDistinctCards(Battle battle, Actor actor, int n, String string) {
        return this.pickCards(battle, actor, n, string, true);
    }

    private List<Integer> pickCards(Battle battle, Actor actor, int n, String string, boolean bl) {
        ArrayList<Integer> arrayList;
        int n2 = Math.min(n, actor.hand.size());
        if (n2 <= 0) {
            return new ArrayList<Integer>();
        }
        if (Settings.autoDiscard) {
            List<Integer> list = string.startsWith("\u3010\u795e\u5370\u3011") ? HighPriest.sealPair(actor) : (bl ? AiBrain.pickWorstDistinct(actor, n2) : AiBrain.pickWorst(actor, n2));
            this.out.println("\u3010\u81ea\u52a8\u5f03\u724c\u3011" + string + " \u2192 " + this.describe(actor, list));
            return list;
        }
        while (true) {
            boolean bl2;
            Object object;
            this.out.println();
            this.out.println("\u3010" + string + "\u3011\u9700\u8981\u5f03\u7f6e " + n2 + " \u5f20\u724c" + (bl ? "\uff08\u724c\u540d\u4e0d\u53ef\u91cd\u590d\uff09" : "") + "\uff0c\u8bf7\u9009\u62e9\uff1a");
            this.printHand(actor);
            this.out.print("\u8f93\u5165 " + n2 + " \u4e2a\u7f16\u53f7\uff08\u7a7a\u683c\u5206\u9694\uff0c\u6216\u8f93\u5165 a \u81ea\u52a8\u9009\u62e9\uff09> ");
            String string2 = this.readLine();
            if (string2 == null) {
                return string.startsWith("\u3010\u795e\u5370\u3011") ? HighPriest.sealPair(actor) : (bl ? AiBrain.pickWorstDistinct(actor, n2) : AiBrain.pickWorst(actor, n2));
            }
            if ((string2 = string2.trim().toLowerCase()).equals("a")) {
                object = string.startsWith("\u3010\u795e\u5370\u3011") ? HighPriest.sealPair(actor) : (bl ? AiBrain.pickWorstDistinct(actor, n2) : AiBrain.pickWorst(actor, n2));
                this.out.println("  \u81ea\u52a8\u9009\u62e9\uff1a" + this.describe(actor, (List<Integer>)object));
                return object;
            }
            object = string2.split("\\s+");
            arrayList = new ArrayList<Integer>();
            boolean bl3 = bl2 = ((String[])object).length == n2;
            if (bl2) {
                for (int i = 0; i < ((String[])object).length; ++i) {
                    try {
                        int n3 = Integer.parseInt(object[i]) - 1;
                        if (n3 < 0 || n3 >= actor.hand.size() || arrayList.contains(n3)) {
                            bl2 = false;
                            break;
                        }
                        if (bl && ConsoleUi.sameName(actor, arrayList, n3)) {
                            this.out.println("  \u724c\u540d\u91cd\u590d\uff1a\u300c" + actor.hand.get((int)n3).name + "\u300d\u5df2\u7ecf\u9009\u8fc7\u4e86\u3002");
                            bl2 = false;
                            break;
                        }
                        arrayList.add(n3);
                        continue;
                    }
                    catch (NumberFormatException numberFormatException) {
                        bl2 = false;
                        break;
                    }
                }
            }
            if (bl2) break;
            this.out.println("\u8f93\u5165\u65e0\u6548\uff1a\u8bf7\u7ed9\u51fa " + n2 + " \u4e2a\u4e92\u4e0d\u91cd\u590d\u4e14\u5728\u8303\u56f4\u5185\u7684\u7f16\u53f7" + (bl ? "\uff0c\u4e14\u724c\u540d\u5404\u4e0d\u76f8\u540c" : "") + "\u3002");
        }
        this.out.println("  \u5f03\u7f6e\uff1a" + this.describe(actor, arrayList));
        return arrayList;
    }

    private static boolean sameName(Actor actor, List<Integer> list, int n) {
        String string = actor.hand.get((int)n).name;
        for (int i = 0; i < list.size(); ++i) {
            if (!actor.hand.get((int)list.get((int)i).intValue()).name.equals(string)) continue;
            return true;
        }
        return false;
    }

    @Override
    public int chooseNumber(Battle battle, Hero hero, int n, int n2, String string) {
        if (Settings.autoDiscard) {
            int n3 = hero.hand.size() <= 3 ? n2 : Math.min(2, n2);
            return Math.max(n, n3);
        }
        while (true) {
            this.out.println();
            this.out.print("\u3010" + string + "\u3011\uff08" + n + "~" + n2 + "\uff09> ");
            String string2 = this.readLine();
            if (string2 == null) {
                return n;
            }
            try {
                int n4 = Integer.parseInt(string2.trim());
                if (n4 >= n && n4 <= n2) {
                    return n4;
                }
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
            this.out.println("\u8bf7\u8f93\u5165 " + n + " \u5230 " + n2 + " \u4e4b\u95f4\u7684\u6570\u5b57\u3002");
        }
    }

    @Override
    public List<Integer> chooseOptions(Battle battle, Hero hero, String[] stringArray, int n, String string) {
        ArrayList<Integer> arrayList;
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        if (Settings.autoDiscard) {
            arrayList2.add(2);
            if (hero.maxHp - hero.hp >= 10 && arrayList2.size() < n) {
                arrayList2.add(0);
            }
            while (arrayList2.size() < n && arrayList2.size() < stringArray.length) {
                arrayList2.add(1);
            }
            return arrayList2;
        }
        while (true) {
            this.out.println();
            this.out.println("\u3010" + string + "\u3011");
            for (int i = 0; i < stringArray.length; ++i) {
                this.out.println("  " + (i + 1) + ") " + stringArray[i]);
            }
            this.out.print("\u8f93\u5165\u8981\u9009\u7684\u9879\uff08\u53ef\u591a\u9009\uff0c\u5982 13\uff1b\u76f4\u63a5\u56de\u8f66\u653e\u5f03\uff09> ");
            String string2 = this.readLine();
            if (string2 == null || string2.trim().isEmpty()) {
                return arrayList2;
            }
            arrayList = new ArrayList<Integer>();
            boolean bl = true;
            for (int i = 0; i < string2.trim().length(); ++i) {
                int n2 = string2.trim().charAt(i) - 49;
                if (n2 < 0 || n2 >= stringArray.length) {
                    bl = false;
                    break;
                }
                if (arrayList.contains(n2)) continue;
                arrayList.add(n2);
            }
            if (bl && arrayList.size() <= n) break;
            this.out.println("\u8f93\u5165\u65e0\u6548\uff08\u6700\u591a\u9009 " + n + " \u9879\uff09\u3002");
        }
        return arrayList;
    }

    private String describe(Actor actor, List<Integer> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (int i = 0; i < list.size(); ++i) {
            arrayList.add(actor.hand.get((int)list.get((int)i).intValue()).name);
        }
        return Battle.join(arrayList);
    }

    void printState(Battle battle, Hero hero) {
        this.out.println();
        this.out.println("========================= \u7b2c " + battle.heroTurns + " \u56de\u5408 =========================");
        this.out.println(" \u4f60  " + ConsoleUi.pad(hero.name, 4) + "\u751f\u547d " + hero.hp + "/" + hero.maxHp + "   " + hero.statusText());
        this.out.println(" \u654c  " + ConsoleUi.pad(battle.enemy.name, 4) + "\u751f\u547d " + battle.enemy.hp + "/" + battle.enemy.maxHp + "   " + battle.enemy.statusText());
        this.out.println(" \u69fd\u4f4d\u5269\u4f59  \u653b\u51fb " + Math.max(0, hero.effectiveAttackCap() - hero.playedAttacks) + " | \u529f\u80fd " + Math.max(0, hero.effectiveFunctionCap() - hero.playedFunctions) + "    \uff08\u672c\u56de\u5408\u5df2\u6253\u51fa " + hero.playedTotal + " \u5f20\uff0c\u56de\u5408\u7ed3\u675f\u9700\u5f03\u7f6e " + Math.max(0, hero.hand.size() - hero.handLimit()) + " \u5f20\uff09");
        this.out.println("--------------------------------------------------------------------");
        this.printHand(hero);
        StringBuilder stringBuilder = new StringBuilder("\u6307\u4ee4\uff1a\u7f16\u53f7\u51fa\u724c / e \u7ed3\u675f\u56de\u5408");
        if (hero.hasActiveSkill()) {
            stringBuilder.append(" / s ").append(hero.skillName());
        }
        stringBuilder.append(" / ? \u5e2e\u52a9");
        this.out.println(stringBuilder);
    }

    private void printHand(Actor actor) {
        for (int i = 0; i < actor.hand.size(); ++i) {
            Card card = actor.hand.get(i);
            this.out.println("  [" + (i + 1) + "] " + ConsoleUi.pad(card.name, 6) + "(" + card.type.cn + ")  " + card.effectText());
        }
        if (actor.hand.isEmpty()) {
            this.out.println("  \uff08\u624b\u724c\u4e3a\u7a7a\uff09");
        }
    }

    private void printHelp(Hero hero) {
        this.out.println();
        this.out.println("\u6bcf\u56de\u5408\u9650\u5236\uff1a\u653b\u51fb\u724c \u2264 " + hero.effectiveAttackCap() + " \u5f20\uff1b\u529f\u80fd\u724c \u2264 " + hero.effectiveFunctionCap() + " \u5f20\uff08\u4e0a\u4e2d\u6bd2 / \u865a\u5f31\u7684\u724c\u4e5f\u7b97\u529f\u80fd\u724c\uff09\u3002");
        this.out.println("\u56de\u5408\u7ed3\u675f\u5f03\u724c\uff1a\u53ea\u6709\u624b\u724c\u8d85\u8fc7\u4e0a\u9650 " + hero.handLimit() + " \u5f20\u65f6\u624d\u8981\u5f03\uff0c\u5f03\u5230 " + hero.handLimit() + " \u5f20\u4e3a\u6b62\uff08\u51fa\u724c\u591a\u5c11\u90fd\u4e0d\u7528\u989d\u5916\u5f03\u724c\uff09\u3002");
        if (hero.hasActiveSkill()) {
            this.out.println("\u4e3b\u52a8\u6280\u80fd\u3010" + hero.skillName() + "\u3011\uff1a" + hero.skillHint() + "\uff08\u6218\u6597\u4e2d\u6309 s \u4f7f\u7528\uff1b\u53ef\u7528\u6b21\u6570\u89c1\u6280\u80fd\u8bf4\u660e\uff09");
        }
        this.out.println("\u89d2\u8272\u7279\u6027\uff1a" + hero.passiveText());
        this.out.println("\u72b6\u6001\u8bf4\u660e\uff1a\u4e2d\u6bd2 = \u56de\u5408\u7ed3\u675f\u6309\u6700\u5927\u751f\u547d\u503c\u767e\u5206\u6bd4\u6263\u8840\uff0c\u6bcf\u56de\u5408\u51cf 1 \u5c42\uff0c\u4e0d\u5403\u865a\u5f31\u548c\u683c\u6321\uff1b");
        this.out.println("          \u865a\u5f31 = \u653b\u51fb\u4f24\u5bb3\u51cf\u5c1125%\uff1b\u6613\u4f24 = \u53d7\u5230\u653b\u51fb\u4f24\u5bb3\u589e\u52a050%\u3002\u6570\u5b57\u8868\u793a\u5269\u4f59\u81ea\u8eab\u56de\u5408\uff0c\u91cd\u590d\u65bd\u52a0\u5ef6\u957f\u65f6\u95f4\u3002");
        this.out.println("          \u683c\u6321 = \u6309\u70b9\u62b5\u6d88\u4f24\u5bb3\uff0c\u5269\u4f59\u683c\u6321\u5728\u81ea\u5df1\u4e0b\u4e00\u56de\u5408\u5f00\u59cb\u6e05\u7a7a\u3002");
    }

    static String pad(String string, int n) {
        StringBuilder stringBuilder = new StringBuilder(string);
        int n2 = 0;
        for (int i = 0; i < string.length(); ++i) {
            n2 += string.charAt(i) > '\u007f' ? 2 : 1;
        }
        while (n2 < n * 2) {
            stringBuilder.append(' ');
            ++n2;
        }
        return stringBuilder.toString();
    }

    static List<String> asList(String ... stringArray) {
        return new ArrayList<String>(Arrays.asList(stringArray));
    }
}

