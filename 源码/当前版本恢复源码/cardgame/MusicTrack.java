/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cardgame.ScenePlaylist
 */
package cardgame;

import cardgame.ScenePlaylist;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

enum MusicTrack {
    MENU("menu", 0.45, "Subspace", "Vitalezzz", "\u4e3b\u83dc\u5355"),
    SELECT("select", 0.45, "The Rift", "Vitalezzz", "\u9009\u89d2"),
    EXPLORE("explore-universe", 0.38, "Through The Universe", "Vitalezzz", "\u9009\u5173"),
    BATTLE("battle", 0.34, "Unchained Destiny", "nene", "\u6218\u6597"),
    BOSS("boss", 0.38, "Artificial Devil", "Ragnar Random", "\u9996\u9886"),
    RISE("rise", 0.34, "Rise", "Punch Deck", "\u6218\u6597"),
    COALESCENCE("coalescence", 0.34, "Coalescence", "Punch Deck", "\u6218\u6597"),
    REMNANT_STAR("remnant-star", 0.34, "Remnant of a Star", "Punch Deck", "\u6218\u6597"),
    DIGITAL_ROCK("digital-rock", 0.34, "Intense Digital Rock Theme", "SOUND AIRYLUVS by ISAo", "\u6218\u6597"),
    REWARD("reward", 0.4, "Rock City Ransom", "Ragnar Random", "\u5956\u52b1"),
    EXPLORE_MOMENT("explore-moment", 0.38, "Stop For A Moment", "Vitalezzz", "\u9009\u5173"),
    SHOP_FURNITURE("shop-furniture", 0.38, "Furniture Shop", "SkyleTheFrench", "\u5546\u5e97"),
    SHOP_ITEM("shop-item", 0.38, "Welcome to the Item Shop", "congusbongus", "\u5546\u5e97");

    final String asset;
    final double gain;
    final String title;
    final String artist;
    final String scene;

    private MusicTrack(String string2, double d, String string3, String string4, String string5) {
        this.asset = string2;
        this.gain = d;
        this.title = string3;
        this.artist = string4;
        this.scene = string5;
    }

    static MusicTrack forScreen(String string, boolean bl, boolean bl2) {
        switch (string) {
            case "hero": {
                return SELECT;
            }
            case "battle": {
                return bl ? BOSS : BATTLE;
            }
            case "node": {
                return ScenePlaylist.explore();
            }
            case "blessing": 
            case "reward": 
            case "upgrade": {
                return REWARD;
            }
            case "end": {
                return bl2 ? REWARD : EXPLORE;
            }
        }
        return MENU;
    }

    AudioInputStream open() throws IOException {
        InputStream inputStream = MusicTrack.class.getResourceAsStream("/cardgame/bgm/" + this.asset + ".wav");
        if (inputStream == null) {
            throw new IOException("Missing BGM: " + this.asset);
        }
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(inputStream, 32768));
            if (audioInputStream.getFormat().getSampleRate() != 44100.0f || audioInputStream.getFormat().getChannels() != 2 || audioInputStream.getFormat().getSampleSizeInBits() != 16 || audioInputStream.getFormat().isBigEndian() || !audioInputStream.getFormat().getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)) {
                audioInputStream.close();
                throw new IOException("Unsupported BGM PCM: " + this.asset);
            }
            return audioInputStream;
        }
        catch (IOException | UnsupportedAudioFileException exception) {
            inputStream.close();
            throw new IOException("Cannot decode BGM: " + this.asset, exception);
        }
    }
}

