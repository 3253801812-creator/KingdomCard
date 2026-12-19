/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.MusicTrack;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.sound.sampled.AudioInputStream;

final class MusicMixer
implements AutoCloseable {
    private final List<Voice> voices = new ArrayList<Voice>();
    private final Source source;
    private final double fadeStep;
    private MusicTrack selected;

    MusicMixer() {
        this(37485, MusicTrack::open);
    }

    MusicMixer(int n, Source source) {
        this.fadeStep = 1.0 / (double)Math.max(1, n);
        this.source = source;
    }

    void select(MusicTrack musicTrack) throws IOException {
        if (this.selected == musicTrack) {
            return;
        }
        Voice voice = null;
        for (Voice voice2 : this.voices) {
            if (voice2.track != musicTrack) continue;
            voice = voice2;
        }
        if (voice == null) {
            voice = new Voice(musicTrack);
            this.voices.add(voice);
        }
        for (Voice voice2 : this.voices) {
            double d = voice2 == voice ? 1.0 : 0.0;
            voice2.target = d;
        }
        this.selected = musicTrack;
    }

    byte[] render(int n, double d, double d2) throws IOException {
        for (Voice voice : this.voices) {
            voice.read(n);
        }
        Object object = new byte[n * 4];
        for (int i = 0; i < n; ++i) {
            double d3 = d + (d2 - d) * (double)(i + 1) / (double)n;
            double d4 = 0.0;
            double d5 = 0.0;
            for (Voice voice : this.voices) {
                voice.gain += Math.max(-this.fadeStep, Math.min(this.fadeStep, voice.target - voice.gain));
                d4 += (double)MusicMixer.sample(voice.buffer, i * 4) * voice.gain;
                d5 += (double)MusicMixer.sample(voice.buffer, i * 4 + 2) * voice.gain;
            }
            MusicMixer.put((byte[])object, i * 4, d4 * d3);
            MusicMixer.put((byte[])object, i * 4 + 2, d5 * d3);
        }
        Iterator<Voice> iterator = this.voices.iterator();
        while (iterator.hasNext()) {
            Voice voice = iterator.next();
            if (voice.target != 0.0 || !(voice.gain <= 1.0E-6)) continue;
            voice.close();
            iterator.remove();
        }
        return object;
    }

    static int sample(byte[] byArray, int n) {
        return (short)(byArray[n] & 0xFF | byArray[n + 1] << 8);
    }

    private static void put(byte[] byArray, int n, double d) {
        int n2 = (int)Math.max(-32768L, Math.min(32767L, Math.round(d)));
        byArray[n] = (byte)n2;
        byArray[n + 1] = (byte)(n2 >> 8);
    }

    int voiceCount() {
        return this.voices.size();
    }

    MusicTrack selected() {
        return this.selected;
    }

    @Override
    public void close() throws IOException {
        IOException iOException = null;
        for (Voice voice : this.voices) {
            try {
                voice.close();
            }
            catch (IOException iOException2) {
                iOException = iOException2;
            }
        }
        this.voices.clear();
        this.selected = null;
        if (iOException != null) {
            throw iOException;
        }
    }

    static interface Source {
        public AudioInputStream open(MusicTrack var1) throws IOException;
    }

    private final class Voice {
        final MusicTrack track;
        AudioInputStream stream;
        byte[] buffer = new byte[0];
        double gain;
        double target;

        Voice(MusicTrack musicTrack) throws IOException {
            this.track = musicTrack;
            this.stream = MusicMixer.this.source.open(musicTrack);
        }

        void read(int n) throws IOException {
            int n2 = n * 4;
            if (this.buffer.length != n2) {
                this.buffer = new byte[n2];
            }
            int n3 = 0;
            boolean bl = false;
            while (n3 < n2) {
                int n4 = this.stream.read(this.buffer, n3, n2 - n3);
                if (n4 > 0) {
                    n3 += n4;
                    bl = false;
                    continue;
                }
                if (bl) {
                    throw new IOException("Empty BGM loop: " + String.valueOf((Object)this.track));
                }
                this.stream.close();
                this.stream = MusicMixer.this.source.open(this.track);
                bl = true;
            }
        }

        void close() throws IOException {
            this.stream.close();
        }
    }
}

