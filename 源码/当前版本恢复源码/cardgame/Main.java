/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.AiPlayer;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardType;
import cardgame.ConsoleLog;
import cardgame.ConsoleUi;
import cardgame.Enemies;
import cardgame.Enemy;
import cardgame.GameFrame;
import cardgame.Hero;
import cardgame.HeroKind;
import cardgame.HeroKindLabels;
import cardgame.Log;
import cardgame.Settings;
import cardgame.SilentLog;
import cardgame.Sound;
import cardgame.Special;
import cardgame.Upgrade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] stringArray) {
        long l = 20240601L;
        int n = 0;
        boolean bl = false;
        int n2 = -1;
        boolean bl2 = true;
        boolean bl3 = false;
        for (int i = 0; i < stringArray.length; ++i) {
            String string = stringArray[i];
            if (string.equals("--seed") && i + 1 < stringArray.length) {
                l = Long.parseLong(stringArray[++i]);
                continue;
            }
            if (string.equals("--sim") && i + 1 < stringArray.length) {
                n = Integer.parseInt(stringArray[++i]);
                continue;
            }
            if (string.equals("--auto")) {
                Settings.autoDiscard = true;
                continue;
            }
            if (string.equals("--bucket") && i + 1 < stringArray.length) {
                Settings.bucketSize = Integer.parseInt(stringArray[++i]);
                continue;
            }
            if (string.equals("--maxrun") && i + 1 < stringArray.length) {
                Settings.maxRun = Integer.parseInt(stringArray[++i]);
                continue;
            }
            if (string.equals("--poison-round")) {
                Settings.poisonFloor = false;
                continue;
            }
            if (string.equals("--ruleset") && i + 1 < stringArray.length) {
                Settings.applyRuleset(Integer.parseInt(stringArray[++i]));
                continue;
            }
            if (string.equals("--v2")) {
                Settings.applyRuleset(2);
                continue;
            }
            if (string.equals("--v3")) {
                Settings.applyRuleset(3);
                continue;
            }
            if (string.equals("--poison") && i + 2 < stringArray.length) {
                Settings.poisonBasePct = Integer.parseInt(stringArray[++i]);
                Settings.poisonPerStackPct = Integer.parseInt(stringArray[++i]);
                continue;
            }
            if (string.equals("--weaken") && i + 1 < stringArray.length) {
                Settings.weakDamagePercent = Math.max(0, Math.min(100, Integer.parseInt(stringArray[++i])));
                continue;
            }
            if (string.equals("--no-weaken-decay")) {
                Settings.weakenDecays = false;
                continue;
            }
            if (string.equals("--fps") && i + 1 < stringArray.length) {
                Settings.uiFps = Math.max(1, Integer.parseInt(stringArray[++i]));
                continue;
            }
            if (string.equals("--anim-wait") && i + 1 < stringArray.length) {
                Settings.animWaitMs = Math.max(0, Integer.parseInt(stringArray[++i]));
                continue;
            }
            if (string.equals("--probe") && i + 1 < stringArray.length) {
                n2 = Integer.parseInt(stringArray[++i]);
                continue;
            }
            if (string.equals("--cli")) {
                bl = true;
                continue;
            }
            if (string.equals("--gui")) {
                bl = false;
                continue;
            }
            if (string.equals("--mute") || string.equals("--no-sound")) {
                bl2 = false;
                bl3 = true;
                continue;
            }
            if (string.equals("--sound")) {
                bl2 = true;
                bl3 = true;
                continue;
            }
            if (string.equals("--save") && i + 1 < stringArray.length) {
                Settings.savePath = stringArray[++i];
                continue;
            }
            if (!string.equals("--help")) continue;
            Main.printUsage();
            return;
        }
        String string = System.getProperty("cardgame.save");
        if (string != null && !string.isEmpty()) {
            Settings.savePath = string;
        }
        if (n > 0) {
            Sound.setEnabled(false);
            Main.runSim(n, l);
            return;
        }
        if (n2 >= 0) {
            Sound.setEnabled(false);
            Main.runProbe(n2, l);
            return;
        }
        Settings.musicEnabled = bl2;
        Sound.setEnabled(bl ? bl3 && bl2 : bl2);
        if (!bl && GameFrame.launch(l)) {
            return;
        }
        if (!bl) {
            System.out.println("[\u63d0\u793a] \u6ca1\u6709\u68c0\u6d4b\u5230\u56fe\u5f62\u73af\u5883\uff0c\u5df2\u56de\u9000\u5230\u547d\u4ee4\u884c\u6a21\u5f0f\u3002");
            Sound.setEnabled(bl3 && bl2);
        }
        Main.playInteractive(l);
    }

    private static void printUsage() {
        System.out.println("\u7528\u6cd5\uff1ajava cardgame.Main [\u9009\u9879]");
        System.out.println("  \uff08\u9ed8\u8ba4\u542f\u52a8\u56fe\u5f62\u754c\u9762\uff1b\u52a0 --cli \u8d70\u547d\u4ee4\u884c\u7248\u672c\uff09");
        System.out.println("  --cli                    \u547d\u4ee4\u884c\u4ea4\u4e92\u6a21\u5f0f");
        System.out.println("  --seed N                 \u968f\u673a\u79cd\u5b50\uff08\u540c\u79cd\u5b50\u5b8c\u5168\u53ef\u590d\u73b0\uff09");
        System.out.println("  --sim N                  \u65e0\u5934\u6a21\u62df\uff1a\u6bcf\u4e2a\u89d2\u8272\u8dd1 N \u5c40\uff0c\u6253\u5370\u80dc\u7387\u8868");
        System.out.println("  --auto                   \u547d\u4ee4\u884c\u6a21\u5f0f\u4e0b\uff1a\u5f03\u724c\u4ea4\u7ed9 AI \u81ea\u52a8\u9009");
        System.out.println("  --bucket N               \u6743\u91cd\u6876\u5bb9\u91cf\uff08v3 \u9ed8\u8ba4 100\uff0cv2 \u9ed8\u8ba4 20\uff09");
        System.out.println("  --maxrun N               \u6876\u5185\u6700\u591a\u8fde\u7eed\u51e0\u5f20\u540c\u540d\uff08\u9ed8\u8ba4 2\uff09");
        System.out.println("  --poison-round           \u4e2d\u6bd2\u4f24\u5bb3\u6539\u7528\u56db\u820d\u4e94\u5165\uff08\u9ed8\u8ba4\u5411\u4e0b\u53d6\u6574\uff09");
        System.out.println("  --ruleset N              \u89c4\u5219\u7248\u672c\uff1a2 = \u65e7\u7248\uff0c3 = \u65b0\u7248\uff08\u9ed8\u8ba4 3\uff09");
        System.out.println("  --v2 / --v3              \u7b49\u4ef7\u4e8e --ruleset 2 / 3");
        System.out.println("  --poison A B             \u4e2d\u6bd2\u516c\u5f0f\u6539\u4e3a A% + B%\u00d7\u5c42\u6570\uff08v3 = 2 2\uff09");
        System.out.println("  --weaken N               \u865a\u5f31\u964d\u4f4e N% \u653b\u51fb\u4f24\u5bb3\uff08\u9ed8\u8ba4 25\uff09");
        System.out.println("  --no-weaken-decay        \u865a\u5f31\u6301\u7eed\u65f6\u95f4\u4e0d\u518d\u6bcf\u56de\u5408\u51cf1\uff08\u5bf9\u7167\u5b9e\u9a8c\u7528\uff09");
        System.out.println("  --fps N                  \u754c\u9762\u52a8\u753b\u76ee\u6807\u5e27\u7387\uff08\u9ed8\u8ba4 120\uff1b\u52a8\u753b\u65f6\u957f\u4e0d\u968f\u5e27\u7387\u53d8\u5316\uff09");
        System.out.println("  --anim-wait N            \u81ea\u5df1\u51fa\u724c\u540e\u5f15\u64ce\u6700\u591a\u7b49\u52a8\u753b\u591a\u5c11\u6beb\u79d2\uff08\u9ed8\u8ba4 600\uff0c0 = \u5b8c\u5168\u4e0d\u7b49\uff09");
        System.out.println("  --mute                   \u5173\u6389\u97f3\u6548\u542f\u52a8\uff08\u7b49\u4ef7\u4e8e --no-sound\uff0c\u754c\u9762\u91cc\u4e5f\u80fd\u5207\uff09");
        System.out.println("  --sound                  \u547d\u4ee4\u884c\u6a21\u5f0f\u4e5f\u5f00\u97f3\u6548\uff08\u56fe\u5f62\u754c\u9762\u672c\u6765\u5c31\u9ed8\u8ba4\u5f00\uff09");
        System.out.println("  --save \u8def\u5f84              \u6307\u5b9a\u5b58\u6863\u6587\u4ef6\uff08\u9ed8\u8ba4\u662f\u8fd0\u884c\u76ee\u5f55\u4e0b\u7684 save.txt\uff09");
    }

    private static void playInteractive(long l) {
        Object object;
        int n;
        Random random = new Random(l);
        Scanner scanner = new Scanner(System.in, "UTF-8");
        ConsoleLog consoleLog = new ConsoleLog(System.out);
        ConsoleUi consoleUi = new ConsoleUi(scanner, System.out);
        System.out.println("=====================================================");
        System.out.println("  \u7c7b\u6740\u622e\u5c16\u5854 \u00b7 \u6743\u91cd\u6876\u62bd\u724c\u5bf9\u6218    \uff08\u968f\u673a\u79cd\u5b50 " + l + "\uff09");
        System.out.println("=====================================================");
        System.out.println("\u9009\u62e9\u89d2\u8272\uff1a");
        HeroKind[] heroKindArray = HeroKind.values();
        for (n = 0; n < heroKindArray.length; ++n) {
            object = heroKindArray[n].create(new Random(1L));
            System.out.println("  " + (n + 1) + ") " + HeroKindLabels.pad(heroKindArray[n].cn, 4) + "\u751f\u547d " + ((Hero)object).maxHp + "   " + ((Hero)object).passiveText());
        }
        System.out.println("-----------------------------------------------------");
        n = 1;
        while (true) {
            System.out.print("\u8f93\u5165 1~" + heroKindArray.length + "> ");
            object = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            try {
                n = Integer.parseInt((String)object);
                if (n >= 1 && n <= heroKindArray.length) {
                    break;
                }
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
            System.out.println("\u8f93\u5165\u65e0\u6548\u3002");
        }
        object = heroKindArray[n - 1].create(random);
        consoleLog.info("");
        consoleLog.info("\u4f60\u9009\u62e9\u4e86 " + ((Hero)object).name + "\uff08\u751f\u547d " + ((Hero)object).hp + "/" + ((Hero)object).maxHp + "\uff09");
        consoleLog.info("\u7279\u6027\uff1a" + ((Hero)object).passiveText());
        if (((Hero)object).hasActiveSkill()) {
            consoleLog.info("\u4e3b\u52a8\u6280\u80fd\u3010" + ((Hero)object).skillName() + "\u3011\uff1a" + ((Hero)object).skillHint() + "\uff08\u6218\u6597\u4e2d\u6309 s \u4f7f\u7528\uff09");
        }
        consoleLog.info("\u521d\u59cb\u724c\u6c60\uff1a" + ((Hero)object).deck.render());
        List<Upgrade> list = Main.upgradePoolFor((Hero)object);
        for (int i = 1; i <= Enemies.stageCount(); ++i) {
            consoleLog.info("");
            consoleLog.info("################## \u7b2c " + i + " \u5173\uff1a" + Enemies.stageName(i) + " ##################");
            Enemy enemy = Enemies.forStage(i, random);
            Battle battle = new Battle((Hero)object, enemy, random, consoleUi, consoleLog);
            boolean bl = battle.run();
            if (!bl) {
                consoleLog.info("");
                consoleLog.info("=====================================================");
                consoleLog.info("  \u4f60\u5728\u7b2c " + i + " \u5173\u5012\u4e0b\u4e86\u3002\u79cd\u5b50 " + l);
                consoleLog.info("=====================================================");
                return;
            }
            if (i < Enemies.stageCount()) {
                int n2 = Enemies.stageClearHeal(i);
                int n3 = ((Hero)object).hp;
                ((Actor)object).heal(n2);
                consoleLog.info("\u8fc7\u5173\uff0c\u56de\u590d " + (((Hero)object).hp - n3) + " \u70b9\u751f\u547d \u2192 " + ((Hero)object).hp + "/" + ((Hero)object).maxHp);
            }
            if (i % 2 != 0 || i >= Enemies.stageCount()) continue;
            Main.offerUpgrade((Hero)object, list, scanner, random, consoleLog);
        }
        consoleLog.info("");
        consoleLog.info("=====================================================");
        consoleLog.info("  \u5168\u90e8\u901a\u5173\uff01\u5269\u4f59\u751f\u547d " + ((Hero)object).hp + "/" + ((Hero)object).maxHp + "\uff0c\u79cd\u5b50 " + l);
        consoleLog.info("=====================================================");
    }

    private static void offerUpgrade(Hero hero, List<Upgrade> list, Scanner scanner, Random random, Log log) {
        Object object;
        int n;
        ArrayList<Upgrade> arrayList = new ArrayList<Upgrade>(list);
        Collections.shuffle(arrayList, random);
        ArrayList<Upgrade> arrayList2 = new ArrayList<Upgrade>();
        for (n = 0; n < 3 && n < arrayList.size(); ++n) {
            arrayList2.add((Upgrade)arrayList.get(n));
        }
        log.info("");
        log.info("------ \u5c40\u5916\u589e\u76ca\uff1a\u4e09\u9009\u4e00 ------");
        for (n = 0; n < arrayList2.size(); ++n) {
            log.info("  " + (n + 1) + ") " + ((Upgrade)arrayList2.get(n)).text());
        }
        n = 1;
        while (true) {
            System.out.print("\u8f93\u5165 1~" + arrayList2.size() + "> ");
            object = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            try {
                n = Integer.parseInt((String)object);
                if (n >= 1 && n <= arrayList2.size()) {
                    break;
                }
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
            System.out.println("\u8f93\u5165\u65e0\u6548\u3002");
        }
        object = (Upgrade)arrayList2.get(n - 1);
        ((Upgrade)object).apply(hero);
        list.remove(object);
        log.info("\u83b7\u5f97\u589e\u76ca " + ((Upgrade)object).text());
    }

    static List<Upgrade> upgradePool() {
        ArrayList<Upgrade> arrayList = new ArrayList<Upgrade>();
        if (Settings.ruleset >= 3) {
            arrayList.add(new Upgrade("\u6dec\u6bd2", "\u7cbe\u81f4\u94f6\u6c34\u6539\u4e3a +4 \u5c42\u4e2d\u6bd2", hero -> hero.deck.replace("\u7cbe\u81f4\u94f6\u6c34", Card.of("\u7cbe\u81f4\u94f6\u6c34", CardType.FUNCTION, 0, 4, 0, 0, 0, false, 0, Special.NONE))));
            arrayList.add(new Upgrade("\u94c1\u8840", "\u524d\u523a\u4f24\u5bb3 5 \u2192 8", hero -> hero.deck.replace("\u524d\u523a", Card.of("\u524d\u523a", CardType.ATTACK, 8, 0, 0, 0, 0, false, 0, Special.NONE))));
            arrayList.add(new Upgrade("\u6269\u5bb9", "\u6700\u5927\u751f\u547d +12 \u5e76\u7acb\u5373\u56de\u590d 12 \u70b9", hero -> {
                hero.maxHp += 12;
                hero.heal(12);
            }));
            arrayList.add(new Upgrade("\u5de7\u624b", "\u624b\u724c\u4e0a\u9650 +2 \u5f20", true, hero -> hero.handLimitBonus += 2));
            arrayList.add(new Upgrade("\u575a\u97e7", "\u6bcf\u573a\u6218\u6597\u5f00\u5c40\u989d\u5916 5 \u70b9\u683c\u6321", hero -> hero.blockPerBattle += 5));
            arrayList.add(new Upgrade("\u836f\u7bb1", "\u6bcf\u573a\u6218\u6597\u5f00\u59cb\u65f6\u56de\u590d 8 \u70b9\u751f\u547d", hero -> hero.battleStartHeal += 8));
            arrayList.add(new Upgrade("\u7cbe\u70bc", "\u524d\u523a\u6743\u91cd +8\u3001\u95ea\u51fb\u6743\u91cd +4\uff08\u66f4\u5bb9\u6613\u62bd\u5230\u653b\u51fb\uff09", hero -> {
                hero.deck.bumpWeight("\u524d\u523a", 8);
                hero.deck.bumpWeight("\u95ea\u51fb", 4);
            }));
            arrayList.add(new Upgrade("\u7a33\u6b65", "\u529f\u80fd\u69fd\u4e0a\u9650 +1", hero -> ++hero.functionCap));
            arrayList.add(new Upgrade("\u719f\u8651", "\u5f00\u5c40\u624b\u724c +1 \u5f20", hero -> ++hero.startingHand));
            arrayList.add(new Upgrade("\u6301\u5bb6", "\u624b\u724c\u4e0a\u9650 +1 \u5f20", true, hero -> ++hero.handLimitBonus));
            return arrayList;
        }
        arrayList.add(new Upgrade("\u6dec\u6bd2", "\u6d82\u6bd2\u6539\u4e3a +3 \u5c42\u4e2d\u6bd2", hero -> hero.deck.replace("\u6d82\u6bd2", Card.poison("\u6d82\u6bd2", 3))));
        arrayList.add(new Upgrade("\u94c1\u8840", "\u6325\u51fb\u4f24\u5bb3 8 \u2192 10", hero -> hero.deck.replace("\u6325\u51fb", Card.attack("\u6325\u51fb", 10))));
        arrayList.add(new Upgrade("\u6269\u5bb9", "\u6700\u5927\u751f\u547d +12 \u5e76\u7acb\u5373\u56de\u590d 12 \u70b9", hero -> {
            hero.maxHp += 12;
            hero.heal(12);
        }));
        arrayList.add(new Upgrade("\u5de7\u624b", "\u624b\u724c\u4e0a\u9650 +2 \u5f20", true, hero -> hero.handLimitBonus += 2));
        arrayList.add(new Upgrade("\u575a\u97e7", "\u6bcf\u573a\u6218\u6597\u5f00\u5c40\u989d\u5916 5 \u70b9\u683c\u6321", hero -> hero.blockPerBattle += 5));
        arrayList.add(new Upgrade("\u836f\u7bb1", "\u6bcf\u573a\u6218\u6597\u5f00\u59cb\u65f6\u56de\u590d 8 \u70b9\u751f\u547d", hero -> hero.battleStartHeal += 8));
        arrayList.add(new Upgrade("\u7cbe\u70bc", "\u6325\u51fb\u7684\u6743\u91cd +10\uff08\u66f4\u5bb9\u6613\u62bd\u5230\u653b\u51fb\uff09", hero -> hero.deck.bumpWeight("\u6325\u51fb", 10)));
        arrayList.add(new Upgrade("\u7a33\u6b65", "\u529f\u80fd\u69fd\u4e0a\u9650 +1", hero -> ++hero.functionCap));
        arrayList.add(new Upgrade("\u719f\u8651", "\u5f00\u5c40\u624b\u724c +1 \u5f20", hero -> ++hero.startingHand));
        arrayList.add(new Upgrade("\u6301\u5bb6", "\u624b\u724c\u4e0a\u9650 +1 \u5f20", true, hero -> ++hero.handLimitBonus));
        return arrayList;
    }

    static List<Upgrade> upgradePoolFor(Hero hero) {
        return Main.upgradePool();
    }

    private static void runSim(int n, long l) {
        int n2;
        int n3;
        SilentLog silentLog = new SilentLog();
        System.out.println("\u65e0\u5934\u6a21\u62df\uff1a\u6bcf\u4e2a\u89d2\u8272 " + n + " \u5c40\u5b8c\u6574\u6d41\u7a0b\uff08" + Enemies.stageCount() + " \u5173\uff09\uff0c\u73a9\u5bb6\u7531 AI \u4ee3\u6253\uff08\u653b\u51fb\u6b32\u671b 0.85\uff09\u3002");
        System.out.println("\u6876\u5bb9\u91cf " + Settings.bucketSize + "\uff0c\u6700\u5927\u8fde\u7eed\u540c\u540d " + Settings.maxRun + "\uff0c\u4e2d\u6bd2\u53d6\u6574 " + (Settings.poisonFloor ? "\u5411\u4e0b" : "\u56db\u820d\u4e94\u5165"));
        System.out.println();
        System.out.printf("%-6s %-9s %-11s %-13s %-13s%n", "\u89d2\u8272", "\u901a\u5173\u7387", "\u5e73\u5747\u5230\u8fbe\u5173", "\u5e73\u5747\u6bcf\u573a\u56de\u5408", "\u5e73\u5747\u5269\u4f59\u751f\u547d");
        System.out.println("------------------------------------------------------------------");
        int n4 = Enemies.stageCount();
        int[] nArray = new int[n4 + 1];
        int[] nArray2 = new int[n4 + 1];
        long[] lArray = new long[n4 + 1];
        HeroKind[] heroKindArray = HeroKind.values();
        int[][] nArray3 = new int[heroKindArray.length][n4 + 1];
        int[][] nArray4 = new int[heroKindArray.length][n4 + 1];
        HeroKind[] heroKindArray2 = HeroKind.values();
        int n5 = heroKindArray2.length;
        for (n3 = 0; n3 < n5; ++n3) {
            HeroKind heroKind = heroKindArray2[n3];
            int n6 = 0;
            int n7 = 0;
            long l2 = 0L;
            long l3 = 0L;
            int n8 = 0;
            for (int i = 0; i < n; ++i) {
                Random random = new Random(l + (long)i * 7919L + (long)heroKind.ordinal() * 104729L);
                Hero hero = heroKind.create(random);
                List<Upgrade> list = Main.upgradePool();
                boolean bl = true;
                int n9 = 0;
                for (int j = 1; j <= n4 && bl; ++j) {
                    Enemy enemy = Enemies.forStage(j, random);
                    Battle battle = new Battle(hero, enemy, random, new AiPlayer(random, 0.85), silentLog);
                    int n10 = j;
                    nArray[n10] = nArray[n10] + 1;
                    int[] nArray5 = nArray3[heroKind.ordinal()];
                    int n11 = j;
                    nArray5[n11] = nArray5[n11] + 1;
                    bl = battle.run();
                    l2 += (long)battle.heroTurns;
                    ++l3;
                    if (!bl) continue;
                    int n12 = j;
                    nArray2[n12] = nArray2[n12] + 1;
                    int[] nArray6 = nArray4[heroKind.ordinal()];
                    int n13 = j;
                    nArray6[n13] = nArray6[n13] + 1;
                    int n14 = j;
                    lArray[n14] = lArray[n14] + (long)hero.hp;
                    n9 = j;
                    if (j < n4) {
                        hero.heal(Enemies.stageClearHeal(j));
                    }
                    if (j % 2 != 0 || j >= n4) continue;
                    Main.autoUpgrade(hero, list, random);
                }
                if (bl) {
                    ++n6;
                    n8 += hero.hp;
                }
                n7 += n9;
            }
            System.out.printf("%-6s %-10s %-13s %-15s %-13s%n", heroKind.cn, String.format("%.1f%%", 100.0 * (double)n6 / (double)n), String.format("%.2f", (double)n7 / (double)n), String.format("%.2f", (double)l2 / (double)Math.max(1L, l3)), n6 == 0 ? "\u2014" : String.format("%.1f", (double)n8 / (double)n6));
        }
        System.out.println("------------------------------------------------------------------");
        System.out.println();
        System.out.println("\u9010\u5173\u901a\u8fc7\u7387\uff08\u884c = \u89d2\u8272\uff0c\u5217 = \u5173\u5361\uff1b\u5361\u5728\u54ea\u4e00\u5173\u770b\u8fd9\u91cc\uff09\uff1a");
        System.out.printf("%-8s", "\u89d2\u8272");
        for (n2 = 1; n2 <= n4; ++n2) {
            System.out.printf("%-9s", "\u7b2c" + n2 + "\u5173");
        }
        System.out.println();
        for (n2 = 0; n2 < heroKindArray.length; ++n2) {
            System.out.printf("%-8s", heroKindArray[n2].cn);
            for (n5 = 1; n5 <= n4; ++n5) {
                n3 = nArray3[n2][n5];
                System.out.printf("%-9s", n3 == 0 ? "\u2014" : String.format("%.0f%%", 100.0 * (double)nArray4[n2][n5] / (double)n3));
            }
            System.out.println();
        }
        System.out.println();
        System.out.println("\u9010\u5173\u660e\u7ec6\uff08\u5168\u89d2\u8272\u5408\u8ba1\uff09\uff1a");
        System.out.printf("%-10s %-10s %-14s %-18s%n", "\u5173\u5361", "\u8fdb\u5165\u573a\u6b21", "\u901a\u5173\u7387", "\u8fc7\u5173\u65f6\u5e73\u5747\u5269\u4f59\u751f\u547d");
        for (n2 = 1; n2 <= n4; ++n2) {
            n5 = nArray[n2];
            n3 = nArray2[n2];
            System.out.printf("%-11s %-12d %-16s %-18s%n", "\u7b2c " + n2 + " \u5173", n5, n5 == 0 ? "\u2014" : String.format("%.1f%%", 100.0 * (double)n3 / (double)n5), n3 == 0 ? "\u2014" : String.format("%.1f", (double)lArray[n2] / (double)n3));
        }
        System.out.println();
        System.out.println("\uff08\u5e73\u5747\u6bcf\u573a\u56de\u5408\u6570\u660e\u663e\u504f\u5927\u7684\u89d2\u8272 = \u6253\u4e0d\u52a8\uff1b\u660e\u663e\u504f\u5c0f = \u8981\u4e48\u5f88\u8106\u8981\u4e48\u5f88\u5f3a\uff09");
    }

    private static void autoUpgrade(Hero hero, List<Upgrade> list, Random random) {
        if (list.isEmpty()) {
            return;
        }
        Upgrade upgrade = list.get(random.nextInt(list.size()));
        upgrade.apply(hero);
        list.remove(upgrade);
    }

    private static void runProbe(int n, long l) {
        Random random = new Random(l);
        HeroKind[] heroKindArray = HeroKind.values();
        HeroKind heroKind = heroKindArray[Math.floorMod(n, heroKindArray.length)];
        Hero hero = heroKind.create(random);
        ConsoleLog consoleLog = new ConsoleLog(System.out);
        System.out.println("== \u63a2\u9488\uff1a" + heroKind.cn + "\uff08\u751f\u547d " + hero.maxHp + "\uff09seed=" + l + " ==");
        System.out.println("\u7279\u6027\uff1a" + hero.passiveText());
        for (int i = 1; i <= Enemies.stageCount(); ++i) {
            Enemy enemy = Enemies.forStage(i, random);
            Battle battle = new Battle(hero, enemy, random, new AiPlayer(random, 0.85), consoleLog);
            boolean bl = battle.run();
            System.out.println(">>> \u7b2c " + i + " \u5173 " + (bl ? "\u80dc\u5229" : "\u5931\u8d25") + "\uff0c\u5269\u4f59\u751f\u547d " + hero.hp + "/" + hero.maxHp + "\uff0c\u56de\u5408 " + battle.heroTurns);
            if (!bl) {
                return;
            }
            hero.heal(Enemies.stageClearHeal(i));
        }
        System.out.println(">>> \u901a\u5173\uff01");
    }
}

