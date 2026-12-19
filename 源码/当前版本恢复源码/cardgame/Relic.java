/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

enum Relic {
    COPPER_CHARM("copper_charm", "\u5b88\u536b\u94dc\u6263", "\u6bcf\u573a\u6218\u6597\u5f00\u59cb\u65f6\u83b7\u5f97 4 \u70b9\u683c\u6321\u3002", false),
    OLD_MAP_PIN("old_map_pin", "\u63a2\u8def\u56fe\u9489", "\u6bcf\u573a\u6218\u6597\u5f00\u59cb\u65f6\u989d\u5916\u62bd 1 \u5f20\u724c\u3002", false),
    CARAVAN_PURSE("caravan_purse", "\u5546\u961f\u94b1\u56ca", "\u6bcf\u573a\u80dc\u5229\u989d\u5916\u83b7\u5f97 5 \u91d1\u5e01\u3002", false),
    TRAVEL_FLASK("travel_flask", "\u56de\u6625\u6c34\u58f6", "\u6bcf\u573a\u80dc\u5229\u540e\u56de\u590d 2 \u70b9\u751f\u547d\u3002", false),
    CAMPFIRE_EMBER("campfire_ember", "\u4e0d\u706d\u706b\u79cd", "\u5728\u8425\u706b\u4f11\u606f\u65f6\u989d\u5916\u56de\u590d 8 \u70b9\u751f\u547d\u3002", false),
    SPARE_POUCH("spare_pouch", "\u591a\u683c\u836f\u56ca", "\u836f\u6c34\u643a\u5e26\u4e0a\u9650 +1\u3002", false),
    SNAKE_RING("snake_ring", "\u6bd2\u7259\u6212", "\u6bcf\u573a\u6218\u6597\u7b2c\u4e00\u6b21\u65bd\u52a0\u4e2d\u6bd2\u65f6\uff0c\u989d\u5916\u65bd\u52a0 2 \u5c42\u4e2d\u6bd2\u3002", true),
    HUNTER_FANG("hunter_fang", "\u5148\u624b\u7259\u5760", "\u6bcf\u573a\u6218\u6597\u7b2c\u4e00\u5f20\u653b\u51fb\u724c\u989d\u5916\u9020\u6210 2 \u70b9\u4f24\u5bb3\u3002", true),
    WARLOCK_SEAL("warlock_seal", "\u89e3\u7f1a\u7eb9\u7ae0", "\u6bcf\u573a\u6218\u6597\u7b2c\u4e00\u5f20\u529f\u80fd\u724c\u4e0d\u5360\u529f\u80fd\u69fd\u3002", true),
    IRON_OATH("iron_oath", "\u4e0d\u5c48\u94c1\u7ae0", "\u6bcf\u573a\u6218\u6597\u7b2c\u4e00\u6b21\u683c\u6321\u88ab\u6253\u7834\u65f6\uff0c\u7acb\u5373\u83b7\u5f97 6 \u70b9\u683c\u6321\u3002", true),
    ALCHEMIST_BELT("alchemist_belt", "\u62a4\u8eab\u836f\u5e26", "\u6bcf\u573a\u6218\u6597\u7b2c\u4e00\u6b21\u4f7f\u7528\u836f\u6c34\u540e\u83b7\u5f97 4 \u70b9\u683c\u6321\u3002", true),
    OBSIDIAN_EYE("obsidian_eye", "\u9707\u6151\u9ed1\u77b3", "\u6bcf\u573a\u6218\u6597\u5f00\u59cb\u65f6\u4ee4\u654c\u4eba\u865a\u5f31 1 \u56de\u5408\u3002", true);

    final String id;
    final String name;
    final String description;
    final boolean elite;

    private Relic(String string2, String string3, String string4, boolean bl) {
        this.id = string2;
        this.name = string3;
        this.description = string4;
        this.elite = bl;
    }

    static Relic byId(String string) {
        for (Relic relic : Relic.values()) {
            if (!relic.id.equals(string)) continue;
            return relic;
        }
        return null;
    }
}

