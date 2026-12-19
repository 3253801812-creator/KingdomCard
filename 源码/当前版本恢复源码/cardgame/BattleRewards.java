/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.Hero;
import cardgame.Potion;
import cardgame.Relic;
import cardgame.RunMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

final class BattleRewards {
    final Hero hero;
    final RunMap map;
    final int gold;
    final List<Card> cards;
    final Potion potion;
    final List<Relic> relics;
    private boolean goldClaimed;
    private boolean cardClaimed;
    private boolean potionClaimed;
    private boolean relicClaimed;
    private boolean closed;

    BattleRewards(Hero hero, RunMap runMap, int n, List<Card> list, Potion potion) {
        this(hero, runMap, n, list, potion, Collections.emptyList());
    }

    BattleRewards(Hero hero, RunMap runMap, int n, List<Card> list, Potion potion, List<Relic> list2) {
        this.hero = Objects.requireNonNull(hero);
        this.map = Objects.requireNonNull(runMap);
        this.gold = Math.max(0, n);
        this.cards = Collections.unmodifiableList(new ArrayList<Card>(list));
        this.potion = potion;
        this.relics = Collections.unmodifiableList(new ArrayList<Relic>(list2));
    }

    synchronized boolean hasGold() {
        return !this.closed && this.gold > 0 && !this.goldClaimed;
    }

    synchronized boolean hasCard() {
        return !this.closed && !this.cards.isEmpty() && !this.cardClaimed;
    }

    synchronized boolean hasPotion() {
        return !this.closed && this.potion != null && !this.potionClaimed;
    }

    synchronized boolean hasRelic() {
        return !this.closed && !this.relics.isEmpty() && !this.relicClaimed;
    }

    synchronized boolean claimRelic(int n) {
        if (!this.hasRelic() || n < 0 || n >= this.relics.size()) {
            return false;
        }
        this.relicClaimed = this.hero.addRelic(this.relics.get(n));
        return this.relicClaimed;
    }

    synchronized boolean claimGold() {
        if (!this.hasGold()) {
            return false;
        }
        this.map.addGold(this.gold);
        this.goldClaimed = true;
        return true;
    }

    synchronized boolean claimCard(int n) {
        if (!this.hasCard() || n < 0 || n >= this.cards.size()) {
            return false;
        }
        this.hero.addCardToMasterDeck(this.cards.get(n));
        this.cardClaimed = true;
        return true;
    }

    synchronized boolean claimPotion(int n) {
        if (!this.hasPotion()) {
            return false;
        }
        if (this.hero.potionSlotsFull()) {
            if (n < 0 || n >= this.hero.potionSlotCount()) {
                return false;
            }
            this.hero.setPotionSlot(n, this.potion);
        } else if (!this.hero.addPotion(this.potion)) {
            return false;
        }
        this.potionClaimed = true;
        return true;
    }

    synchronized int remaining() {
        return (this.hasGold() ? 1 : 0) + (this.hasCard() ? 1 : 0) + (this.hasPotion() ? 1 : 0) + (this.hasRelic() ? 1 : 0);
    }

    synchronized void close() {
        this.closed = true;
    }
}

