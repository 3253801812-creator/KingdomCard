/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

enum CardRarity {
    COMMON("\u666e\u901a"),
    RARE("\u7a00\u6709"),
    EPIC("\u53f2\u8bd7"),
    MYTH("\u795e\u8bdd"),
    LEGEND("\u4f20\u5947");

    final String cn;

    private CardRarity(String string2) {
        this.cn = string2;
    }

    int tier() {
        return this.ordinal();
    }
}

