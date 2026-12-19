/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Beggar;
import cardgame.Bellwether;
import cardgame.Hero;
import cardgame.HighPriest;
import cardgame.Knight;
import cardgame.Magnate;
import java.util.Random;

enum HeroKind {
    MAGNATE("\u5bcc\u5546"),
    KNIGHT("\u9a91\u58eb"),
    BEGGAR("\u4e5e\u4e10"),
    BELLWETHER("\u9886\u5934\u7f8a"),
    HIGH_PRIEST("\u5927\u796d\u53f8");

    final String cn;

    private HeroKind(String string2) {
        this.cn = string2;
    }

    Hero create(Random random) {
        switch (this.ordinal()) {
            case 0: {
                return new Magnate(random);
            }
            case 1: {
                return new Knight(random);
            }
            case 2: {
                return new Beggar(random);
            }
            case 3: {
                return new Bellwether(random);
            }
            case 4: {
                return new HighPriest(random);
            }
        }
        throw new IllegalStateException("\u6ca1\u6709\u8fd9\u4e2a\u89d2\u8272\u7684\u5b9e\u73b0\uff1a" + String.valueOf((Object)this));
    }
}

