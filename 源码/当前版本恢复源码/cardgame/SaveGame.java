/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardType;
import cardgame.DeckSpec;
import cardgame.Enemies;
import cardgame.Hero;
import cardgame.HeroKind;
import cardgame.Main;
import cardgame.Potion;
import cardgame.Relic;
import cardgame.RouteStep;
import cardgame.RunMap;
import cardgame.Settings;
import cardgame.Sound;
import cardgame.Special;
import cardgame.Upgrade;
import cardgame.WeightedCard;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class SaveGame {
    static final int VERSION = 1;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    final long seed;
    final HeroKind kind;
    final int stage;
    final boolean sound;
    final long savedAt;
    final int maxHp;
    final int hp;
    final int attackCap;
    final int functionCap;
    final int drawPerTurn;
    final int flatDamageBonus;
    final int blockPerBattle;
    final int startingHand;
    final int discardBias;
    final int handLimitBonus;
    final int statusStackLimit;
    final int battleStartHeal;
    final List<String> upgrades = new ArrayList<String>();
    final List<RouteStep> route = new ArrayList<RouteStep>();
    final List<WeightedCard> deck = new ArrayList<WeightedCard>();
    int gold = 99;
    int node = -1;
    int monsters = 0;
    String lastNormalEnemy = "";
    String lastEliteEnemy = "";
    double pityFire = 0.05;
    double pityShop = 0.05;
    double pityEvent = 0.05;
    final List<Card> runDeck = new ArrayList<Card>();
    final List<String> relics = new ArrayList<String>();
    final Potion[] potions = new Potion[4];
    Card equipArmor = null;
    Card equipWeapon = null;

    private SaveGame(long l, HeroKind heroKind, int n, boolean bl, long l2, Hero hero, List<String> list, DeckSpec deckSpec) {
        int n2;
        this.seed = l;
        this.kind = heroKind;
        this.stage = n;
        this.sound = bl;
        this.savedAt = l2;
        this.maxHp = hero.maxHp;
        this.hp = hero.hp;
        this.attackCap = hero.attackCap;
        this.functionCap = hero.functionCap;
        this.drawPerTurn = hero.drawPerTurn;
        this.flatDamageBonus = hero.flatDamageBonus;
        this.blockPerBattle = hero.blockPerBattle;
        this.startingHand = hero.startingHand;
        this.discardBias = hero.discardBias;
        this.handLimitBonus = hero.handLimitBonus;
        this.statusStackLimit = hero.statusStackLimit;
        this.battleStartHeal = hero.battleStartHeal;
        if (list != null) {
            this.upgrades.addAll(list);
        }
        for (n2 = 0; n2 < deckSpec.entries.size(); ++n2) {
            WeightedCard weightedCard = deckSpec.entries.get(n2);
            this.deck.add(new WeightedCard(weightedCard.card, weightedCard.weight));
        }
        for (n2 = 0; n2 < hero.potionSlotCount(); ++n2) {
            this.potions[n2] = hero.potionAt(n2);
        }
    }

    static SaveGame capture(long l, HeroKind heroKind, Hero hero, List<String> list, DeckSpec deckSpec, int n) {
        return new SaveGame(l, heroKind, n, Sound.enabled(), System.currentTimeMillis(), hero, list, deckSpec);
    }

    static SaveGame captureMap(long l, HeroKind heroKind, Hero hero, List<String> list, DeckSpec deckSpec, int n, RunMap runMap, List<Card> list2) {
        SaveGame saveGame = new SaveGame(l, heroKind, n, Sound.enabled(), System.currentTimeMillis(), hero, list, deckSpec);
        if (runMap != null) {
            saveGame.route.addAll(runMap.routeHistory());
            saveGame.gold = runMap.gold();
            saveGame.node = runMap.index();
            saveGame.monsters = runMap.monstersEncountered();
            saveGame.lastNormalEnemy = runMap.lastNormalEnemy();
            saveGame.lastEliteEnemy = runMap.lastEliteEnemy();
            saveGame.pityFire = runMap.campfireChestChance();
            saveGame.pityShop = runMap.shopChance();
            saveGame.pityEvent = runMap.eventChance();
        }
        if (list2 != null) {
            saveGame.runDeck.addAll(list2);
        }
        if (hero != null) {
            for (Relic relic : hero.relics()) {
                saveGame.relics.add(relic.id);
            }
        }
        saveGame.equipArmor = null;
        saveGame.equipWeapon = null;
        return saveGame;
    }

    static File file() {
        String string = Settings.savePath;
        return string == null || string.isEmpty() ? new File("save.txt") : new File(string);
    }

    static boolean exists() {
        File file = SaveGame.file();
        return file.isFile() && file.length() > 0L;
    }

    static void delete() {
        File file = SaveGame.file();
        if (file.exists() && !file.delete()) {
            file.deleteOnExit();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static boolean write(SaveGame saveGame) {
        boolean bl;
        if (saveGame == null) {
            return false;
        }
        File file = SaveGame.file();
        File file2 = file.getAbsoluteFile().getParentFile();
        if (file2 != null && !file2.exists() && !file2.mkdirs()) {
            return false;
        }
        Path path = file.toPath().resolveSibling(file.getName() + ".tmp");
        Writer writer = null;
        try {
            int n;
            writer = new OutputStreamWriter((OutputStream)new FileOutputStream(path.toFile()), UTF8);
            writer.write("# \u6743\u91cd\u6876\u62bd\u724c\u5bf9\u6218 \u00b7 \u5b58\u6863 v1\n");
            writer.write("# \u76f4\u63a5\u5220\u6389\u8fd9\u4e2a\u6587\u4ef6 = \u4ece\u5934\u5f00\u59cb\uff1b\u6539\u574f\u4e86\u6e38\u620f\u4f1a\u63d0\u793a\u8bfb\u6863\u5931\u8d25\u5e76\u5ffd\u7565\u3002\n");
            writer.write("version=1\n");
            writer.write("rules.blockUnit=points\n");
            writer.write("savedAt=" + saveGame.savedAt + "\n");
            writer.write("seed=" + saveGame.seed + "\n");
            writer.write("hero=" + saveGame.kind.name() + "\n");
            writer.write("stage=" + saveGame.stage + "\n");
            writer.write("sound=" + (saveGame.sound ? "on" : "off") + "\n");
            writer.write("stat.maxHp=" + saveGame.maxHp + "\n");
            writer.write("stat.hp=" + saveGame.hp + "\n");
            writer.write("stat.attackCap=" + saveGame.attackCap + "\n");
            writer.write("stat.functionCap=" + saveGame.functionCap + "\n");
            writer.write("stat.drawPerTurn=" + saveGame.drawPerTurn + "\n");
            writer.write("stat.flatDamageBonus=" + saveGame.flatDamageBonus + "\n");
            writer.write("stat.blockPerBattle=" + saveGame.blockPerBattle + "\n");
            writer.write("stat.startingHand=" + saveGame.startingHand + "\n");
            writer.write("stat.discardBias=" + saveGame.discardBias + "\n");
            writer.write("stat.handLimitBonus=" + saveGame.handLimitBonus + "\n");
            writer.write("stat.statusStackLimit=" + saveGame.statusStackLimit + "\n");
            writer.write("stat.battleStartHeal=" + saveGame.battleStartHeal + "\n");
            for (n = 0; n < saveGame.upgrades.size(); ++n) {
                writer.write("upgrade=" + saveGame.upgrades.get(n) + "\n");
            }
            for (n = 0; n < saveGame.deck.size(); ++n) {
                WeightedCard object2 = saveGame.deck.get(n);
                Card card = object2.card;
                writer.write("card=" + card.name + "|" + card.type.name() + "|" + card.damage + "|" + card.poison + "|" + card.weaken + "|" + card.draw + "|" + card.heal + "|" + card.cleanse + "|" + card.block + "|" + card.special.name() + "|" + object2.weight + "\n");
            }
            for (n = 0; n < saveGame.potions.length; ++n) {
                if (saveGame.potions[n] == null) continue;
                writer.write("potion=" + n + "|" + saveGame.potions[n].id + "\n");
            }
            if (saveGame.node >= 0) {
                writer.write("run.gold=" + saveGame.gold + "\n");
                writer.write("run.node=" + saveGame.node + "\n");
                for (RouteStep bl2 : saveGame.route) {
                    writer.write("run.route=" + bl2.encode() + "\n");
                }
                writer.write("run.monsters=" + saveGame.monsters + "\n");
                writer.write("run.lastNormalEnemy=" + saveGame.lastNormalEnemy + "\n");
                writer.write("run.lastEliteEnemy=" + saveGame.lastEliteEnemy + "\n");
                writer.write("run.pityFire=" + saveGame.pityFire + "\n");
                writer.write("run.pityShop=" + saveGame.pityShop + "\n");
                writer.write("run.pityEvent=" + saveGame.pityEvent + "\n");
                for (int i = 0; i < saveGame.runDeck.size(); ++i) {
                    Card card = saveGame.runDeck.get(i);
                    writer.write("runCard=" + card.name + "|" + card.type.name() + "|" + card.damage + "|" + card.poison + "|" + card.weaken + "|" + card.draw + "|" + card.heal + "|" + card.cleanse + "|" + card.block + "|" + card.special.name() + "|0\n");
                }
                for (String string : saveGame.relics) {
                    writer.write("run.relic=" + string + "\n");
                }
            }
            if (saveGame.equipArmor != null) {
                writer.write("equip.armor=" + SaveGame.cardLine(saveGame.equipArmor) + "\n");
            }
            if (saveGame.equipWeapon != null) {
                writer.write("equip.weapon=" + SaveGame.cardLine(saveGame.equipWeapon) + "\n");
            }
            writer.close();
            writer = null;
            Files.move(path, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            bl = true;
            if (writer == null) return bl;
        }
        catch (Throwable throwable) {
            try {
                boolean bl2 = false;
                return bl2;
            }
            catch (Throwable throwable2) {
                throw throwable2;
            }
            finally {
                if (writer != null) {
                    try {
                        writer.close();
                    }
                    catch (IOException iOException) {}
                }
            }
        }
        try {
            writer.close();
            return bl;
        }
        catch (IOException iOException) {
            // empty catch block
        }
        return bl;
    }

    /*
     * Exception decompiling
     */
    static SaveGame load() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [4[TRYBLOCK]], but top level block is 21[FORLOOP]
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

    private SaveGame(long l, HeroKind heroKind, int n, boolean bl, long l2, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, int n12, int n13, List<String> list, List<WeightedCard> list2) {
        this.seed = l;
        this.kind = heroKind;
        this.stage = n;
        this.sound = bl;
        this.savedAt = l2;
        this.maxHp = n2;
        this.hp = n3;
        this.attackCap = n4;
        this.functionCap = n5;
        this.drawPerTurn = n6;
        this.flatDamageBonus = n7;
        this.blockPerBattle = n8;
        this.startingHand = n9;
        this.discardBias = n10;
        this.handLimitBonus = n11;
        this.statusStackLimit = n12;
        this.battleStartHeal = n13;
        this.upgrades.addAll(list);
        this.deck.addAll(list2);
    }

    private static CardType parseCardType(String string) {
        if ("STATUS".equals(string)) {
            return CardType.FUNCTION;
        }
        return CardType.valueOf(string);
    }

    private static String cardLine(Card card) {
        return card.name + "|" + card.type.name() + "|" + card.damage + "|" + card.poison + "|" + card.weaken + "|" + card.draw + "|" + card.heal + "|" + card.cleanse + "|" + card.block + "|" + card.special.name() + "|0";
    }

    private static WeightedCard parseCard(String string) {
        String[] stringArray = string.split("\\|", -1);
        if (stringArray.length != 11) {
            throw new IllegalArgumentException("\u5361\u7247\u5b57\u6bb5\u6570\u4e0d\u5bf9\uff1a" + string);
        }
        CardType cardType = SaveGame.parseCardType(stringArray[1]);
        int n = Integer.parseInt(stringArray[2]);
        int n2 = Integer.parseInt(stringArray[3]);
        int n3 = Integer.parseInt(stringArray[4]);
        int n4 = Integer.parseInt(stringArray[5]);
        int n5 = Integer.parseInt(stringArray[6]);
        boolean bl = Boolean.parseBoolean(stringArray[7]);
        int n6 = Integer.parseInt(stringArray[8]);
        Special special = Special.valueOf(stringArray[9]);
        int n7 = Integer.parseInt(stringArray[10]);
        Card card = Card.of(stringArray[0], cardType, n, n2, n3, n4, n5, bl, n6, special);
        Card card2 = CardBook.rehydrate(card);
        return card2 == null || card2.token ? null : new WeightedCard(card2, n7);
    }

    Hero toHero() {
        Hero hero = this.kind.create(new Random(this.seed));
        hero.maxHp = this.maxHp;
        hero.hp = this.hp;
        hero.attackCap = this.attackCap;
        hero.functionCap = this.functionCap;
        hero.drawPerTurn = this.drawPerTurn;
        hero.flatDamageBonus = this.flatDamageBonus;
        hero.blockPerBattle = this.blockPerBattle;
        hero.startingHand = this.startingHand;
        hero.discardBias = this.discardBias;
        hero.handLimitBonus = this.handLimitBonus;
        hero.statusStackLimit = this.statusStackLimit;
        hero.battleStartHeal = this.battleStartHeal;
        hero.deck.entries.clear();
        for (int i = 0; i < this.deck.size(); ++i) {
            WeightedCard object = this.deck.get(i);
            hero.deck.entries.add(new WeightedCard(object.card, object.weight));
        }
        if (!this.runDeck.isEmpty()) {
            hero.restoreStarterDeck(this.runDeck);
        }
        for (String string : this.relics) {
            hero.restoreRelic(string);
        }
        for (int i = 0; i < this.potions.length; ++i) {
            hero.setPotionSlot(i, this.potions[i]);
        }
        return hero;
    }

    static List<Upgrade> remainingPool(List<String> list, Hero hero) {
        List<Upgrade> list2 = hero == null ? Main.upgradePool() : Main.upgradePoolFor(hero);
        ArrayList<Upgrade> arrayList = new ArrayList<Upgrade>();
        for (int i = 0; i < list2.size(); ++i) {
            Upgrade upgrade = list2.get(i);
            if (list != null && list.contains(upgrade.name)) continue;
            arrayList.add(upgrade);
        }
        return arrayList;
    }

    static List<Upgrade> remainingPool(List<String> list) {
        return SaveGame.remainingPool(list, null);
    }

    String summary() {
        if (this.node >= 0) {
            return "\u7ee7\u7eed\u6e38\u620f\uff08" + this.kind.cn + " \u00b7 \u7b2c " + Math.min(this.node + 1, 12) + " / 12 \u8282\u70b9\uff09";
        }
        int n = Math.min(this.stage, Enemies.stageCount());
        return "\u7ee7\u7eed\u6e38\u620f\uff08" + this.kind.cn + " \u00b7 \u7b2c " + n + " \u5173\uff09";
    }
}

