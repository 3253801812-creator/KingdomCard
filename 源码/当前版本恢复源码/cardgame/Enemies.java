/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.CardBook;
import cardgame.DeckSpec;
import cardgame.Enemy;
import cardgame.EnemySkill;
import cardgame.FirstActEnemies;
import cardgame.Intent;
import cardgame.StatusType;
import java.util.Arrays;
import java.util.Random;

final class Enemies {
    private Enemies() {
    }

    static Enemy forStage(int n, Random random) {
        switch (n) {
            case 1: {
                DeckSpec deckSpec = new DeckSpec();
                deckSpec.add(CardBook.byId("001"), 34);
                deckSpec.add(CardBook.byId("012"), 18);
                deckSpec.add(CardBook.byId("013"), 15);
                deckSpec.add(CardBook.byId("002"), 10);
                deckSpec.add(CardBook.byId("022"), 13);
                deckSpec.add(CardBook.byId("006"), 10);
                return new Enemy("\u6e38\u8361\u8005", 54, 0.5, deckSpec, null, Arrays.asList(Intent.attack(7), Intent.attack(7), Intent.weaken(1), Intent.attack(8)), random);
            }
            case 2: {
                DeckSpec deckSpec = new DeckSpec();
                deckSpec.add(CardBook.byId("001"), 30);
                deckSpec.add(CardBook.byId("013"), 18);
                deckSpec.add(CardBook.byId("012"), 15);
                deckSpec.add(CardBook.byId("003"), 6);
                deckSpec.add(CardBook.byId("002"), 6);
                deckSpec.add(CardBook.byId("008"), 10);
                deckSpec.add(CardBook.byId("022"), 10);
                deckSpec.add(CardBook.byId("006"), 5);
                return new Enemy("\u62fe\u8352\u8005", 66, 0.55, deckSpec, null, Arrays.asList(Intent.attack(8), Intent.poison(2), Intent.attack(8), Intent.weaken(2)), random);
            }
            case 3: {
                DeckSpec deckSpec = new DeckSpec();
                deckSpec.add(CardBook.byId("001"), 35);
                deckSpec.add(CardBook.byId("012"), 15);
                deckSpec.add(CardBook.byId("013"), 15);
                deckSpec.add(CardBook.byId("008"), 15);
                deckSpec.add(CardBook.byId("022"), 10);
                deckSpec.add(CardBook.byId("006"), 10);
                EnemySkill enemySkill = new EnemySkill("\u6bd2\u7259"){

                    @Override
                    boolean willTrigger(Enemy enemy, int n) {
                        return n % 3 == 0;
                    }

                    @Override
                    void apply(Battle battle, Enemy enemy) {
                        Actor actor = battle.other(enemy);
                        actor.addStatus(StatusType.POISON, 2);
                        battle.log.info("  \u2605 " + enemy.name + " \u89e6\u53d1\u3010\u6bd2\u7259\u3011\uff1a\u65e0\u89c6\u69fd\u4f4d\u989d\u5916\u65bd\u52a0 2 \u5c42\u4e2d\u6bd2");
                    }
                };
                return new Enemy("\u6bd2\u86db", 64, 0.45, deckSpec, enemySkill, Arrays.asList(Intent.attack(8), Intent.poison(2), Intent.attack(8), Intent.weaken(2)), random);
            }
            case 4: {
                DeckSpec deckSpec = new DeckSpec();
                deckSpec.add(CardBook.byId("001"), 35);
                deckSpec.add(CardBook.byId("020"), 8);
                deckSpec.add(CardBook.byId("013"), 15);
                deckSpec.add(CardBook.byId("006"), 12);
                deckSpec.add(CardBook.byId("008"), 15);
                deckSpec.add(CardBook.byId("022"), 15);
                EnemySkill enemySkill = new EnemySkill("\u94c1\u58c1"){

                    @Override
                    boolean willTrigger(Enemy enemy, int n) {
                        return n % 3 == 0;
                    }

                    @Override
                    void apply(Battle battle, Enemy enemy) {
                        enemy.blockPoints += 5;
                        battle.log.info("  \u2605 " + enemy.name + " \u89e6\u53d1\u3010\u94c1\u58c1\u3011\uff1a\u83b7\u5f97 5 \u70b9\u683c\u6321");
                    }
                };
                return new Enemy("\u94c1\u536b", 82, 0.5, deckSpec, enemySkill, Arrays.asList(Intent.attack(10), Intent.weaken(2), Intent.block(5), Intent.attack(11)), random);
            }
            case 5: {
                DeckSpec deckSpec = new DeckSpec();
                deckSpec.add(CardBook.byId("001"), 30);
                deckSpec.add(CardBook.byId("020"), 12);
                deckSpec.add(CardBook.byId("012"), 15);
                deckSpec.add(CardBook.byId("013"), 15);
                deckSpec.add(CardBook.byId("008"), 13);
                deckSpec.add(CardBook.byId("022"), 15);
                EnemySkill enemySkill = new EnemySkill("\u6df1\u6e0a\u5f62\u6001"){

                    @Override
                    int upcomingAttackBonus(Enemy enemy, int n) {
                        return this.willTrigger(enemy, n) ? 2 : 0;
                    }

                    @Override
                    boolean willTrigger(Enemy enemy, int n) {
                        return enemy.hp <= enemy.maxHp / 2 && enemy.aggression < 0.8;
                    }

                    @Override
                    void apply(Battle battle, Enemy enemy) {
                        enemy.aggression = 0.8;
                        enemy.flatDamageBonus += 2;
                        battle.log.info("  \u2605 " + enemy.name + " \u8fdb\u5165\u4e8c\u9636\u6bb5\uff1a\u4f24\u5bb3 +2");
                    }
                };
                return new Enemy("\u6df1\u6e0a\u4e4b\u4e3b", 80, 0.65, deckSpec, enemySkill, Arrays.asList(Intent.attack(9), Intent.poison(2), Intent.attack(9), Intent.weaken(2), Intent.attack(11)), random);
            }
        }
        throw new IllegalArgumentException("\u6ca1\u6709\u7b2c " + n + " \u5173");
    }

    static Enemy forMapNode(int n, boolean bl, boolean bl2, Random random) {
        String string = FirstActEnemies.pick(random.nextLong(), n, n, bl, bl2, "");
        return FirstActEnemies.create(string, random);
    }

    static Enemy forMapBoss(Random random) {
        return Enemies.forStage(5, random);
    }

    static int stageCount() {
        return 5;
    }

    static boolean isElite(int n) {
        return n == 4;
    }

    static int stageClearHeal(int n) {
        return Enemies.isElite(n) ? 15 : 10;
    }

    static String stageName(int n) {
        switch (n) {
            case 1: {
                return "\u6e38\u8361\u8005";
            }
            case 2: {
                return "\u62fe\u8352\u8005";
            }
            case 3: {
                return "\u6bd2\u86db";
            }
            case 4: {
                return "\u94c1\u536b\uff08\u7cbe\u82f1\uff09";
            }
            case 5: {
                return "\u6df1\u6e0a\u4e4b\u4e3b\uff08BOSS\uff09";
            }
        }
        return "?";
    }
}

