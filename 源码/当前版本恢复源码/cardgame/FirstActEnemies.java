/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardLibrary;
import cardgame.Enemy;
import cardgame.Intent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class FirstActEnemies {
    static final List<String> EARLY = Collections.unmodifiableList(Arrays.asList("outlaw", "hound", "carrion_bug"));
    static final List<String> NORMAL = Collections.unmodifiableList(Arrays.asList("outlaw", "hound", "carrion_bug", "deserter", "cultist", "crossbowman"));
    static final List<String> ELITE = Collections.unmodifiableList(Arrays.asList("executioner", "plague_doctor", "beast_king"));

    private FirstActEnemies() {
    }

    static String pick(long l, int n, int n2, boolean bl, boolean bl2, String string) {
        if (!bl2 && !bl) {
            ArrayList<String> arrayList = new ArrayList<String>(EARLY);
            Collections.shuffle(arrayList, new Random(l ^ 0x6A09E667L));
            return (String)arrayList.get(Math.floorMod(n2 - 1, arrayList.size()));
        }
        ArrayList<String> arrayList = new ArrayList<String>(bl2 ? ELITE : NORMAL);
        arrayList.remove(string);
        Random random = new Random(l ^ (long)n * -7046029254386353131L ^ (bl2 ? 20973L : 0L));
        return (String)arrayList.get(random.nextInt(arrayList.size()));
    }

    static Enemy create(String string, Random random) {
        List<Intent> list;
        String string2;
        int n;
        String string3;
        switch (string) {
            case "outlaw": {
                string3 = "\u57ce\u5916\u6d41\u5bc7";
                n = 38;
                string2 = "\u5288\u780d6 \u2192 \u683c\u63215\u70b9 \u2192 \u91cd\u51fb9\uff0c\u5faa\u73af\u3002";
                list = Arrays.asList(Intent.attack(6), Intent.block(5), Intent.attack(9));
                break;
            }
            case "hound": {
                string3 = "\u9965\u997f\u91ce\u72ac";
                n = 34;
                string2 = "\u6495\u54ac3\u00d72 \u2192 \u6251\u51fb7 \u2192 \u55c5\u63a2\u7a7a\u8fc7\uff0c\u5faa\u73af\u3002";
                list = Arrays.asList(Intent.attack(3, 2), Intent.attack(7), Intent.rest("\u55c5\u63a2"));
                break;
            }
            case "carrion_bug": {
                string3 = "\u8150\u56ca\u866b";
                n = 42;
                string2 = "\u4e2d\u6bd22 \u2192 \u653b\u51fb5 \u2192 \u56de\u590d4\uff0c\u5faa\u73af\u3002";
                list = Arrays.asList(Intent.poison(2), Intent.attack(5), Intent.heal(4));
                break;
            }
            case "deserter": {
                string3 = "\u6301\u76fe\u9003\u5175";
                n = 50;
                string2 = "\u683c\u632110\u70b9 \u2192 \u653b\u51fb6\u5e76\u683c\u63215\u70b9 \u2192 \u653b\u51fb11\uff0c\u5faa\u73af\u3002";
                list = Arrays.asList(Intent.block(10), Intent.sequence("\u76fe\u51fb", Intent.attack(6), Intent.block(5)), Intent.attack(11));
                break;
            }
            case "cultist": {
                string3 = "\u7f1a\u5492\u4fe1\u5f92";
                n = 44;
                string2 = "\u865a\u5f312 \u2192 \u653b\u51fb7 \u2192 \u653b\u51fb\u5f3a\u5316+1 \u2192 \u653b\u51fb7\uff0c\u5faa\u73af\uff1b\u5f3a\u5316\u6700\u591a3\u5c42\u3002";
                list = Arrays.asList(Intent.weaken(2), Intent.attack(7), Intent.buff(1), Intent.attack(7));
                break;
            }
            case "crossbowman": {
                string3 = "\u5e9f\u589f\u5f29\u624b";
                n = 46;
                string2 = "\u6613\u4f242 \u2192 \u5c04\u51fb6\u00d72 \u2192 \u88c5\u586b\u7a7a\u8fc7\uff0c\u5faa\u73af\u3002";
                list = Arrays.asList(Intent.vulnerable(2), Intent.attack(6, 2), Intent.rest("\u88c5\u586b"));
                break;
            }
            case "executioner": {
                string3 = "\u94c1\u7532\u5904\u5211\u8005";
                n = 100;
                string2 = "\u67b6\u76fe10\u70b9 \u2192 \u5904\u5211\u91cd\u65a918 \u2192 \u5598\u606f\u7a7a\u8fc7\uff0c\u5faa\u73af\u3002\u91cd\u65a9\u56de\u5408\u9020\u621012\u70b9\u751f\u547d\u4f24\u5bb3\uff0c\u91cd\u65a9\u964d\u4e3a6\u3002";
                list = Arrays.asList(Intent.block(10), Intent.interruptibleAttack("\u91cd\u65a9", 18, 12, 6), Intent.rest("\u5598\u606f"));
                break;
            }
            case "plague_doctor": {
                string3 = "\u75ab\u75c5\u533b\u5e08";
                n = 84;
                string2 = "\u4e2d\u6bd22 \u2192 \u653b\u51fb7\u5e76\u56de\u590d4 \u2192 \u4e2d\u6bd23 \u2192 \u6e05\u9664\u81ea\u8eab\u4e00\u79cd\u8d1f\u9762\uff0c\u5faa\u73af\u3002";
                list = Arrays.asList(Intent.poison(2), Intent.sequence("\u653e\u8840", Intent.attack(7), Intent.heal(4)), Intent.poison(3), Intent.cleanse());
                break;
            }
            case "beast_king": {
                string3 = "\u9965\u997f\u517d\u738b";
                n = 92;
                string2 = "\u56de\u590d6\u5e76\u653b\u51fb\u5f3a\u5316+1 \u2192 \u6495\u54ac4\u00d73 \u2192 \u6251\u674012\uff0c\u5faa\u73af\uff1b\u5f3a\u5316\u6700\u591a3\u5c42\uff0c\u6ee1\u5c42\u540e\u541e\u98df\u4ecd\u56de\u8840\u3002";
                list = Arrays.asList(Intent.sequence("\u541e\u98df", Intent.heal(6), Intent.buff(1)), Intent.attack(4, 3), Intent.attack(12));
                break;
            }
            default: {
                throw new IllegalArgumentException("\u672a\u77e5\u7b2c\u4e00\u5c42\u602a\u7269\uff1a" + string);
            }
        }
        Object object = new Enemy(string3, n, 0.0, CardLibrary.playerDeck(), null, list, random);
        ((Enemy)object).catalogId = string;
        ((Enemy)object).description = string2;
        if (string.equals("cultist") || string.equals("beast_king")) {
            ((Enemy)object).strengthCap = 3;
        }
        return object;
    }
}

