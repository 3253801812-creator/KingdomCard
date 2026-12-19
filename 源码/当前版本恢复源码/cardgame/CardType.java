/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

enum CardType {
    ATTACK("\u653b\u51fb"),
    FUNCTION("\u529f\u80fd"),
    EQUIPMENT("\u88c5\u5907");

    final String cn;

    private CardType(String string2) {
        this.cn = string2;
    }
}

