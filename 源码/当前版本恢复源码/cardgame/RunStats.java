/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Battle;
import cardgame.Hero;

final class RunStats {
    int battles;
    int totalTurns;
    int maxHit;
    int totalDamage;

    RunStats() {
    }

    void addBattle(Battle battle) {
        ++this.battles;
        this.totalTurns += battle.heroTurns;
        this.maxHit = Math.max(this.maxHit, battle.maxHeroHit);
        this.totalDamage += battle.totalHeroDamage;
    }

    String line(Hero hero) {
        if (this.battles <= 0) {
            return "\u7edf\u8ba1\uff1a\u672c\u5c40\u8fd8\u6ca1\u6709\u6218\u6597\u8bb0\u5f55";
        }
        return "\u5171 " + this.battles + " \u6218 \u00b7 " + this.totalTurns + " \u56de\u5408 \u00b7 \u6700\u5927\u5355\u6b21\u4f24\u5bb3 " + this.maxHit + " \u00b7 \u603b\u8f93\u51fa " + this.totalDamage + " \u00b7 \u5269\u4f59\u751f\u547d " + hero.hp + "/" + hero.maxHp;
    }
}

