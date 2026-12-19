/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.MusicMixer;
import cardgame.MusicTrack;
import cardgame.Settings;
import java.util.Objects;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

final class MusicPlayer
implements AutoCloseable {
    private final Device devices;
    private volatile MusicTrack automatic = MusicTrack.MENU;
    private volatile MusicTrack manual;
    private volatile boolean running;
    private volatile boolean paused;
    private Thread thread;
    private volatile SourceDataLine line;

    MusicPlayer() {
        this(AudioSystem::getSourceDataLine);
    }

    MusicPlayer(Device device) {
        this.devices = device;
    }

    void select(MusicTrack musicTrack) {
        this.automatic = Objects.requireNonNull(musicTrack);
    }

    MusicTrack requested() {
        MusicTrack musicTrack = this.manual;
        return musicTrack == null ? this.automatic : musicTrack;
    }

    void selectManual(MusicTrack musicTrack) {
        this.manual = Objects.requireNonNull(musicTrack);
    }

    void followScenes() {
        this.manual = null;
    }

    boolean isManual() {
        return this.manual != null;
    }

    void pause(boolean bl) {
        this.paused = bl;
    }

    synchronized void start() {
        if (this.thread != null) {
            return;
        }
        this.running = true;
        this.thread = new Thread(this::play, "cardgame-bgm");
        this.thread.setDaemon(true);
        this.thread.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void play() {
        try (AutoCloseable autoCloseable = new MusicMixer();){
            SourceDataLine sourceDataLine;
            AudioFormat audioFormat = new AudioFormat(44100.0f, 16, 2, true, false);
            this.line = sourceDataLine = this.devices.create(audioFormat);
            if (!this.running) {
                return;
            }
            sourceDataLine.open(audioFormat, 14112);
            double d = 0.0;
            boolean bl = false;
            while (this.running) {
                double d2;
                MusicTrack musicTrack = this.requested();
                double d3 = d2 = Settings.musicEnabled && !this.paused ? (double)Math.max(0, Math.min(100, Settings.musicVolume)) / 100.0 * musicTrack.gain : 0.0;
                if (d2 == 0.0 && d == 0.0) {
                    if (bl) {
                        sourceDataLine.drain();
                        sourceDataLine.stop();
                        sourceDataLine.flush();
                        bl = false;
                    }
                    Thread.sleep(40L);
                    continue;
                }
                ((MusicMixer)autoCloseable).select(musicTrack);
                double d4 = d + Math.max(-0.06, Math.min(0.06, d2 - d));
                byte[] byArray = ((MusicMixer)autoCloseable).render(882, d, d4);
                d = d4;
                if (!bl) {
                    sourceDataLine.start();
                    bl = true;
                }
                for (int i = 0; this.running && i < byArray.length; i += sourceDataLine.write(byArray, i, byArray.length - i)) {
                }
            }
        }
        catch (Exception exception) {
            if (this.running) {
                System.err.println("Background music unavailable: " + exception.getMessage());
            }
        }
        finally {
            SourceDataLine sourceDataLine = this.line;
            if (sourceDataLine != null) {
                sourceDataLine.stop();
                sourceDataLine.close();
            }
        }
    }

    @Override
    public synchronized void close() {
        SourceDataLine sourceDataLine;
        this.running = false;
        if (this.thread != null) {
            this.thread.interrupt();
        }
        if ((sourceDataLine = this.line) != null) {
            sourceDataLine.stop();
            sourceDataLine.flush();
            sourceDataLine.close();
        }
    }

    boolean alive() {
        return this.thread != null && this.thread.isAlive();
    }

    static interface Device {
        public SourceDataLine create(AudioFormat var1) throws LineUnavailableException;
    }
}

