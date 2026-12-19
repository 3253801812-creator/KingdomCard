/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Battle;
import cardgame.Enemy;

abstract class EnemySkill {
    final String name;

    EnemySkill(String string) {
        this.name = string;
    }

    abstract boolean willTrigger(Enemy var1, int var2);

    abstract void apply(Battle var1, Enemy var2);

    int upcomingAttackBonus(Enemy enemy, int n) {
        return 0;
    }

    void onTurnStart(Battle battle, Enemy enemy) {
        if (this.willTrigger(enemy, enemy.turnsTaken)) {
            this.apply(battle, enemy);
        }
    }
}

