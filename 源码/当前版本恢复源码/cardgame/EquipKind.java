/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

enum EquipKind {
    NONE(""),
    ARMOR("\u76d4\u7532"),
    WEAPON("\u6b66\u5668");

    final String cn;

    private EquipKind(String string2) {
        this.cn = string2;
    }
}

