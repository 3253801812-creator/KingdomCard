/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class HeroKindLabels {
    private HeroKindLabels() {
    }

    static String pad(String string, int n) {
        StringBuilder stringBuilder = new StringBuilder(string);
        int n2 = 0;
        for (int i = 0; i < string.length(); ++i) {
            n2 += string.charAt(i) > '\u007f' ? 2 : 1;
        }
        while (n2 < n * 2) {
            stringBuilder.append(' ');
            ++n2;
        }
        return stringBuilder.toString();
    }
}

