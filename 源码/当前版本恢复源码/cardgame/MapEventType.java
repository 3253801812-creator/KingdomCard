/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import java.util.Random;

enum MapEventType {
    ALTAR("\u7d22\u547d\u796d\u575b"),
    OLD_MERCHANT("\u5e9f\u589f\u884c\u5546"),
    GRINDSTONE("\u65e0\u4e3b\u78e8\u5200\u77f3"),
    TRAPPER("\u9508\u9f7f\u9677\u9631"),
    SPRING("\u836f\u9999\u6cc9\u773c");

    final String displayName;

    private MapEventType(String string2) {
        this.displayName = string2;
    }

    static MapEventType draw(Random random) {
        MapEventType[] mapEventTypeArray = MapEventType.values();
        return mapEventTypeArray[random.nextInt(mapEventTypeArray.length)];
    }
}

