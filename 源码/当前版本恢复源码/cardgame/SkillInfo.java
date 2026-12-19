/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class SkillInfo {
    final String name;
    final String desc;
    final boolean active;
    final boolean auto;

    SkillInfo(String string, String string2, boolean bl) {
        this(string, string2, bl, false);
    }

    SkillInfo(String string, String string2, boolean bl, boolean bl2) {
        this.name = string;
        this.desc = string2;
        this.active = bl;
        this.auto = bl2;
    }

    String tag() {
        return this.active ? "\u4e3b\u52a8" : "\u88ab\u52a8";
    }
}

