/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Hero;
import cardgame.Relic;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class RelicLibrary {
    private RelicLibrary() {
    }

    static List<Relic> choices(Hero hero, boolean bl, Random random, int n) {
        ArrayList<Relic> arrayList = new ArrayList<Relic>();
        for (Relic relic : Relic.values()) {
            if (relic.elite != bl || hero.hasRelic(relic)) continue;
            arrayList.add(relic);
        }
        Collections.shuffle(arrayList, random);
        if (arrayList.size() > n) {
            arrayList = new ArrayList(arrayList.subList(0, n));
        }
        return Collections.unmodifiableList(arrayList);
    }

    static int campfireHealing(Hero hero) {
        return hero.hasRelic(Relic.CAMPFIRE_EMBER) ? 8 : 0;
    }
}

