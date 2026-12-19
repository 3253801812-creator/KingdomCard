/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

enum StatusType {
    POISON("\u4e2d\u6bd2"),
    WEAKEN("\u865a\u5f31"),
    VULNERABLE("\u6613\u4f24"),
    FROZEN("\u51b0\u51bb"),
    RIGIDITY("\u521a\u6027");

    final String cn;

    private StatusType(String string2) {
        this.cn = string2;
    }

    boolean negative() {
        return this != RIGIDITY;
    }

    String unit() {
        return this == POISON || this == FROZEN || this == RIGIDITY ? "\u5c42" : "\u56de\u5408";
    }
}

