/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.SoundMixer;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;

final class DamageAudio {
    private static final byte[][][] CLIPS = new byte[4][3][];
    private static final AtomicInteger PICK = new AtomicInteger();

    DamageAudio() {
    }

    static void prepare() {
    }

    static void hit(boolean bl, int n, boolean bl2, boolean bl3, SoundMixer soundMixer) {
        if (n <= 0 || !bl2 || !bl3) {
            return;
        }
        int n2 = Math.floorMod(PICK.getAndIncrement(), 2) + (bl ? 2 : 0);
        int n3 = n >= 12 ? 2 : (n >= 6 ? 1 : 0);
        soundMixer.start();
        soundMixer.add(CLIPS[n2][n3]);
    }

    static {
        for (int i = 0; i < 4; ++i) {
            byte[] byArray;
            try (InputStream inputStream = DamageAudio.class.getResourceAsStream("/cardgame/sfx/damage-" + i + ".pcm");){
                if (inputStream == null) {
                    throw new IOException("Missing damage sample");
                }
                byArray = inputStream.readAllBytes();
            }
            catch (IOException iOException) {
                byArray = new byte[]{};
            }
            for (int j = 0; j < 3; ++j) {
                byte[] byArray2 = (byte[])byArray.clone();
                double d = (new double[]{0.6, 0.78, 0.95})[j];
                int n = 0;
                while (n + 1 < byArray2.length) {
                    short s = (short)(byArray[n] & 0xFF | byArray[n + 1] << 8);
                    int n2 = (int)Math.round((double)s * d);
                    byArray2[n] = (byte)n2;
                    byArray2[n + 1] = (byte)(n2 >> 8);
                    n += 2;
                }
                DamageAudio.CLIPS[i][j] = byArray2;
            }
        }
    }
}

