/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class Settings {
    static final String gameVersion = "tv1.74";
    static boolean mapMode = true;
    static final String gameTitle = "Kingdom Card";
    static final String credit = "designed by Freelix&xtc";
    static final String startHint = "\u70b9\u51fb\u4efb\u610f\u4f4d\u7f6e\u5f00\u59cb";
    static int titlePulseMs = 1800;
    static volatile boolean musicEnabled = true;
    static volatile int musicVolume = 35;
    static int ruleset = 3;
    static int bucketSize = 100;
    static int maxRun = 2;
    static boolean poisonFloor = true;
    static int poisonBasePct = 2;
    static int poisonPerStackPct = 1;
    static int weakDamagePercent = 25;
    static boolean weakenDecays = true;
    static int statusCap = 10;
    static int maxHeroTurns = 40;
    static int endTurnKeep = 4;
    static boolean screenFade = true;
    static int heroAttackCap = 2;
    static int heroFunctionCap = 2;
    static boolean autoDiscard = false;
    static int uiFps = 120;
    static int animWaitMs = 360;
    static int pickDelayMs = 220;
    static String savePath = null;

    Settings() {
    }

    static void applyRuleset(int n) {
        ruleset = n;
        if (n >= 3) {
            poisonBasePct = 2;
            poisonPerStackPct = 1;
            weakDamagePercent = 25;
            bucketSize = 100;
        } else {
            poisonBasePct = 1;
            poisonPerStackPct = 1;
            weakDamagePercent = 25;
            bucketSize = 20;
        }
    }

    static int poisonDamage(int n, int n2) {
        double d = (double)n * ((double)poisonBasePct / 100.0 + (double)(poisonPerStackPct * n2) / 100.0);
        int n3 = poisonFloor ? (int)Math.floor(d) : (int)Math.round(d);
        return Math.max(1, n3);
    }
}

