/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class UiSoundGate {
    private boolean seen;
    private long last;

    UiSoundGate() {
    }

    synchronized boolean allow(long l) {
        if (this.seen && l >= this.last && l - this.last < 40000000L) {
            return false;
        }
        this.seen = true;
        this.last = l;
        return true;
    }

    synchronized void reset() {
        this.seen = false;
    }
}

