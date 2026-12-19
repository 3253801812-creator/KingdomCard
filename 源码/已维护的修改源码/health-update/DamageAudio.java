package cardgame;
import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Short, predecoded damage transients. No loader queue, device open, or sleeps per hit. */
final class DamageAudio {
    private static final byte[][][] CLIPS = new byte[4][3][];
    private static final AtomicInteger PICK = new AtomicInteger();
    static {
        for (int clip=0;clip<4;clip++) {
            byte[] raw;
            try (InputStream in=DamageAudio.class.getResourceAsStream("/cardgame/sfx/damage-"+clip+".pcm")) {
                if(in==null) throw new IOException("Missing damage sample");
                raw=in.readAllBytes();
            } catch(IOException e) { raw=new byte[0]; }
            for(int level=0;level<3;level++) {
                byte[] scaled=raw.clone();double gain=new double[]{.60,.78,.95}[level];
                for(int i=0;i+1<scaled.length;i+=2){
                    int value=(short)((raw[i]&255)|(raw[i+1]<<8));
                    int out=(int)Math.round(value*gain);scaled[i]=(byte)out;scaled[i+1]=(byte)(out>>8);
                }
                CLIPS[clip][level]=scaled;
            }
        }
    }
    static void prepare() { /* Initializes the small immutable PCM cache when sound is enabled. */ }
    static void hit(boolean player,int amount,boolean enabled,boolean available,SoundMixer mixer) {
        if(amount<=0 || !enabled || !available)return;
        int variant=Math.floorMod(PICK.getAndIncrement(),2)+(player?2:0);
        int level=amount>=12?2:amount>=6?1:0;
        mixer.start();mixer.add(CLIPS[variant][level]);
    }
}
