/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.MusicTrack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

final class BattleMusic {
    private static final List<MusicTrack> NORMAL = Arrays.asList(MusicTrack.BATTLE, MusicTrack.RISE, MusicTrack.COALESCENCE, MusicTrack.REMNANT_STAR, MusicTrack.DIGITAL_ROCK);
    private static final List<MusicTrack> BOSS = Arrays.asList(MusicTrack.BOSS, MusicTrack.RISE, MusicTrack.REMNANT_STAR, MusicTrack.DIGITAL_ROCK);
    private final Random random;
    private MusicTrack current = MusicTrack.BATTLE;
    private MusicTrack previous;

    BattleMusic() {
        this(new Random());
    }

    BattleMusic(Random random) {
        this.random = random;
    }

    void beginBattle(boolean bl) {
        ArrayList<MusicTrack> arrayList = new ArrayList<MusicTrack>(bl ? BOSS : NORMAL);
        arrayList.remove((Object)this.previous);
        this.previous = this.current = (MusicTrack)((Object)arrayList.get(this.random.nextInt(arrayList.size())));
    }

    MusicTrack forScreen(String string, boolean bl) {
        return string.equals("battle") ? this.current : MusicTrack.forScreen(string, false, bl);
    }
}

