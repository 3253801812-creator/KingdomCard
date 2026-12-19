/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class Intent {
    final Kind kind;
    final int value;
    final int hits;
    final List<Intent> parts;
    final String name;
    final int interruptThreshold;
    final int interruptedDamage;

    Intent(Kind kind, int n) {
        this(kind, n, 1, Collections.emptyList(), "", 0, 0);
    }

    private Intent(Kind kind, int n, int n2, List<Intent> list, String string, int n3, int n4) {
        this.kind = kind;
        this.value = n;
        this.hits = n2;
        this.parts = list;
        this.name = string;
        this.interruptThreshold = n3;
        this.interruptedDamage = n4;
    }

    static Intent attack(int n) {
        return new Intent(Kind.ATTACK, n);
    }

    static Intent attack(int n, int n2) {
        if (n2 < 1) {
            throw new IllegalArgumentException("\u653b\u51fb\u6bb5\u6570\u5fc5\u987b\u5927\u4e8e\u96f6");
        }
        return new Intent(Kind.ATTACK, n, n2, Collections.emptyList(), "", 0, 0);
    }

    static Intent interruptibleAttack(String string, int n, int n2, int n3) {
        return new Intent(Kind.ATTACK, n, 1, Collections.emptyList(), string, n2, n3);
    }

    static Intent sequence(String string, Intent ... intentArray) {
        return new Intent(Kind.COMPOSITE, 0, 1, Collections.unmodifiableList(Arrays.asList((Intent[])intentArray.clone())), string, 0, 0);
    }

    static Intent rest(String string) {
        return new Intent(Kind.REST, 0, 1, Collections.emptyList(), string, 0, 0);
    }

    static Intent vulnerable(int n) {
        return new Intent(Kind.VULNERABLE, n);
    }

    static Intent cleanse() {
        return new Intent(Kind.CLEANSE, 1);
    }

    static Intent poison(int n) {
        return new Intent(Kind.POISON, n);
    }

    static Intent weaken(int n) {
        return new Intent(Kind.WEAKEN, n);
    }

    static Intent block(int n) {
        return new Intent(Kind.BLOCK, n);
    }

    static Intent heal(int n) {
        return new Intent(Kind.HEAL, n);
    }

    static Intent draw(int n) {
        return new Intent(Kind.DRAW, n);
    }

    static Intent buff(int n) {
        return new Intent(Kind.BUFF, n);
    }

    String icon() {
        switch (this.kind.ordinal()) {
            case 0: {
                return "\u2694";
            }
            case 1: {
                return "\u2620";
            }
            case 2: {
                return "\u25bc";
            }
            case 3: {
                return "\u25c6";
            }
            case 4: {
                return "\u271a";
            }
            case 5: {
                return "\uff0b";
            }
            case 6: {
                return "\u2605";
            }
            case 7: {
                return "\u25bc";
            }
            case 8: {
                return "\u271a";
            }
            case 9: {
                return "\u2026";
            }
            case 10: {
                return "\uff0b";
            }
        }
        return "\u00b7";
    }

    String shortText() {
        switch (this.kind.ordinal()) {
            case 0: {
                return "\u653b\u51fb " + this.value + (String)(this.hits > 1 ? "\u00d7" + this.hits : "");
            }
            case 1: {
                return "\u4e2d\u6bd2 " + this.value;
            }
            case 2: {
                return "\u865a\u5f31 " + this.value;
            }
            case 3: {
                return "\u683c\u6321 " + this.value;
            }
            case 4: {
                return "\u56de\u590d " + this.value;
            }
            case 5: {
                return "\u62bd\u724c " + this.value;
            }
            case 6: {
                return "\u5f3a\u5316 +" + this.value;
            }
            case 7: {
                return "\u6613\u4f24 " + this.value;
            }
            case 8: {
                return "\u51c0\u5316\u4e00\u79cd\u8d1f\u9762";
            }
            case 9: {
                return this.name;
            }
            case 10: {
                StringBuilder stringBuilder = new StringBuilder();
                for (Intent intent : this.parts) {
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append("\uff0b");
                    }
                    stringBuilder.append(intent.shortText());
                }
                return stringBuilder.toString();
            }
        }
        return "";
    }

    String logText() {
        switch (this.kind.ordinal()) {
            case 0: {
                return "\u653b\u51fb " + this.value;
            }
            case 1: {
                return "\u65bd\u6bd2 " + this.value;
            }
            case 2: {
                return "\u65bd\u52a0\u865a\u5f31 " + this.value;
            }
            case 3: {
                return "\u83b7\u5f97 " + this.value + " \u70b9\u683c\u6321";
            }
            case 4: {
                return "\u56de\u590d " + this.value + " \u70b9\u751f\u547d";
            }
            case 5: {
                return "\u62bd " + this.value + " \u5f20\u724c";
            }
            case 6: {
                return "\u4f24\u5bb3 +" + this.value;
            }
        }
        return "";
    }

    static enum Kind {
        ATTACK,
        POISON,
        WEAKEN,
        BLOCK,
        HEAL,
        DRAW,
        BUFF,
        VULNERABLE,
        CLEANSE,
        REST,
        COMPOSITE;

    }
}

