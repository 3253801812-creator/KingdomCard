/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardType;
import cardgame.DamageAudio;
import cardgame.SoundMixer;
import cardgame.UiSoundGate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.sound.sampled.AudioFormat;

final class Sound {
    private static final double MASTER = 0.3;
    private static final float RATE = 44100.0f;
    private static final AudioFormat FORMAT = new AudioFormat(44100.0f, 16, 1, true, false);
    private static final Map<String, byte[]> SAMPLES = new ConcurrentHashMap<String, byte[]>();
    private static final AtomicInteger SWISH_PICK = new AtomicInteger();
    private static final AtomicInteger HIT_PICK = new AtomicInteger();
    private static final AtomicInteger UI_PICK = new AtomicInteger();
    private static final UiSoundGate UI_GATE = new UiSoundGate();
    private static final String[] CARD_SWISHES = new String[]{"card-swish.wav", "heavy-swish.wav"};
    private static final String[] ATTACK_SWISHES = new String[]{"attack-swish.wav", "heavy-swish.wav"};
    private static final String[] HIT_ENEMY = new String[]{"hit-enemy.wav", "hit-enemy-alt.wav"};
    private static final String[] HIT_PLAYER = new String[]{"hit-player.wav", "hit-player-alt.wav"};
    private static final SoundMixer MIXER = new SoundMixer(() -> {
        available = false;
    });
    private static final AtomicLong GENERATION = new AtomicLong();
    private static volatile boolean enabled = false;
    private static volatile boolean available = true;
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "cardgame-sfx-loader");
            thread.setDaemon(true);
            return thread;
        }
    });

    private Sound() {
    }

    static boolean enabled() {
        return enabled;
    }

    static void setEnabled(boolean bl) {
        DamageAudio.prepare();
        UI_GATE.reset();
        GENERATION.incrementAndGet();
        enabled = bl;
        if (!bl) {
            MIXER.clear();
            return;
        }
        if (available) {
            MIXER.start();
        }
        POOL.execute(() -> {
            for (String string : new String[]{"card-play.wav", "attack-swish.wav", "heavy-swish.wav", "card-swish.wav"}) {
                Sound.loadSample(string, 250);
            }
            for (String string : HIT_ENEMY) {
                Sound.loadSample(string, 320);
            }
            for (String string : HIT_PLAYER) {
                Sound.loadSample(string, 320);
            }
            Sound.loadSample("turn-draw.wav", 220);
            Sound.loadSample("turn-pass.wav", 220);
            Sound.loadSample("ui-tap.wav", 180);
            Sound.loadSample("ui-stone-slide.wav", 260);
            Sound.loadSample("equip-armor.wav", 420);
            Sound.loadSample("potion-open.wav", 420);
            Sound.loadSample("hero-browse-glass.wav", 240);
            Sound.loadSample("hero-confirm-glass.wav", 650);
            Sound.loadSample("hero-crowd-cheer.wav", 2200);
            for (String string : new String[]{"magnate", "knight", "beggar", "bellwether", "high-priest", "enemy"}) {
                Sound.loadSample("skill-" + string + ".wav", 760);
            }
        });
    }

    static boolean toggle() {
        Sound.setEnabled(!enabled);
        return enabled;
    }

    static boolean available() {
        return available;
    }

    static boolean awaitIdle(long l) {
        if (!enabled || !available) {
            return true;
        }
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        try {
            POOL.execute(new Runnable(){

                @Override
                public void run() {
                    countDownLatch.countDown();
                }
            });
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            return false;
        }
        try {
            long l2 = System.nanoTime() + l * 1000000L;
            if (!countDownLatch.await(l, TimeUnit.MILLISECONDS)) {
                return false;
            }
            while (!MIXER.idle() && available && System.nanoTime() < l2) {
                Thread.sleep(2L);
            }
            return MIXER.idle() || !available;
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    static String skillAsset(String string, boolean bl) {
        if (!bl) {
            return "skill-enemy.wav";
        }
        if ("\u5bcc\u5546".equals(string)) {
            return "skill-magnate.wav";
        }
        if ("\u9a91\u58eb".equals(string)) {
            return "skill-knight.wav";
        }
        if ("\u4e5e\u4e10".equals(string)) {
            return "skill-beggar.wav";
        }
        if ("\u9886\u5934\u7f8a".equals(string)) {
            return "skill-bellwether.wav";
        }
        return "skill-high-priest.wav";
    }

    static void skill(String string, boolean bl) {
        if (!enabled || !available) {
            return;
        }
        if (!Sound.playAsset(Sound.skillAsset(string, bl), 0.95, 760)) {
            Sound.play(Sound.mix(new double[][]{{180.0, 420.0, 90.0, 0.7}, {100.0, 65.0, 110.0, 1.0}, {640.0, 960.0, 230.0, 0.5}}));
        }
    }

    static void card(CardType cardType, boolean bl) {
        String string;
        double d;
        double d2 = d = bl ? 1.0 : 0.55;
        if (cardType == CardType.EQUIPMENT) {
            Sound.playAsset("equip-armor.wav", d * 0.75, 420);
            return;
        }
        String[] stringArray = cardType == CardType.ATTACK ? ATTACK_SWISHES : CARD_SWISHES;
        String string2 = string = cardType == CardType.ATTACK ? stringArray[Math.floorMod(SWISH_PICK.getAndIncrement(), stringArray.length)] : "card-play.wav";
        if (!Sound.playAsset(string, d * 0.75, 250)) {
            Sound.play(Sound.mix(new double[][]{{cardType == CardType.ATTACK ? 520.0 : 740.0, cardType == CardType.ATTACK ? 880.0 : 880.0, 90.0, d}}));
        }
    }

    static void hit(boolean bl, int n) {
        DamageAudio.hit(bl, n, enabled, available, MIXER);
    }

    static void potion() {
        Sound.playAsset("potion-open.wav", 0.8, 420);
    }

    static void heroBrowse() {
        Sound.playAsset("hero-browse-glass.wav", 0.55, 240);
    }

    static void heroConfirm() {
        Sound.playAsset("hero-confirm-glass.wav", 0.85, 650);
        Sound.playAsset("hero-crowd-cheer.wav", 0.8, 2200);
    }

    private static boolean playAsset(String string, double d, int n) {
        if (!enabled || !available) {
            return false;
        }
        byte[] byArray = SAMPLES.get(string + ":" + n);
        if (byArray != null) {
            Sound.play(Sound.scale(byArray, d));
            return true;
        }
        long l = System.nanoTime();
        long l2 = GENERATION.get();
        POOL.execute(() -> {
            byte[] byArray = Sound.loadSample(string, n);
            if (l2 != GENERATION.get() || !enabled || System.nanoTime() - l >= 150000000L) {
                return;
            }
            if (byArray != null) {
                Sound.play(Sound.scale(byArray, d));
            } else {
                Sound.play(Sound.mix(new double[][]{{420.0, 620.0, 70.0, 0.45}}));
            }
        });
        return true;
    }

    /*
     * Exception decompiling
     */
    private static byte[] loadSample(String var0, int var1_1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [2[TRYBLOCK]], but top level block is 27[DOLOOP]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static int sampleAt(byte[] byArray, int n) {
        return (short)(byArray[n] & 0xFF | byArray[n + 1] << 8);
    }

    private static byte[] scale(byte[] byArray, double d) {
        byte[] byArray2 = (byte[])byArray.clone();
        int n = 0;
        while (n + 1 < byArray2.length) {
            int n2 = (int)Math.round((double)Sound.sampleAt(byArray2, n) * d * 0.3);
            n2 = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, n2));
            byArray2[n] = (byte)n2;
            byArray2[n + 1] = (byte)(n2 >> 8);
            n += 2;
        }
        return byArray2;
    }

    static void turn(boolean bl) {
        String string;
        String string2 = string = bl ? "turn-draw.wav" : "turn-pass.wav";
        if (!Sound.playAsset(string, 0.65, 220)) {
            Sound.play(Sound.mix(new double[][]{{bl ? 523.0 : 392.0, bl ? 784.0 : 294.0, 150.0, 0.75}}));
        }
    }

    static void win() {
        if (!Sound.playAsset("win.wav", 0.75, 1000)) {
            Sound.play(Sound.mix(new double[][]{{523.0, 523.0, 90.0, 0.9}, {659.0, 659.0, 90.0, 0.9}, {784.0, 784.0, 200.0, 0.9}}));
        }
    }

    static void lose() {
        if (!Sound.playAsset("lose.wav", 0.7, 1200)) {
            Sound.play(Sound.mix(new double[][]{{440.0, 440.0, 110.0, 0.8}, {349.0, 349.0, 110.0, 0.8}, {233.0, 233.0, 260.0, 0.8}}));
        }
    }

    static void blip() {
        Sound.uiStone();
    }

    static boolean uiStone() {
        if (!(enabled && available && UI_GATE.allow(System.nanoTime()))) {
            return false;
        }
        boolean bl = UI_PICK.getAndIncrement() % 2 == 0;
        return Sound.playAsset(bl ? "ui-tap.wav" : "ui-stone-slide.wav", 0.65, bl ? 180 : 260);
    }

    private static void play(byte[] byArray) {
        if (!enabled || !available || byArray == null || byArray.length == 0) {
            return;
        }
        MIXER.start();
        MIXER.add(byArray);
    }

    private static byte[] mix(double[][] dArray) {
        int[] nArray = new int[dArray.length];
        int n = 0;
        for (int i = 0; i < dArray.length; ++i) {
            nArray[i] = Math.max(1, (int)(44100.0 * dArray[i][2] / 1000.0));
            n += nArray[i];
        }
        byte[] byArray = new byte[n * 2];
        int n2 = 0;
        for (int i = 0; i < dArray.length; ++i) {
            double d = dArray[i][0];
            double d2 = dArray[i][1];
            double d3 = dArray[i][3];
            int n3 = nArray[i];
            double d4 = Math.max(1.0, 176.4);
            double d5 = Math.max(1.0, (double)n3 * 0.35);
            double d6 = 0.0;
            for (int j = 0; j < n3; ++j) {
                double d7 = n3 <= 1 ? 0.0 : (double)j / (double)(n3 - 1);
                double d8 = d + (d2 - d) * d7;
                double d9 = Math.min(1.0, (double)j / d4) * Math.min(1.0, (double)(n3 - j) / d5);
                double d10 = Math.sin(d6 += Math.PI * 2 * d8 / 44100.0) * d9 * d3 * 0.3;
                int n4 = (int)Math.round(d10 * 32767.0);
                if (n4 > Short.MAX_VALUE) {
                    n4 = Short.MAX_VALUE;
                } else if (n4 < Short.MIN_VALUE) {
                    n4 = Short.MIN_VALUE;
                }
                byArray[(n2 + j) * 2] = (byte)(n4 & 0xFF);
                byArray[(n2 + j) * 2 + 1] = (byte)(n4 >> 8 & 0xFF);
            }
            n2 += n3;
        }
        return byArray;
    }
}

