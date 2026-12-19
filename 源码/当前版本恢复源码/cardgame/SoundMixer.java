/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

final class SoundMixer {
    private static final int FRAMES = 441;
    private static final int MAX_VOICES = 16;
    private final List<Voice> voices = new ArrayList<Voice>();
    private Thread thread;
    private final Runnable failure;
    private boolean flushRequested;

    SoundMixer(Runnable runnable) {
        this.failure = runnable;
    }

    synchronized void add(byte[] byArray) {
        if (byArray == null || byArray.length < 2) {
            return;
        }
        if (this.voices.size() >= 16) {
            this.voices.remove(0);
        }
        this.voices.add(new Voice(byArray));
    }

    synchronized void clear() {
        this.voices.clear();
        this.flushRequested = true;
    }

    synchronized boolean idle() {
        return this.voices.isEmpty();
    }

    synchronized byte[] mixBlock(int n) {
        byte[] byArray = new byte[n * 2];
        for (int i = 0; i < n; ++i) {
            int n2;
            int n3 = 0;
            for (n2 = this.voices.size() - 1; n2 >= 0; --n2) {
                Voice voice = this.voices.get(n2);
                n3 += (short)(voice.pcm[voice.offset] & 0xFF | voice.pcm[voice.offset + 1] << 8);
                voice.offset += 2;
                if (voice.offset + 1 < voice.pcm.length) continue;
                this.voices.remove(n2);
            }
            n2 = (int)(Math.tanh((double)n3 / 32768.0) * 32767.0);
            byArray[i * 2] = (byte)n2;
            byArray[i * 2 + 1] = (byte)(n2 >> 8);
        }
        return byArray;
    }

    synchronized void start() {
        if (this.thread != null) {
            return;
        }
        this.thread = new Thread(() -> this.run(), "cardgame-audio-mixer");
        this.thread.setDaemon(true);
        this.thread.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void run() {
        DataLine dataLine = null;
        try {
            try {
                AudioFormat audioFormat = new AudioFormat(44100.0f, 16, 1, true, false);
                dataLine = (SourceDataLine)AudioSystem.getLine(new DataLine.Info(SourceDataLine.class, audioFormat));
                dataLine.open(audioFormat, 1764);
                dataLine.start();
                while (true) {
                    boolean bl;
                    Object object = this;
                    synchronized (object) {
                        bl = this.flushRequested;
                        this.flushRequested = false;
                    }
                    if (bl) {
                        dataLine.flush();
                    }
                    object = this.mixBlock(441);
                    dataLine.write((byte[])object, 0, ((Object)object).length);
                }
            }
            catch (Throwable throwable) {
                this.clear();
                this.failure.run();
                if (dataLine != null) {
                    dataLine.stop();
                    dataLine.close();
                }
            }
        }
        catch (Throwable throwable) {
            if (dataLine != null) {
                dataLine.stop();
                dataLine.close();
            }
            throw throwable;
        }
    }

    private static final class Voice {
        final byte[] pcm;
        int offset;

        Voice(byte[] byArray) {
            this.pcm = byArray;
        }
    }
}

