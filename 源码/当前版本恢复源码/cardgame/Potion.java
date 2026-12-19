/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class Potion {
    final String id;
    final String name;
    final String desc;
    final Kind kind;
    final int amount;
    final int priceMin;
    final int priceMax;

    Potion(String string, String string2, String string3, Kind kind, int n, int n2, int n3) {
        this.id = string;
        this.name = string2;
        this.desc = string3;
        this.kind = kind;
        this.amount = n;
        this.priceMin = n2;
        this.priceMax = n3;
    }

    public String toString() {
        return this.name;
    }

    static enum Kind {
        HEAL,
        BLOCK,
        DRAW,
        POISON,
        STRENGTH,
        WEAK,
        VULNERABLE,
        CLEANSE,
        TACTICS,
        CHARGE,
        RESERVE,
        FIRE,
        REGENERATION,
        FOCUS,
        ACID,
        IRONSKIN,
        DRAIN;

    }
}

