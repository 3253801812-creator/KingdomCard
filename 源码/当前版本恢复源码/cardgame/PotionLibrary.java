/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Potion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class PotionLibrary {
    private static final List<Potion> ALL = new ArrayList<Potion>();

    private PotionLibrary() {
    }

    static List<Potion> all() {
        return Collections.unmodifiableList(ALL);
    }

    static Potion byId(String string) {
        for (int i = 0; i < ALL.size(); ++i) {
            if (!PotionLibrary.ALL.get((int)i).id.equals(string)) continue;
            return ALL.get(i);
        }
        return null;
    }

    static Potion random(Random random) {
        return ALL.get(random.nextInt(ALL.size()));
    }

    static Potion battleDrop(long l, int n, boolean bl) {
        Random random = new Random(l ^ -7046029254386353131L * (long)n ^ 0x504F54494F4EL);
        return random.nextInt(100) < (bl ? 60 : 30) ? PotionLibrary.random(random) : null;
    }

    static {
        ALL.add(new Potion("heal", "\u6cbb\u7597\u836f\u6c34", "\u56de\u590d 15 \u70b9\u751f\u547d", Potion.Kind.HEAL, 15, 50, 75));
        ALL.add(new Potion("block", "\u683c\u6321\u836f\u6c34", "\u83b7\u5f97 10 \u70b9\u683c\u6321\uff0c\u4e0b\u56de\u5408\u5f00\u59cb\u6e05\u7a7a", Potion.Kind.BLOCK, 10, 50, 75));
        ALL.add(new Potion("draw", "\u62bd\u724c\u836f\u6c34", "\u62bd 2 \u5f20\u724c\uff08\u6218\u6597\u4e2d\uff09", Potion.Kind.DRAW, 2, 50, 75));
        ALL.add(new Potion("poison", "\u5267\u6bd2\u836f\u6c34", "\u7ed9\u654c\u4eba 3 \u5c42\u4e2d\u6bd2\uff08\u6218\u6597\u4e2d\uff09", Potion.Kind.POISON, 3, 50, 75));
        ALL.add(new Potion("strength", "\u529b\u91cf\u836f\u6c34", "\u672c\u573a\u6218\u6597\u4f24\u5bb3 +2\uff08\u6218\u6597\u4e2d\uff09", Potion.Kind.STRENGTH, 2, 50, 75));
        ALL.add(new Potion("weak", "\u865a\u5f31\u836f\u6c34", "\u4f7f\u654c\u4eba\u865a\u5f312\u56de\u5408\uff0c\u653b\u51fb\u4f24\u5bb3\u51cf\u5c1125%", Potion.Kind.WEAK, 2, 50, 75));
        ALL.add(new Potion("vulnerable", "\u6613\u4f24\u836f\u6c34", "\u4f7f\u654c\u4eba\u6613\u4f242\u56de\u5408\uff0c\u53d7\u5230\u7684\u653b\u51fb\u4f24\u5bb3\u589e\u52a050%", Potion.Kind.VULNERABLE, 2, 50, 75));
        ALL.add(new Potion("cleanse", "\u51c0\u5316\u836f\u6c34", "\u6e05\u9664\u81ea\u8eab\u7684\u4e2d\u6bd2\u3001\u865a\u5f31\u548c\u6613\u4f24", Potion.Kind.CLEANSE, 0, 50, 75));
        ALL.add(new Potion("tactics", "\u6218\u672f\u836f\u6c34", "\u62bd2\u5f20\u724c\uff0c\u672c\u56de\u5408\u653b\u51fb\u69fd+1", Potion.Kind.TACTICS, 2, 50, 75));
        ALL.add(new Potion("charge", "\u84c4\u529b\u836f\u6c34", "\u672c\u56de\u5408\u4e0b\u4e00\u5f20\u9020\u6210\u4f24\u5bb3\u7684\u653b\u51fb\u724c\u57fa\u7840\u4f24\u5bb3+8\uff0c\u591a\u6bb5\u53ea\u589e\u5f3a\u7b2c\u4e00\u6bb5", Potion.Kind.CHARGE, 8, 50, 75));
        ALL.add(new Potion("reserve", "\u540e\u63f4\u836f\u6c34", "\u4e0b\u4e00\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u65f6\u83b7\u5f9710\u70b9\u683c\u6321", Potion.Kind.RESERVE, 10, 50, 75));
        ALL.add(new Potion("fire", "\u706b\u7130\u836f\u6c34", "\u5bf9\u654c\u4eba\u9020\u621012\u70b9\u975e\u653b\u51fb\u4f24\u5bb3\uff0c\u4ecd\u4f1a\u88ab\u683c\u6321", Potion.Kind.FIRE, 12, 50, 75));
        ALL.add(new Potion("regeneration", "\u518d\u751f\u836f\u6c34", "\u63a5\u4e0b\u67653\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u65f6\u5404\u56de\u590d4\u70b9\u751f\u547d\uff0c\u91cd\u590d\u4f7f\u7528\u5ef6\u957f3\u56de\u5408", Potion.Kind.REGENERATION, 4, 50, 75));
        ALL.add(new Potion("focus", "\u4e13\u6ce8\u836f\u6c34", "\u672c\u56de\u5408\u529f\u80fd\u69fd+2", Potion.Kind.FOCUS, 2, 50, 75));
        ALL.add(new Potion("acid", "\u8680\u7532\u836f\u6c34", "\u79fb\u9664\u654c\u4eba15\u70b9\u683c\u6321\uff0c\u5e76\u65bd\u52a01\u56de\u5408\u6613\u4f24", Potion.Kind.ACID, 15, 50, 75));
        ALL.add(new Potion("ironskin", "\u94c1\u76ae\u836f\u6c34", "\u5230\u4e0b\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u524d\uff0c\u6bcf\u6bb5\u53d7\u5230\u7684\u653b\u51fb\u4f24\u5bb3\u51cf\u5c112\u70b9\uff0c\u4e0d\u5f71\u54cd\u4e2d\u6bd2", Potion.Kind.IRONSKIN, 2, 50, 75));
        ALL.add(new Potion("drain", "\u6c72\u53d6\u836f\u6c34", "\u5bf9\u654c\u4eba\u9020\u62108\u70b9\u975e\u653b\u51fb\u4f24\u5bb3\uff0c\u56de\u590d\u5b9e\u9645\u6263\u9664\u751f\u547d\u503c\u7b49\u91cf\u7684\u751f\u547d", Potion.Kind.DRAIN, 8, 50, 75));
    }
}

