/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Enemies;
import cardgame.Enemy;
import cardgame.FirstActEnemies;
import cardgame.RouteStep;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class RunMap {
    static final int NODE_COUNT = 12;
    private static final double BASE_SPECIAL = 0.05;
    private static final double ELITE_CHANCE = 0.2;
    private final Random rnd;
    private final long encounterSeed;
    private String lastNormalEnemy = "";
    private String lastEliteEnemy = "";
    private final List<Choice> choices = new ArrayList<Choice>();
    private final List<RouteStep> route = new ArrayList<RouteStep>();
    private int index = 0;
    private int monstersEncountered = 0;
    private double campfireChestChance = 0.05;
    private double shopChance = 0.05;
    private double eventChance = 0.05;
    private int gold = 99;

    RunMap(Random random) {
        this(random, 0L);
    }

    RunMap(Random random, long l) {
        this.rnd = random;
        this.encounterSeed = l;
    }

    String lastNormalEnemy() {
        return this.lastNormalEnemy;
    }

    long encounterSeed() {
        return this.encounterSeed;
    }

    String lastEliteEnemy() {
        return this.lastEliteEnemy;
    }

    void restoreEnemies(String string, String string2) {
        this.lastNormalEnemy = FirstActEnemies.NORMAL.contains(string) ? string : "";
        this.lastEliteEnemy = FirstActEnemies.ELITE.contains(string2) ? string2 : "";
    }

    Enemy enemyFor(Choice choice) {
        if (choice.type == NodeType.BOSS) {
            return Enemies.forMapBoss(this.rnd);
        }
        if (!choice.type.isBattle()) {
            throw new IllegalArgumentException("\u5f53\u524d\u4e0d\u662f\u6218\u6597\u8282\u70b9");
        }
        boolean bl = choice.type == NodeType.ELITE;
        String string = FirstActEnemies.pick(this.encounterSeed, this.index, this.monstersEncountered, choice.strong, bl, bl ? this.lastEliteEnemy : this.lastNormalEnemy);
        if (bl) {
            this.lastEliteEnemy = string;
        } else {
            this.lastNormalEnemy = string;
        }
        return FirstActEnemies.create(string, this.rnd);
    }

    int index() {
        return this.index;
    }

    synchronized List<RouteStep> routeHistory() {
        return new ArrayList<RouteStep>(this.route);
    }

    synchronized void restoreRoute(List<RouteStep> list) {
        this.route.clear();
        int n = 0;
        for (RouteStep routeStep : list) {
            if (routeStep == null || routeStep.number <= n || routeStep.number > this.index) continue;
            this.route.add(routeStep);
            n = routeStep.number;
        }
    }

    private synchronized void recordRoute(Choice choice) {
        ArrayList<NodeType> arrayList = new ArrayList<NodeType>();
        int n = this.choices.indexOf(choice);
        if (n >= 0) {
            for (Choice choice2 : this.choices) {
                arrayList.add(choice2.type);
            }
        } else {
            arrayList.add(choice.type);
            n = 0;
        }
        this.route.add(new RouteStep(this.index + 1, arrayList, n));
    }

    int nodeNumber() {
        return Math.min(this.index + 1, 12);
    }

    boolean finished() {
        return this.index >= 12;
    }

    int gold() {
        return this.gold;
    }

    void addGold(int n) {
        if (n > 0) {
            this.gold += n;
        }
    }

    boolean spendGold(int n) {
        if (n <= 0 || this.gold < n) {
            return false;
        }
        this.gold -= n;
        return true;
    }

    int monstersEncountered() {
        return this.monstersEncountered;
    }

    double campfireChestChance() {
        return this.campfireChestChance;
    }

    double shopChance() {
        return this.shopChance;
    }

    double eventChance() {
        return this.eventChance;
    }

    void restore(int n, int n2, int n3, double d, double d2, double d3) {
        this.index = Math.max(0, Math.min(n, 12));
        this.gold = Math.max(0, n2);
        this.monstersEncountered = Math.max(0, n3);
        this.campfireChestChance = d <= 0.0 ? 0.05 : d;
        this.shopChance = d2 <= 0.0 ? 0.05 : d2;
        this.eventChance = d3 <= 0.0 ? 0.05 : d3;
    }

    List<Choice> choices() {
        this.choices.clear();
        if (this.finished()) {
            return this.choices;
        }
        if (this.index == 11) {
            this.choices.add(new Choice(NodeType.BOSS, true, 0));
            return this.choices;
        }
        List<NodeType> list = this.rollSpecials();
        if (list.isEmpty()) {
            this.choices.add(this.rollMonster());
            this.choices.add(this.rollMonster());
        } else {
            this.choices.add(new Choice(list.get(0), false, 0));
            if (list.size() > 1) {
                this.choices.add(new Choice(list.get(1), false, 0));
            } else {
                this.choices.add(this.rollMonster());
            }
        }
        return this.choices;
    }

    private List<NodeType> rollSpecials() {
        ArrayList<NodeType> arrayList = new ArrayList<NodeType>();
        if (this.rnd.nextDouble() < this.campfireChestChance) {
            this.campfireChestChance = 0.05;
            arrayList.add(this.rnd.nextBoolean() ? NodeType.CAMPFIRE : NodeType.CHEST);
        } else {
            this.campfireChestChance = Math.min(1.0, this.campfireChestChance * 2.0);
        }
        if (this.rnd.nextDouble() < this.shopChance) {
            this.shopChance = 0.05;
            arrayList.add(NodeType.SHOP);
        } else {
            this.shopChance = Math.min(1.0, this.shopChance * 2.0);
        }
        if (this.rnd.nextDouble() < this.eventChance) {
            this.eventChance = 0.05;
            arrayList.add(NodeType.EVENT);
        } else {
            this.eventChance = Math.min(1.0, this.eventChance * 2.0);
        }
        return arrayList;
    }

    private Choice rollMonster() {
        boolean bl = this.monstersEncountered >= 3;
        boolean bl2 = bl && this.rnd.nextDouble() < 0.2;
        int n = bl2 ? 30 + this.rnd.nextInt(6) : 15 + this.rnd.nextInt(4);
        return new Choice(bl2 ? NodeType.ELITE : NodeType.NORMAL, bl, n);
    }

    synchronized Result enter(Choice choice) {
        if (choice == null || this.finished()) {
            return new Result(choice, "\u6ca1\u6709\u53ef\u8fdb\u5165\u7684\u8282\u70b9");
        }
        this.recordRoute(choice);
        ++this.index;
        if (choice.type == NodeType.NORMAL || choice.type == NodeType.ELITE) {
            ++this.monstersEncountered;
            return new Result(choice, "\u6218\u6597\u80dc\u5229\u540e\u53ef\u9886\u53d6 " + choice.gold + " \u91d1\u5e01");
        }
        if (choice.type == NodeType.BOSS) {
            return new Result(choice, "BOSS \u6218");
        }
        if (choice.type == NodeType.CAMPFIRE) {
            return new Result(choice, "\u706b\u5806\uff1a\u56de\u8840\u6216\u5347\u7ea7\u5361\u724c");
        }
        if (choice.type == NodeType.CHEST) {
            return new Result(choice, "\u6253\u5f00\u5b9d\u7bb1");
        }
        if (choice.type == NodeType.SHOP) {
            return new Result(choice, "\u8fdb\u5165\u5546\u5e97\uff08\u5f53\u524d\u91d1\u5e01 " + this.gold + "\uff09");
        }
        return new Result(choice, "\u968f\u673a\u4e8b\u4ef6");
    }

    void grantBattleReward(Choice choice) {
        if (choice != null && (choice.type == NodeType.NORMAL || choice.type == NodeType.ELITE)) {
            this.gold += choice.gold;
        }
    }

    static String describe(Choice choice) {
        if (choice == null) {
            return "";
        }
        switch (choice.type.ordinal()) {
            case 0: {
                return "\u666e\u901a\u6218\u6597\n\u80dc\u5229\u540e\u83b7\u5f97\u91d1\u5e01\uff0c\u5e76\u4ece\u4e09\u5f20\u724c\u4e2d\u9009\u4e00\u5f20";
            }
            case 1: {
                return "\u7cbe\u82f1\u6218\u6597\n\u80dc\u5229\u540e\u83b7\u5f97\u66f4\u591a\u91d1\u5e01\uff0c\u5e76\u4ece\u4e09\u5f20\u724c\u4e2d\u9009\u4e00\u5f20";
            }
            case 2: {
                return "\u4f11\u606f\u6216\u5347\u7ea7\n\u53ef\u4ee5\u56de\u590d\u751f\u547d\uff0c\u6216\u5347\u7ea7\u4e00\u5f20\u724c";
            }
            case 3: {
                return "\u6253\u5f00\u5b9d\u7bb1\n\u968f\u673a\u83b7\u5f97\u91d1\u5e01\u6216\u4e00\u5f20\u724c";
            }
            case 4: {
                return "\u5546\u5e97\n\u7528\u91d1\u5e01\u8d2d\u4e70\u5361\u724c\u3001\u836f\u6c34\uff0c\u6216\u79fb\u9664\u5361\u724c";
            }
            case 5: {
                return "\u968f\u673a\u4e8b\u4ef6\n\u5185\u5bb9\u540e\u7eed\u6269\u5145";
            }
            case 6: {
                return "\u4e00\u5c42\u6700\u7ec8 BOSS\n\u51fb\u8d25\u540e\u7ed3\u675f\u672c\u5c42";
            }
        }
        return "";
    }

    String pityText() {
        return String.format("\u706b\u5806/\u5b9d\u7bb1 %.0f%%  \u5546\u5e97 %.0f%%  \u4e8b\u4ef6 %.0f%%", this.campfireChestChance * 100.0, this.shopChance * 100.0, this.eventChance * 100.0);
    }

    static final class Choice {
        final NodeType type;
        final boolean strong;
        final int gold;

        Choice(NodeType nodeType, boolean bl, int n) {
            this.type = nodeType;
            this.strong = bl;
            this.gold = n;
        }

        boolean isBoss() {
            return this.type == NodeType.BOSS;
        }

        String shortText() {
            if (this.type == NodeType.NORMAL) {
                return this.strong ? "\u5f3a\u602a" : "\u5f31\u602a";
            }
            return this.type.cn;
        }

        public String toString() {
            return this.shortText() + (String)(this.gold > 0 ? "\uff08+" + this.gold + " \u91d1\u5e01\uff09" : "");
        }
    }

    static enum NodeType {
        NORMAL("\u5c0f\u602a"),
        ELITE("\u7cbe\u82f1\u602a"),
        CAMPFIRE("\u706b\u5806"),
        CHEST("\u5b9d\u7bb1"),
        SHOP("\u5546\u5e97"),
        EVENT("\u968f\u673a\u4e8b\u4ef6"),
        BOSS("BOSS");

        final String cn;

        private NodeType(String string2) {
            this.cn = string2;
        }

        boolean isBattle() {
            return this == NORMAL || this == ELITE || this == BOSS;
        }
    }

    static final class Result {
        final Choice choice;
        final String text;

        Result(Choice choice, String string) {
            this.choice = choice;
            this.text = string;
        }
    }
}

