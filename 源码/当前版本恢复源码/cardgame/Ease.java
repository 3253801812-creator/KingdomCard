/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class Ease {
    Ease() {
    }

    static double out(double d) {
        double d2 = 1.0 - d;
        return 1.0 - d2 * d2 * d2;
    }

    static double approach(double d, double d2) {
        return 1.0 - Math.pow(1.0 - d2, d);
    }
}

