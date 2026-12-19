/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardLibrary;
import cardgame.CardMotion;
import cardgame.CardPool;
import cardgame.CardType;
import cardgame.DeckSpec;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.Hit;
import cardgame.Log;
import cardgame.Settings;
import cardgame.Special;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

abstract class Actor {
    final String name;
    final DeckSpec deck;
    final Random rnd;
    int maxHp;
    int hp;
    final List<Card> hand = new ArrayList<Card>();
    private boolean trackCardMotions;
    private final List<CardMotion> cardMotions = new ArrayList<CardMotion>();
    private final Map<StatusType, Integer> statuses = new EnumMap<StatusType, Integer>(StatusType.class);
    CardPool pool;
    int blockPoints = 0;
    int nextTurnBlock = 0;
    int nextAttackPotionBonus = 0;
    int potionRegenTurns = 0;
    int potionAttackReduction = 0;
    private final List<Card> masterDeck = new ArrayList<Card>();
    private final List<Card> drawPile = new ArrayList<Card>();
    private final List<Card> discardPile = new ArrayList<Card>();
    private boolean starterDeckMode = false;
    int attackCap = 2;
    int functionCap = 2;
    int drawPerTurn = 3;
    int flatDamageBonus = 0;
    int blockPerBattle = 0;
    boolean blockExpireArmed = false;
    int startingHand = 3;
    boolean openingTurnDone = false;
    int discardBias = 1;
    int handLimitBonus = 0;
    int statusStackLimit = 0;
    int passiveAttackCap = 0;
    int passiveHandLimit = 0;
    int cardDamageBonus = 0;
    int potionDamageBonus = 0;
    boolean doubleNextAttack = false;
    boolean blockAllNext = false;
    Card lastPlayed = null;
    Card equipArmor = null;
    Card equipWeapon = null;
    int bodyArmorCharges = 0;
    int repeaterTurns = 0;
    boolean bowUsedThisTurn = false;
    boolean skipDrawNextTurn = false;
    int regenTurns = 0;
    int regenPerTurn = 0;
    int endDiscardPending = 0;
    boolean nextHitBecomesHeal = false;
    int turnAttackCapBonus = 0;
    int turnFunctionCapBonus = 0;
    boolean freePlayThisTurn = false;
    int turnDamageBonus = 0;
    boolean noMoreCardsThisTurn = false;
    boolean skipDiscardThisTurn = false;
    boolean sevenUsed = false;
    int mythicSlots = 0;
    int battleHandDelta = 0;
    int battleAttackDelta = 0;
    int battleFunctionDelta = 0;
    final List<Integer> debts = new ArrayList<Integer>();
    int playedAttacks = 0;
    int playedFunctions = 0;
    int playedTotal = 0;
    int attackBonus = 0;
    int poisonGuardTurns;
    int cicadaDraws;
    int ironDoorTurns;
    boolean rigidityActive;
    boolean frozenTurn;
    boolean parryReady;
    Actor poisonSource;

    synchronized void trackCardMotions() {
        this.trackCardMotions = true;
        this.cardMotions.clear();
    }

    synchronized void recordCardMotion(Card card, CardMotion.Kind kind) {
        if (this.trackCardMotions) {
            this.cardMotions.add(new CardMotion(card, kind));
        }
    }

    synchronized List<CardMotion> drainCardMotions() {
        ArrayList<CardMotion> arrayList = new ArrayList<CardMotion>(this.cardMotions);
        this.cardMotions.clear();
        return arrayList;
    }

    Actor(String string, int n, DeckSpec deckSpec, Random random) {
        this.name = string;
        this.maxHp = n;
        this.hp = n;
        this.deck = deckSpec;
        this.rnd = random;
    }

    int effectiveAttackCap() {
        int n = this.attackCap + this.passiveAttackCap + this.turnAttackCapBonus + this.battleAttackDelta;
        if (this.repeaterTurns > 0 && this.equipWeapon != null && this.equipWeapon.equipEffect == EquipEffect.REPEATER) {
            n += this.equipWeapon.equipAmount;
        }
        return n;
    }

    int effectiveFunctionCap() {
        return this.functionCap + this.turnFunctionCapBonus + this.battleFunctionDelta;
    }

    int effectiveStatus(StatusType statusType) {
        return this.rigidityActive && statusType.negative() ? 0 : this.statusOf(statusType);
    }

    boolean canPlay(Card card) {
        if (this.noMoreCardsThisTurn || this.frozenTurn) {
            return false;
        }
        if ("086".equals(card.id) && !this.freePlayThisTurn && this.playedFunctions >= this.effectiveFunctionCap()) {
            return false;
        }
        if ("052".equals(card.id) && this.equipWeapon == null) {
            return false;
        }
        if ("053".equals(card.id)) {
            return this.playedAttacks < this.effectiveAttackCap();
        }
        if (card.slotFree || this.freePlayThisTurn) {
            return true;
        }
        if (card.type == CardType.ATTACK) {
            if (this.hasEquipEffect(EquipEffect.HERMES_FEATHER)) {
                return true;
            }
            return this.effectiveAttackCap() - this.playedAttacks >= ("054".equals(card.id) && !this.sevenUsed ? 2 : 1);
        }
        return this.playedFunctions < this.effectiveFunctionCap();
    }

    String slotSummary() {
        return "\u653b\u51fb " + Math.max(0, this.effectiveAttackCap() - this.playedAttacks) + " | \u529f\u80fd " + Math.max(0, this.effectiveFunctionCap() - this.playedFunctions);
    }

    void equip(Card card) {
        if (card == null || card.equip == EquipKind.NONE) {
            return;
        }
        if (card.equip == EquipKind.ARMOR) {
            if (this.equipArmor != null && this.equipArmor.equipEffect == EquipEffect.BODY_ARMOR) {
                this.bodyArmorCharges = 0;
            }
            this.poisonGuardTurns = card.equipEffect == EquipEffect.POISON_GUARD ? card.equipAmount + 1 : 0;
            this.cicadaDraws = 0;
            this.ironDoorTurns = card.equipEffect == EquipEffect.IRON_DOOR ? card.equipAmount : 0;
            this.equipArmor = card;
            if (card.equipEffect == EquipEffect.BODY_ARMOR) {
                this.bodyArmorCharges = card.equipAmount;
            }
        } else {
            if (this.equipWeapon != null && this.equipWeapon.equipEffect == EquipEffect.REPEATER) {
                this.repeaterTurns = 0;
            }
            this.equipWeapon = card;
            if (card.equipEffect == EquipEffect.REPEATER) {
                this.repeaterTurns = 2;
            }
        }
    }

    Card unequip(EquipKind equipKind) {
        if (equipKind == EquipKind.ARMOR) {
            Card card = this.equipArmor;
            this.equipArmor = null;
            this.poisonGuardTurns = 0;
            this.cicadaDraws = 0;
            this.ironDoorTurns = 0;
            return card;
        }
        Card card = this.equipWeapon;
        this.equipWeapon = null;
        return card;
    }

    Card equipped(EquipKind equipKind) {
        return equipKind == EquipKind.ARMOR ? this.equipArmor : this.equipWeapon;
    }

    boolean hasEquipEffect(EquipEffect equipEffect) {
        return this.equipArmor != null && this.equipArmor.equipEffect == equipEffect || this.equipWeapon != null && this.equipWeapon.equipEffect == equipEffect;
    }

    int equipAmount(EquipEffect equipEffect) {
        if (this.equipArmor != null && this.equipArmor.equipEffect == equipEffect) {
            return this.equipArmor.equipAmount;
        }
        if (this.equipWeapon != null && this.equipWeapon.equipEffect == equipEffect) {
            return this.equipWeapon.equipAmount;
        }
        return 0;
    }

    String equipSummary() {
        String string = this.equipArmor == null ? "\u7a7a" : this.equipArmor.name;
        String string2 = this.equipWeapon == null ? "\u7a7a" : this.equipWeapon.name;
        return "\u76d4\u7532 " + string + " / \u6b66\u5668 " + string2;
    }

    int equipReduceIncoming(int n, boolean bl) {
        int n2 = n;
        if (this.bodyArmorCharges > 0) {
            n2 = Math.max(0, n2 - this.equipAmount(EquipEffect.BODY_ARMOR));
            if (bl) {
                --this.bodyArmorCharges;
            }
        }
        if (n2 > 5 && this.hasEquipEffect(EquipEffect.HERMIT_MASK)) {
            n2 = Math.max(0, n2 - this.equipAmount(EquipEffect.HERMIT_MASK));
        }
        if (this.hasEquipEffect(EquipEffect.FULL_PLATE)) {
            n2 = Math.max(0, n2 - this.equipAmount(EquipEffect.FULL_PLATE));
        }
        return n2;
    }

    private boolean equipDodge(boolean bl) {
        int n = this.equipAmount(EquipEffect.WINDBREAKER);
        if (bl) {
            n += this.equipAmount(EquipEffect.STRAW_SHOES) + this.equipAmount(EquipEffect.BIRD_NEST);
        }
        return n > 0 && this.rnd.nextInt(100) < n;
    }

    boolean hasDodgeEquip() {
        return this.equipAmount(EquipEffect.STRAW_SHOES) + this.equipAmount(EquipEffect.BIRD_NEST) + this.equipAmount(EquipEffect.WINDBREAKER) > 0;
    }

    void beginTurn() {
        int n;
        int n2;
        boolean bl = this.rigidityActive = this.statusOf(StatusType.RIGIDITY) > 0;
        if (this.rigidityActive) {
            this.statuses.put(StatusType.RIGIDITY, this.statusOf(StatusType.RIGIDITY) - 1);
        }
        boolean bl2 = this.frozenTurn = this.effectiveStatus(StatusType.FROZEN) > 0;
        if (this.frozenTurn) {
            this.statuses.put(StatusType.FROZEN, this.statusOf(StatusType.FROZEN) - 1);
        }
        if (this.poisonGuardTurns > 0) {
            --this.poisonGuardTurns;
        }
        for (n2 = this.debts.size() - 1; n2 >= 0; --n2) {
            ++this.battleHandDelta;
            --this.battleAttackDelta;
            --this.battleFunctionDelta;
            n = this.debts.get(n2) - 1;
            if (n == 0) {
                this.debts.remove(n2);
                continue;
            }
            this.debts.set(n2, n);
        }
        this.playedAttacks = 0;
        this.playedFunctions = 0;
        this.playedTotal = 0;
        this.attackBonus = this.flatDamageBonus;
        if (this.blockExpireArmed) {
            this.blockPoints = 0;
        } else {
            this.blockExpireArmed = true;
        }
        this.blockPoints += this.nextTurnBlock;
        this.nextTurnBlock = 0;
        this.nextAttackPotionBonus = 0;
        this.potionAttackReduction = 0;
        if (this.potionRegenTurns > 0) {
            this.heal(4);
            --this.potionRegenTurns;
        }
        this.bowUsedThisTurn = false;
        if (this.equipArmor != null && this.equipArmor.equipEffect == EquipEffect.CHAIN_MAIL) {
            this.blockPoints += this.equipArmor.equipAmount;
        }
        if (this.hasEquipEffect(EquipEffect.IRON_DOOR) && this.ironDoorTurns > 0) {
            if (this.blockPoints == 0) {
                this.blockPoints += 5;
            }
            if (--this.ironDoorTurns == 0) {
                this.unequip(EquipKind.ARMOR);
            }
        }
        if (this.repeaterTurns > 0) {
            --this.repeaterTurns;
        }
        if (this.regenTurns > 0) {
            this.heal(this.regenPerTurn);
            --this.regenTurns;
        }
        this.turnAttackCapBonus = 0;
        this.turnFunctionCapBonus = 0;
        this.turnDamageBonus = 0;
        this.freePlayThisTurn = false;
        this.noMoreCardsThisTurn = false;
        this.skipDiscardThisTurn = false;
        if (this.hasEquipEffect(EquipEffect.ANUBIS_SCALE) && Math.abs((n2 = this.drawPile.size()) - (n = this.discardPile.size())) <= 2) {
            this.freePlayThisTurn = true;
        }
    }

    void clearTemporaryEquipment() {
        if (this.equipArmor != null && this.equipArmor.battleTemporary) {
            this.equipArmor = null;
            this.bodyArmorCharges = 0;
        }
        if (this.equipWeapon != null && this.equipWeapon.battleTemporary) {
            this.equipWeapon = null;
            this.repeaterTurns = 0;
        }
    }

    Card persistentEquipment(EquipKind equipKind) {
        Card card = this.equipped(equipKind);
        return card != null && card.battleTemporary ? null : card;
    }

    void resetBattleState() {
        this.poisonGuardTurns = 0;
        this.cicadaDraws = 0;
        this.ironDoorTurns = 0;
        this.rigidityActive = false;
        this.frozenTurn = false;
        this.parryReady = false;
        this.poisonSource = null;
        this.sevenUsed = false;
        this.mythicSlots = 0;
        this.battleHandDelta = 0;
        this.battleAttackDelta = 0;
        this.battleFunctionDelta = 0;
        this.debts.clear();
        this.drainCardMotions();
        this.equipArmor = null;
        this.equipWeapon = null;
        this.statuses.clear();
        this.hand.clear();
        this.blockPoints = this.blockPerBattle;
        this.potionRegenTurns = 0;
        this.potionAttackReduction = 0;
        this.nextTurnBlock = 0;
        this.nextAttackPotionBonus = 0;
        this.blockExpireArmed = false;
        this.doubleNextAttack = false;
        this.blockAllNext = false;
        this.lastPlayed = null;
        this.potionDamageBonus = 0;
        this.bodyArmorCharges = 0;
        this.repeaterTurns = 0;
        this.bowUsedThisTurn = false;
        this.skipDrawNextTurn = false;
        this.regenTurns = 0;
        this.regenPerTurn = 0;
        this.endDiscardPending = 0;
        this.openingTurnDone = false;
        this.nextHitBecomesHeal = false;
        this.turnAttackCapBonus = 0;
        this.turnFunctionCapBonus = 0;
        this.turnDamageBonus = 0;
        this.freePlayThisTurn = false;
        this.noMoreCardsThisTurn = false;
        this.skipDiscardThisTurn = false;
    }

    int statusOf(StatusType statusType) {
        Integer n = this.statuses.get((Object)statusType);
        return n == null ? 0 : n;
    }

    int statusLimit() {
        return this.statusStackLimit > 0 ? this.statusStackLimit : Settings.statusCap;
    }

    int statusLimit(StatusType statusType) {
        if (!statusType.negative()) {
            return 999;
        }
        return statusType == StatusType.POISON ? this.statusLimit() : (this.statusStackLimit > 0 ? this.statusStackLimit : 999);
    }

    void addStatus(StatusType statusType, int n) {
        if (statusType == StatusType.POISON && this.poisonGuardTurns > 0 && this.hasEquipEffect(EquipEffect.POISON_GUARD)) {
            return;
        }
        if (n <= 0) {
            return;
        }
        int n2 = this.statusOf(statusType) + n;
        if (n2 > this.statusLimit(statusType)) {
            n2 = this.statusLimit(statusType);
        }
        this.statuses.put(statusType, n2);
    }

    void doubleStatuses() {
        for (StatusType statusType : StatusType.values()) {
            int n = this.statusOf(statusType);
            if (!statusType.negative() || n <= 0) continue;
            int n2 = Math.min(this.statusLimit(statusType), n * 2);
            this.statuses.put(statusType, n2);
        }
    }

    void decayStatuses() {
        int n;
        int n2;
        if (this.rigidityActive) {
            return;
        }
        int n3 = this.statusOf(StatusType.VULNERABLE);
        if (n3 > 0) {
            this.statuses.put(StatusType.VULNERABLE, n3 - 1);
        }
        if ((n2 = this.statusOf(StatusType.POISON)) > 0) {
            this.statuses.put(StatusType.POISON, n2 - 1);
        }
        if (Settings.weakenDecays && (n = this.statusOf(StatusType.WEAKEN)) > 0) {
            this.statuses.put(StatusType.WEAKEN, n - 1);
        }
    }

    int clearNegativeStatuses() {
        int n = 0;
        for (StatusType statusType : StatusType.values()) {
            if (!statusType.negative() || this.statusOf(statusType) <= 0) continue;
            this.statuses.put(statusType, 0);
            ++n;
        }
        return n;
    }

    String statusText() {
        StringBuilder stringBuilder = new StringBuilder();
        for (StatusType statusType : StatusType.values()) {
            if (this.statusOf(statusType) <= 0) continue;
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(statusType.cn).append(this.statusOf(statusType));
        }
        if (this.blockPoints > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append("\u683c\u6321").append(this.blockPoints);
        }
        return stringBuilder.length() == 0 ? "\u2014" : stringBuilder.toString();
    }

    String pendingPotionText() {
        Object object;
        Object object2 = object = this.nextAttackPotionBonus > 0 ? "\u84c4\u529b+" + this.nextAttackPotionBonus : "";
        if (this.nextTurnBlock > 0) {
            object = (String)object + (((String)object).isEmpty() ? "" : " \u00b7 ") + "\u540e\u63f4" + this.nextTurnBlock;
        }
        if (this.potionRegenTurns > 0) {
            object = (String)object + (((String)object).isEmpty() ? "" : " \u00b7 ") + "\u518d\u751f" + this.potionRegenTurns;
        }
        if (this.potionAttackReduction > 0) {
            object = (String)object + (((String)object).isEmpty() ? "" : " \u00b7 ") + "\u94c1\u76ae" + this.potionAttackReduction;
        }
        return object;
    }

    void heal(int n) {
        if (n <= 0) {
            return;
        }
        this.hp = Math.min(this.maxHp, this.hp + n);
    }

    boolean isDead() {
        return this.hp <= 0;
    }

    int handLimit() {
        return Math.max(0, 5 + this.handLimitBonus + this.passiveHandLimit + this.battleHandDelta);
    }

    int rawAttack(int n) {
        return (int)Math.floor(this.attackPower(n));
    }

    double attackPower(int n) {
        return this.damagePower(n, true);
    }

    double damagePower(int n, boolean bl) {
        double d = Math.max(0, n + this.attackBonus + this.cardDamageBonus + this.potionDamageBonus + this.turnDamageBonus + this.equipAmount(EquipEffect.VIRTUE_BOOK));
        if (bl && this.hasEquipEffect(EquipEffect.HERMES_FEATHER)) {
            d = Math.ceil(d / 2.0);
        }
        if (bl && this.effectiveStatus(StatusType.WEAKEN) > 0) {
            d *= (double)(100 - Settings.weakDamagePercent) / 100.0;
        }
        return d;
    }

    int abilityDamage(int n) {
        return Math.max(0, n + this.equipAmount(EquipEffect.VIRTUE_BOOK));
    }

    int incomingAttackDamage(double d) {
        return Math.max(0, (int)Math.floor(d * (this.effectiveStatus(StatusType.VULNERABLE) > 0 ? 1.5 : 1.0)));
    }

    Hit previewAttack(double d) {
        return this.resolveIncoming(d, true, false);
    }

    Hit previewEffectDamage(double d) {
        return this.resolveIncoming(d, false, false);
    }

    Hit receiveAttack(double d) {
        return this.resolveIncoming(d, true, true);
    }

    Hit receiveEffectDamage(double d) {
        return this.resolveIncoming(d, false, true);
    }

    Hit receivePiercingAttack(double d) {
        return this.receiveDirect(this.incomingAttackDamage(d));
    }

    private Hit resolveIncoming(double d, boolean bl, boolean bl2) {
        int n;
        int n2 = n = bl ? this.incomingAttackDamage(d) : Math.max(0, (int)Math.floor(d));
        if (n == 0) {
            return new Hit(0, 0);
        }
        if (this.nextHitBecomesHeal) {
            if (bl2) {
                this.nextHitBecomesHeal = false;
                this.heal(n);
            }
            return new Hit(0, 0);
        }
        if (this.hasEquipEffect(EquipEffect.VERDICT_SHIELD) && n <= this.equipAmount(EquipEffect.VERDICT_SHIELD)) {
            return new Hit(0, n);
        }
        if (bl2 && this.equipDodge(bl)) {
            return new Hit(0, n);
        }
        n = this.equipReduceIncoming(n, bl2);
        if (bl) {
            n = Math.max(0, n - this.potionAttackReduction);
        }
        if (this.blockAllNext) {
            if (bl2) {
                this.blockAllNext = false;
            }
            return new Hit(0, n);
        }
        int n3 = Math.min(n, this.blockPoints);
        int n4 = Math.max(0, n - n3);
        if (bl2) {
            this.blockPoints -= n3;
            this.hp = Math.max(0, this.hp - n4);
        }
        return new Hit(n4, n3);
    }

    Hit receiveDirect(int n) {
        int n2 = Math.max(0, n);
        this.hp = Math.max(0, this.hp - n2);
        return new Hit(n2, 0);
    }

    boolean tryDeathWard(Log log) {
        for (int i = 0; i < this.hand.size(); ++i) {
            if (this.hand.get((int)i).special != Special.DEATHWARD) continue;
            this.hand.remove(i);
            this.hp = 10;
            log.info("  \u2605 " + this.name + " \u89e6\u53d1\u3010\u4e0d\u6b7b\u56fe\u817e\u3011\uff1a\u751f\u547d\u8bbe\u4e3a 10\uff0c\u56fe\u817e\u9500\u6bc1");
            return true;
        }
        return false;
    }

    int poisonTickDamage() {
        if (this.poisonGuardTurns > 0 && this.hasEquipEffect(EquipEffect.POISON_GUARD)) {
            return 0;
        }
        int n = this.effectiveStatus(StatusType.POISON);
        if (n <= 0) {
            return 0;
        }
        return Settings.poisonDamage(this.maxHp, n);
    }

    Hit receivePoisonDamage(int n) {
        if (this.hasEquipEffect(EquipEffect.WINDBREAKER) && this.equipDodge(false)) {
            return new Hit(0, n);
        }
        return this.receiveDirect(n);
    }

    void shuffleDiscardIntoDraw() {
        this.drawPile.addAll(this.discardPile);
        this.discardPile.clear();
        Collections.shuffle(this.drawPile, this.rnd);
    }

    boolean starterDeckMode() {
        return this.starterDeckMode;
    }

    void enableStarterDeck(List<Card> list) {
        this.masterDeck.clear();
        for (Card card : list) {
            if (card == null || card.battleTemporary) continue;
            this.masterDeck.add(card);
        }
        this.starterDeckMode = true;
    }

    void beginDeckBattle() {
        this.drawPile.clear();
        this.drawPile.addAll(this.masterDeck);
        this.discardPile.clear();
        this.hand.clear();
        Collections.shuffle(this.drawPile, this.rnd);
    }

    void swapPiles() {
        ArrayList<Card> arrayList = new ArrayList<Card>(this.drawPile);
        this.drawPile.clear();
        this.drawPile.addAll(this.discardPile);
        this.discardPile.clear();
        this.discardPile.addAll(arrayList);
    }

    void insertDrawCard(Card card) {
        this.drawPile.add(this.rnd.nextInt(this.drawPile.size() + 1), card);
    }

    Card takeRandomAttack() {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < this.drawPile.size(); ++i) {
            if (this.drawPile.get((int)i).type != CardType.ATTACK) continue;
            arrayList.add(i);
        }
        return arrayList.isEmpty() ? null : this.drawPile.remove((Integer)arrayList.get(this.rnd.nextInt(arrayList.size())));
    }

    void discardCard(Card card) {
        if (this.starterDeckMode && card != null) {
            this.discardPile.add(card);
        }
    }

    List<Card> drawPileView() {
        return new ArrayList<Card>(this.drawPile);
    }

    List<Card> discardPileView() {
        return new ArrayList<Card>(this.discardPile);
    }

    List<Card> takeFromDiscardPile(int n) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        while (arrayList.size() < n && !this.discardPile.isEmpty()) {
            arrayList.add(this.discardPile.remove(this.discardPile.size() - 1));
        }
        for (int i = 0; i < arrayList.size(); ++i) {
            this.hand.add((Card)arrayList.get(i));
        }
        return arrayList;
    }

    List<Card> topOfDrawPile(int n) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        for (int i = 0; i < n && i < this.drawPile.size(); ++i) {
            arrayList.add(this.drawPile.get(this.drawPile.size() - 1 - i));
        }
        return arrayList;
    }

    List<Card> millTopOfDrawPile(int n) {
        ArrayList<Card> arrayList = new ArrayList<Card>();
        while (arrayList.size() < n && !this.drawPile.isEmpty()) {
            Card card = this.drawPile.remove(this.drawPile.size() - 1);
            if (this.starterDeckMode) {
                this.discardPile.add(card);
            }
            arrayList.add(card);
        }
        return arrayList;
    }

    StatusType clearOneNegativeStatus(StatusType statusType) {
        StatusType statusType2 = null;
        if (statusType != null && statusType.negative() && this.statusOf(statusType) > 0) {
            statusType2 = statusType;
        } else {
            for (StatusType statusType3 : StatusType.values()) {
                if (!statusType3.negative() || this.statusOf(statusType3) <= 0 || statusType2 != null && this.statusOf(statusType3) <= this.statusOf(statusType2)) continue;
                statusType2 = statusType3;
            }
        }
        if (statusType2 == null) {
            return null;
        }
        this.statuses.put(statusType2, 0);
        return statusType2;
    }

    List<Card> masterDeckView() {
        return new ArrayList<Card>(this.masterDeck);
    }

    boolean upgradeMasterDeckCard(int n) {
        if (n < 0 || n >= this.masterDeck.size()) {
            return false;
        }
        Card card = this.masterDeck.get(n);
        Card card2 = CardLibrary.upgraded(card);
        if (card2 == card) {
            return false;
        }
        this.masterDeck.set(n, card2);
        return true;
    }

    void addCardToMasterDeck(Card card) {
        if (card != null && !card.battleTemporary) {
            this.masterDeck.add(card);
        }
    }

    boolean removeMasterDeckCard(int n) {
        if (n < 0 || n >= this.masterDeck.size()) {
            return false;
        }
        this.masterDeck.remove(n);
        return true;
    }

    private void reshuffleDiscardIntoDraw() {
        if (this.discardPile.isEmpty()) {
            return;
        }
        this.drawPile.addAll(this.discardPile);
        this.discardPile.clear();
        Collections.shuffle(this.drawPile, this.rnd);
    }

    void drawCards(int n) {
        for (int i = 0; i < n; ++i) {
            Card card;
            if (!this.starterDeckMode) {
                card = this.pool.draw();
                this.hand.add(card);
                this.recordCardMotion(card, CardMotion.Kind.DRAW);
                continue;
            }
            if (this.drawPile.isEmpty()) {
                this.reshuffleDiscardIntoDraw();
            }
            if (this.drawPile.isEmpty()) break;
            card = this.drawPile.remove(this.drawPile.size() - 1);
            this.hand.add(card);
            this.recordCardMotion(card, CardMotion.Kind.DRAW);
        }
    }
}

