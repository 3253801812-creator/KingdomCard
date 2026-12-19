/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Hero;
import java.util.function.Consumer;

final class Upgrade {
    final String name;
    final String desc;
    final boolean handLimitBased;
    private final Consumer<Hero> effect;

    Upgrade(String string, String string2, Consumer<Hero> consumer) {
        this(string, string2, false, consumer);
    }

    Upgrade(String string, String string2, boolean bl, Consumer<Hero> consumer) {
        this.name = string;
        this.desc = string2;
        this.handLimitBased = bl;
        this.effect = consumer;
    }

    void apply(Hero hero) {
        this.effect.accept(hero);
    }

    String text() {
        return "\u3010" + this.name + "\u3011" + this.desc;
    }
}

