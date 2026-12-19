/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardRarity;
import cardgame.CardRulesText;
import cardgame.CardType;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.Special;

final class Card {
    final int nextUseDamageBonus;
    private final Card beforeEnhancement;
    final String name;
    final CardType type;
    final int damage;
    final int poison;
    final int weaken;
    final int draw;
    final int heal;
    final boolean cleanse;
    final int block;
    final Special special;
    final boolean slotFree;
    final String id;
    final CardRarity rarity;
    final EquipKind equip;
    final EquipEffect equipEffect;
    final int equipAmount;
    final int selfDamage;
    final int regen;
    final int regenTurns;
    final boolean skipDraw;
    final int stripBlock;
    final int endDiscard;
    final String spawnId;
    final int spawnToHand;
    final int spawnToDiscard;
    final int dmgIfFoeUnblocked;
    final int dmgIfNoAttackInHand;
    final int hits;
    final int rampStep;
    final int rampCap;
    final boolean nextHitBecomesHeal;
    final boolean tripleFoeDebuffs;
    final boolean destroyAfterUse;
    final boolean slotBoostThisTurn;
    final boolean swapPiles;
    final boolean lockPlayThisTurn;
    final boolean skipDiscardThisTurn;
    final boolean token;
    final boolean battleTemporary;

    boolean destroysOnUse() {
        return this.type != CardType.EQUIPMENT && (this.restoresHp() || this.destroyAfterUse);
    }

    boolean restoresHp() {
        return this.heal > 0 || this.regen > 0 && this.regenTurns > 0 || this.cleanse;
    }

    private Card(String string, CardType cardType, int n, int n2, int n3, int n4, int n5, boolean bl) {
        this(string, cardType, n, n2, n3, n4, n5, bl, 0, Special.NONE, false);
    }

    private Card(String string, CardType cardType, int n, int n2, int n3, int n4, int n5, boolean bl, int n6, Special special, boolean bl2) {
        this.name = string;
        this.type = cardType;
        this.damage = n;
        this.poison = n2;
        this.weaken = n3;
        this.draw = n4;
        this.heal = n5;
        this.cleanse = bl;
        this.block = n6;
        this.special = special;
        this.slotFree = bl2 || special == Special.FLASH;
        this.id = "";
        this.rarity = null;
        this.equip = EquipKind.NONE;
        this.equipEffect = EquipEffect.NONE;
        this.equipAmount = 0;
        this.selfDamage = 0;
        this.regen = 0;
        this.regenTurns = 0;
        this.skipDraw = false;
        this.stripBlock = 0;
        this.endDiscard = 0;
        this.spawnId = "";
        this.spawnToHand = 0;
        this.spawnToDiscard = 0;
        this.dmgIfFoeUnblocked = 0;
        this.dmgIfNoAttackInHand = 0;
        this.hits = 1;
        this.rampStep = 0;
        this.rampCap = 0;
        this.nextHitBecomesHeal = false;
        this.tripleFoeDebuffs = false;
        this.destroyAfterUse = false;
        this.slotBoostThisTurn = false;
        this.swapPiles = false;
        this.lockPlayThisTurn = false;
        this.skipDiscardThisTurn = false;
        this.token = false;
        this.battleTemporary = false;
        this.nextUseDamageBonus = 0;
        this.beforeEnhancement = null;
    }

    private Card(Builder builder) {
        this.name = builder.name;
        this.type = builder.type;
        this.damage = builder.damage;
        this.poison = builder.poison;
        this.weaken = builder.weaken;
        this.draw = builder.draw;
        this.heal = builder.heal;
        this.cleanse = builder.cleanse;
        this.block = builder.block;
        this.special = builder.special;
        this.slotFree = builder.slotFree || builder.special == Special.FLASH || builder.type == CardType.EQUIPMENT;
        this.id = builder.id;
        this.rarity = builder.rarity;
        this.equip = builder.equip;
        this.equipEffect = builder.equipEffect;
        this.equipAmount = builder.equipAmount;
        this.selfDamage = builder.selfDamage;
        this.regen = builder.regen;
        this.regenTurns = builder.regenTurns;
        this.skipDraw = builder.skipDraw;
        this.stripBlock = builder.stripBlock;
        this.endDiscard = builder.endDiscard;
        this.spawnId = builder.spawnId;
        this.spawnToHand = builder.spawnToHand;
        this.spawnToDiscard = builder.spawnToDiscard;
        this.dmgIfFoeUnblocked = builder.dmgIfFoeUnblocked;
        this.dmgIfNoAttackInHand = builder.dmgIfNoAttackInHand;
        this.hits = builder.hits;
        this.rampStep = builder.rampStep;
        this.rampCap = builder.rampCap;
        this.nextHitBecomesHeal = builder.nextHitBecomesHeal;
        this.tripleFoeDebuffs = builder.tripleFoeDebuffs;
        this.destroyAfterUse = builder.destroyAfterUse;
        this.slotBoostThisTurn = builder.slotBoostThisTurn;
        this.swapPiles = builder.swapPiles;
        this.lockPlayThisTurn = builder.lockPlayThisTurn;
        this.skipDiscardThisTurn = builder.skipDiscardThisTurn;
        this.token = builder.token;
        this.battleTemporary = false;
        this.nextUseDamageBonus = 0;
        this.beforeEnhancement = null;
    }

    private Card(Card card, boolean bl) {
        this(card, bl, false);
    }

    private Card(Card card, boolean bl, boolean bl2) {
        this(card, bl, bl2, card.nextUseDamageBonus, card.beforeEnhancement);
    }

    private Card(Card card, boolean bl, boolean bl2, int n, Card card2) {
        this.nextUseDamageBonus = n;
        this.beforeEnhancement = card2;
        this.name = card.name;
        this.type = card.type;
        this.damage = card.damage;
        this.poison = card.poison;
        this.weaken = card.weaken;
        this.draw = card.draw;
        this.heal = card.heal;
        this.cleanse = card.cleanse;
        this.block = card.block;
        this.special = card.special;
        this.slotFree = bl2 || card.slotFree || card.special == Special.FLASH || card.type == CardType.EQUIPMENT;
        this.id = card.id;
        this.rarity = card.rarity;
        this.equip = card.equip;
        this.equipEffect = card.equipEffect;
        this.equipAmount = card.equipAmount;
        this.selfDamage = card.selfDamage;
        this.regen = card.regen;
        this.regenTurns = card.regenTurns;
        this.skipDraw = card.skipDraw;
        this.stripBlock = card.stripBlock;
        this.endDiscard = card.endDiscard;
        this.spawnId = card.spawnId;
        this.spawnToHand = card.spawnToHand;
        this.spawnToDiscard = card.spawnToDiscard;
        this.dmgIfFoeUnblocked = card.dmgIfFoeUnblocked;
        this.dmgIfNoAttackInHand = card.dmgIfNoAttackInHand;
        this.hits = card.hits;
        this.rampStep = card.rampStep;
        this.rampCap = card.rampCap;
        this.nextHitBecomesHeal = card.nextHitBecomesHeal;
        this.tripleFoeDebuffs = card.tripleFoeDebuffs;
        this.destroyAfterUse = card.destroyAfterUse;
        this.slotBoostThisTurn = card.slotBoostThisTurn;
        this.swapPiles = card.swapPiles;
        this.lockPlayThisTurn = card.lockPlayThisTurn;
        this.skipDiscardThisTurn = card.skipDiscardThisTurn;
        this.token = card.token;
        this.battleTemporary = bl;
    }

    Card sharpenedCopy(int n) {
        return new Card(this, this.battleTemporary, false, this.nextUseDamageBonus + n, this.afterEnhancement());
    }

    Card afterEnhancement() {
        if (this.beforeEnhancement == null) {
            return this;
        }
        Card card = this.beforeEnhancement;
        if (card.battleTemporary != this.battleTemporary || card.slotFree != this.slotFree) {
            return new Card(card, this.battleTemporary, this.slotFree);
        }
        return card;
    }

    Card temporaryCopy() {
        return new Card(this, true);
    }

    Card temporaryFreeCopy() {
        return new Card(this, true, true);
    }

    static Builder build(String string, CardType cardType) {
        return new Builder(string, cardType);
    }

    static Card equipment(String string, CardRarity cardRarity, String string2, EquipKind equipKind, EquipEffect equipEffect, int n) {
        return Card.build(string2, CardType.EQUIPMENT).id(string).rarity(cardRarity).equip(equipKind, equipEffect, n).build();
    }

    static Card of(String string, CardType cardType, int n, int n2, int n3, int n4, int n5, boolean bl, int n6, Special special) {
        return new Card(string, cardType, n, n2, n3, n4, n5, bl, n6, special, false);
    }

    static Card attack(String string, int n) {
        return new Card(string, CardType.ATTACK, n, 0, 0, 0, 0, false);
    }

    static Card poison(String string, int n) {
        return new Card(string, CardType.FUNCTION, 0, n, 0, 0, 0, false);
    }

    static Card weaken(String string, int n) {
        return new Card(string, CardType.FUNCTION, 0, 0, n, 0, 0, false);
    }

    static Card draw(String string, int n) {
        return new Card(string, CardType.FUNCTION, 0, 0, 0, n, 0, false);
    }

    static Card heal(String string, int n) {
        return new Card(string, CardType.FUNCTION, 0, 0, 0, 0, n, false);
    }

    boolean isDebuff() {
        return this.poison > 0 || this.weaken > 0;
    }

    boolean targetsFoe() {
        return this.damage > 0 || this.type == CardType.ATTACK || this.isDebuff() || this.special == Special.DISASTER || this.stripBlock > 0;
    }

    String effectText() {
        return CardRulesText.describe(this);
    }

    String faceText() {
        return CardRulesText.face(this);
    }

    String label() {
        return this.name + "(" + this.type.cn + ")";
    }

    String fullText() {
        return this.label() + "\uff1a" + this.effectText();
    }

    static final class Builder {
        private final String name;
        private final CardType type;
        private String id = "";
        private CardRarity rarity = CardRarity.COMMON;
        private int damage;
        private int poison;
        private int weaken;
        private int draw;
        private int heal;
        private boolean cleanse;
        private int block;
        private Special special = Special.NONE;
        private boolean slotFree;
        private EquipKind equip = EquipKind.NONE;
        private EquipEffect equipEffect = EquipEffect.NONE;
        private int equipAmount;
        private int selfDamage;
        private int regen;
        private int regenTurns;
        private boolean skipDraw;
        private int stripBlock;
        private int endDiscard;
        private String spawnId = "";
        private int spawnToHand;
        private int spawnToDiscard;
        private int dmgIfFoeUnblocked;
        private int dmgIfNoAttackInHand;
        private int hits = 1;
        private int rampStep;
        private int rampCap;
        private boolean nextHitBecomesHeal;
        private boolean tripleFoeDebuffs;
        private boolean destroyAfterUse;
        private boolean slotBoostThisTurn;
        private boolean swapPiles;
        private boolean lockPlayThisTurn;
        private boolean skipDiscardThisTurn;
        private boolean token;

        Builder(String string, CardType cardType) {
            this.name = string;
            this.type = cardType;
        }

        Builder id(String string) {
            this.id = string;
            return this;
        }

        Builder rarity(CardRarity cardRarity) {
            this.rarity = cardRarity;
            return this;
        }

        Builder dmg(int n) {
            this.damage = n;
            return this;
        }

        Builder poison(int n) {
            this.poison = n;
            return this;
        }

        Builder weaken(int n) {
            this.weaken = n;
            return this;
        }

        Builder draw(int n) {
            this.draw = n;
            return this;
        }

        Builder heal(int n) {
            this.heal = n;
            return this;
        }

        Builder cleanse() {
            this.cleanse = true;
            return this;
        }

        Builder block(int n) {
            this.block = n;
            return this;
        }

        Builder special(Special special) {
            this.special = special;
            return this;
        }

        Builder slotFree() {
            this.slotFree = true;
            return this;
        }

        Builder selfDamage(int n) {
            this.selfDamage = n;
            return this;
        }

        Builder regen(int n, int n2) {
            this.regen = n;
            this.regenTurns = n2;
            return this;
        }

        Builder skipDraw() {
            this.skipDraw = true;
            return this;
        }

        Builder stripBlock(int n) {
            this.stripBlock = n;
            return this;
        }

        Builder endDiscard(int n) {
            this.endDiscard = n;
            return this;
        }

        Builder spawn(String string, int n, int n2) {
            this.spawnId = string;
            this.spawnToHand = n;
            this.spawnToDiscard = n2;
            return this;
        }

        Builder dmgIfFoeUnblocked(int n) {
            this.dmgIfFoeUnblocked = n;
            return this;
        }

        Builder dmgIfNoAttackInHand(int n) {
            this.dmgIfNoAttackInHand = n;
            return this;
        }

        Builder hits(int n) {
            this.hits = Math.max(1, n);
            return this;
        }

        Builder ramp(int n, int n2) {
            this.rampStep = n;
            this.rampCap = n2;
            return this;
        }

        Builder nextHitBecomesHeal() {
            this.nextHitBecomesHeal = true;
            return this;
        }

        Builder tripleFoeDebuffs() {
            this.tripleFoeDebuffs = true;
            return this;
        }

        Builder destroyAfterUse() {
            this.destroyAfterUse = true;
            return this;
        }

        Builder slotBoostThisTurn() {
            this.slotBoostThisTurn = true;
            return this;
        }

        Builder swapPiles() {
            this.swapPiles = true;
            return this;
        }

        Builder lockPlayThisTurn() {
            this.lockPlayThisTurn = true;
            return this;
        }

        Builder skipDiscardThisTurn() {
            this.skipDiscardThisTurn = true;
            return this;
        }

        Builder token() {
            this.token = true;
            return this;
        }

        Builder equip(EquipKind equipKind, EquipEffect equipEffect, int n) {
            this.equip = equipKind;
            this.equipEffect = equipEffect;
            this.equipAmount = n;
            return this;
        }

        Card build() {
            return new Card(this);
        }
    }
}

