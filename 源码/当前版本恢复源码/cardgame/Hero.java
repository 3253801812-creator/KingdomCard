/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.DeckSpec;
import cardgame.PassiveProc;
import cardgame.Potion;
import cardgame.Relic;
import cardgame.Settings;
import cardgame.SkillInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

abstract class Hero
extends Actor {
    private boolean trackPassives;
    private final List<PassiveProc> passiveProcs = new ArrayList<PassiveProc>();
    int skillUsesThisTurn = 0;
    int battleStartHeal = 0;
    static final int POTION_SLOTS = 3;
    static final int MAX_POTION_SLOTS = 4;
    private final Potion[] potionSlots = new Potion[4];
    private final List<Relic> relics = new ArrayList<Relic>();

    synchronized void trackPassiveProcs() {
        this.trackPassives = true;
        this.passiveProcs.clear();
    }

    synchronized void recordPassive(String string, String string2) {
        if (!this.trackPassives) {
            return;
        }
        this.passiveProcs.removeIf(passiveProc -> passiveProc.skill.equals(string));
        this.passiveProcs.add(new PassiveProc(string, string2));
    }

    synchronized List<PassiveProc> drainPassiveProcs() {
        ArrayList<PassiveProc> arrayList = new ArrayList<PassiveProc>(this.passiveProcs);
        this.passiveProcs.clear();
        return arrayList;
    }

    @Override
    synchronized void resetBattleState() {
        super.resetBattleState();
        this.passiveProcs.clear();
    }

    void syncPassiveState() {
    }

    boolean hasRelic(Relic relic) {
        return relic != null && this.relics.contains((Object)relic);
    }

    boolean addRelic(Relic relic) {
        if (relic == null || this.hasRelic(relic)) {
            return false;
        }
        this.relics.add(relic);
        return true;
    }

    List<Relic> relics() {
        return Collections.unmodifiableList(this.relics);
    }

    void restoreRelic(String string) {
        this.addRelic(Relic.byId(string));
    }

    int potionSlotCount() {
        return 3 + (this.hasRelic(Relic.SPARE_POUCH) ? 1 : 0);
    }

    Potion potionAt(int n) {
        if (n < 0 || n >= this.potionSlotCount()) {
            return null;
        }
        return this.potionSlots[n];
    }

    int potionCount() {
        int n = 0;
        for (int i = 0; i < this.potionSlotCount(); ++i) {
            if (this.potionSlots[i] == null) continue;
            ++n;
        }
        return n;
    }

    boolean potionSlotsFull() {
        return this.potionCount() >= this.potionSlotCount();
    }

    boolean addPotion(Potion potion) {
        if (potion == null) {
            return false;
        }
        for (int i = 0; i < this.potionSlotCount(); ++i) {
            if (this.potionSlots[i] != null) continue;
            this.potionSlots[i] = potion;
            return true;
        }
        return false;
    }

    void setPotionSlot(int n, Potion potion) {
        if (n >= 0 && n < this.potionSlotCount()) {
            this.potionSlots[n] = potion;
        }
    }

    boolean removePotion(int n) {
        if (n < 0 || n >= this.potionSlotCount() || this.potionSlots[n] == null) {
            return false;
        }
        this.potionSlots[n] = null;
        return true;
    }

    Hero(String string, int n, DeckSpec deckSpec, Random random) {
        super(string, n, deckSpec, random);
        this.attackCap = Settings.heroAttackCap;
        this.functionCap = Settings.heroFunctionCap;
    }

    void enableStarterDeck() {
        this.enableStarterDeck(CardBook.deck(this.name));
        this.startingHand = 3;
        this.drawPerTurn = 3;
    }

    void restoreStarterDeck(List<Card> list) {
        this.enableStarterDeck(list);
        this.startingHand = 3;
        this.drawPerTurn = 3;
    }

    abstract List<SkillInfo> skills();

    boolean hasActiveSkill() {
        for (SkillInfo skillInfo : this.skills()) {
            if (!skillInfo.active || skillInfo.auto) continue;
            return true;
        }
        return false;
    }

    String skillName() {
        for (SkillInfo skillInfo : this.skills()) {
            if (!skillInfo.active) continue;
            return skillInfo.name;
        }
        return null;
    }

    String skillHint() {
        for (SkillInfo skillInfo : this.skills()) {
            if (!skillInfo.active) continue;
            return skillInfo.desc;
        }
        return "";
    }

    SkillInfo autoActiveSkill() {
        for (SkillInfo skillInfo : this.skills()) {
            if (!skillInfo.active || !skillInfo.auto) continue;
            return skillInfo;
        }
        return null;
    }

    int skillUsesPerTurn() {
        return 1;
    }

    int skillUsesLeft() {
        int n = this.skillUsesPerTurn();
        return n < 0 ? Integer.MAX_VALUE : Math.max(0, n - this.skillUsesThisTurn);
    }

    boolean canUseSkill() {
        return this.hasActiveSkill() && this.skillUsesLeft() > 0;
    }

    void markSkillUsed() {
        ++this.skillUsesThisTurn;
    }

    String skillBlockedReason() {
        return null;
    }

    String skillUsesText() {
        int n = this.skillUsesPerTurn();
        if (n < 0) {
            return "\u672c\u56de\u5408\u4e0d\u9650\u6b21\u6570";
        }
        if (n <= 0) {
            return "\u672c\u56de\u5408\u4e0d\u53ef\u7528";
        }
        return "\u672c\u56de\u5408\u5269 " + this.skillUsesLeft() + "/" + n + " \u6b21";
    }

    String passiveText() {
        StringBuilder stringBuilder = new StringBuilder();
        for (SkillInfo skillInfo : this.skills()) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append("\u3000");
            }
            stringBuilder.append(skillInfo.tag()).append("\u3010").append(skillInfo.name).append("\u3011").append(skillInfo.desc);
        }
        return stringBuilder.toString();
    }

    String skillNamesText() {
        StringBuilder stringBuilder = new StringBuilder();
        for (SkillInfo skillInfo : this.skills()) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(" \u00b7 ");
            }
            stringBuilder.append("\u3010").append(skillInfo.name).append("\u3011");
        }
        return stringBuilder.toString();
    }

    @Override
    void beginTurn() {
        super.beginTurn();
        this.skillUsesThisTurn = 0;
    }

    void onBattleStart(Battle battle) {
        if (this.battleStartHeal > 0) {
            int n = this.hp;
            this.heal(this.battleStartHeal);
            battle.log.info("  " + this.name + " \u6218\u6597\u5f00\u59cb\u56de\u590d " + (this.hp - n) + " \u70b9\u751f\u547d\uff08" + this.hp + "/" + this.maxHp + "\uff09");
        }
    }

    int normalTurnDrawCount() {
        return Math.max(0, this.drawPerTurn);
    }

    int turnStartDrawBonus() {
        return 0;
    }

    void endPhaseSkill(Battle battle) {
    }

    void afterPlay(Battle battle, Card card, Card card2) {
    }

    void afterLoseCards(Battle battle, String string, int n) {
    }

    void onDamageDealt(Battle battle, Actor actor, int n) {
    }

    void onTurnBeginHook(Battle battle) {
    }
}

