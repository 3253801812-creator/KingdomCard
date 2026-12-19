/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.AiBrain;
import cardgame.Beggar;
import cardgame.Card;
import cardgame.CardEffectResolver;
import cardgame.CardMotion;
import cardgame.CardType;
import cardgame.Enemy;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.Hero;
import cardgame.HeroSkillResolver;
import cardgame.Hit;
import cardgame.Log;
import cardgame.PlayerInterface;
import cardgame.PotionEffectResolver;
import cardgame.Relic;
import cardgame.Settings;
import cardgame.Sound;
import cardgame.Special;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;

final class Battle {
    final Hero hero;
    final Enemy enemy;
    final Random rnd;
    final PlayerInterface player;
    final Log log;
    private final CardEffectResolver effectResolver;
    private final HeroSkillResolver skillResolver;
    private final Set<Relic> relicTriggers = EnumSet.noneOf(Relic.class);
    int heroTurns = 0;
    boolean heroWon = false;
    boolean finished = false;
    private boolean prepared;
    int maxHeroHit = 0;
    int totalHeroDamage = 0;
    private static final int SHADOW_DAMAGE = 6;
    private final IdentityHashMap<Card, Integer> rampTable = new IdentityHashMap();

    void prepare() {
        if (this.prepared) {
            return;
        }
        this.hero.resetBattleState();
        this.enemy.resetBattleState();
        this.prepared = true;
    }

    Battle(Hero hero, Enemy enemy, Random random, PlayerInterface playerInterface, Log log) {
        this.hero = hero;
        this.enemy = enemy;
        this.rnd = random;
        this.player = playerInterface;
        this.log = log;
        this.effectResolver = new CardEffectResolver(this);
        this.skillResolver = new HeroSkillResolver(this);
    }

    Actor other(Actor actor) {
        return actor == this.hero ? this.enemy : this.hero;
    }

    boolean isFinished() {
        return this.finished;
    }

    boolean isOver() {
        if (this.finished) {
            return true;
        }
        if (this.hero.isDead() && this.hero.tryDeathWard(this.log)) {
            this.log.info("  " + this.hero.name + " \u751f\u547d " + this.hero.hp + "/" + this.hero.maxHp);
        }
        if (this.enemy.isDead() && this.enemy.tryDeathWard(this.log)) {
            this.log.info("  " + this.enemy.name + " \u751f\u547d " + this.enemy.hp + "/" + this.enemy.maxHp);
        }
        this.hero.syncPassiveState();
        if (this.hero.isDead()) {
            this.hero.clearTemporaryEquipment();
            this.enemy.clearTemporaryEquipment();
            this.finished = true;
            this.heroWon = false;
            this.log.info(">> " + this.hero.name + " \u751f\u547d\u5f52\u96f6\uff0c\u6218\u6597\u5931\u8d25\u3002");
            Sound.lose();
            return true;
        }
        if (this.enemy.isDead()) {
            this.hero.clearTemporaryEquipment();
            this.enemy.clearTemporaryEquipment();
            this.finished = true;
            this.heroWon = true;
            this.log.info(">> " + this.enemy.name + " \u88ab\u51fb\u5012\uff0c\u6218\u6597\u80dc\u5229\uff01");
            Sound.win();
            return true;
        }
        return false;
    }

    private void timeout() {
        this.hero.clearTemporaryEquipment();
        this.enemy.clearTemporaryEquipment();
        this.finished = true;
        double d = (double)this.hero.hp / (double)this.hero.maxHp;
        double d2 = (double)this.enemy.hp / (double)this.enemy.maxHp;
        this.heroWon = d > d2;
        this.log.info(">> \u8fbe\u5230 " + Settings.maxHeroTurns + " \u56de\u5408\u4e0a\u9650\uff0c\u6309\u5269\u4f59\u751f\u547d\u6bd4\u4f8b\u5224\u5b9a\uff1a" + String.format("%.0f%%", d * 100.0) + " vs " + String.format("%.0f%%", d2 * 100.0) + " \u2192 " + (this.heroWon ? "\u73a9\u5bb6\u80dc" : "\u73a9\u5bb6\u8d1f"));
        if (this.heroWon) {
            Sound.win();
        } else {
            Sound.lose();
        }
    }

    void hitSound(Actor actor, Hit hit) {
        if (hit != null && hit.dealt > 0) {
            Sound.hit(actor == this.hero, hit.dealt);
        }
    }

    boolean run() {
        this.prepare();
        boolean bl = this.hero.starterDeckMode();
        if (bl) {
            this.hero.beginDeckBattle();
            this.enemy.startingHand = this.hero.startingHand;
            this.enemy.drawPerTurn = this.hero.drawPerTurn;
        } else {
            this.hero.pool = this.hero.deck.toPool(this.rnd, Settings.bucketSize, Settings.maxRun);
        }
        this.enemy.pool = this.enemy.deck.toPool(this.rnd, Settings.bucketSize, Settings.maxRun);
        this.relicTriggers.clear();
        int n = this.hero.startingHand + (this.hero.hasRelic(Relic.OLD_MAP_PIN) ? 1 : 0);
        this.hero.drawCards(n);
        this.enemy.drawCards(this.enemy.startingHand);
        if (this.hero.hasRelic(Relic.COPPER_CHARM)) {
            this.hero.blockPoints += 4;
        }
        if (this.hero.hasRelic(Relic.OBSIDIAN_EYE)) {
            this.enemy.addStatus(StatusType.WEAKEN, 1);
        }
        this.log.info("===== \u6218\u6597\u5f00\u59cb\uff1a" + this.hero.name + "(" + this.hero.hp + "/" + this.hero.maxHp + ")  VS  " + this.enemy.name + "(" + this.enemy.hp + "/" + this.enemy.maxHp + ") =====");
        this.log.info("\u73a9\u5bb6\u62bd " + n + " \u5f20\u8d77\u59cb\u624b\u724c\uff0c\u654c\u65b9\u62bd " + this.enemy.startingHand + " \u5f20\uff0c\u73a9\u5bb6\u5148\u624b\u3002");
        this.hero.onBattleStart(this);
        if (this.hero.isDead()) {
            this.hero.clearTemporaryEquipment();
            this.enemy.clearTemporaryEquipment();
            this.finished = true;
            return false;
        }
        Actor actor = this.hero;
        while (!this.finished) {
            int n2;
            int n3;
            if (actor == this.hero) {
                ++this.heroTurns;
                this.enemy.onPlayerTurnStart();
                if (this.heroTurns > Settings.maxHeroTurns) {
                    this.timeout();
                    break;
                }
            }
            actor.beginTurn();
            if (actor instanceof Enemy && !actor.frozenTurn) {
                ((Enemy)actor).onTurnStart(this);
            }
            if (actor instanceof Hero) {
                ((Hero)actor).onTurnBeginHook(this);
            }
            if (actor.frozenTurn) {
                this.log.info("  \u2605 " + actor.name + "\u3010\u51b0\u51bb\u3011\u672c\u56de\u5408\u4e0d\u80fd\u884c\u52a8\uff0c\u51b0\u51bb\u524a\u51cf1\u5c42");
                actor.skipDiscardThisTurn = true;
                this.endTurn(actor);
                if (this.isOver()) break;
                actor = this.other(actor);
                continue;
            }
            int n4 = n3 = actor instanceof Hero ? ((Hero)actor).normalTurnDrawCount() : actor.drawPerTurn;
            if (bl && !actor.openingTurnDone) {
                actor.openingTurnDone = true;
                n3 = 0;
                this.log.info("  \u2605 \u5f00\u5c40\u624b\u724c " + actor.hand.size() + " \u5f20\uff0c\u7b2c\u4e00\u56de\u5408\u4e0d\u518d\u6478\u724c");
            }
            int n5 = 0;
            if (actor instanceof Hero) {
                n5 = n2 = ((Hero)actor).turnStartDrawBonus();
                if (n2 > 0) {
                    n3 += n2;
                    this.log.info("  \u2605 " + actor.name + "\u3010\u62e5\u8d22\u3011\u4e0a\u56de\u5408\u6ca1\u6709\u51fa\u724c\uff0c\u56de\u5408\u5f00\u59cb\u591a\u6478 " + n2 + " \u5f20");
                }
            }
            if (actor.skipDrawNextTurn) {
                actor.skipDrawNextTurn = false;
                n3 = 0;
                this.log.info("  \u2605 " + actor.name + " \u53d7\u3010\u5de8\u77f3\u3011\u5f71\u54cd\uff0c\u672c\u56de\u5408\u8df3\u8fc7\u6478\u724c\u9636\u6bb5");
            }
            if (actor == this.hero && bl && n3 > 0 && this.qiaobianBefore(this.hero, 1)) {
                n3 = 0;
            }
            n2 = actor.hand.size();
            actor.drawCards(n3);
            if (actor instanceof Hero && n5 > 0 && actor.hand.size() > n2) {
                ((Hero)actor).recordPassive("\u62e5\u8d22", "\u4e0a\u56de\u5408\u672a\u51fa\u724c\uff0c\u989d\u5916\u64781\u5f20");
            }
            if (actor == this.hero) {
                this.player.drawPhaseDone(this, this.hero);
            }
            this.log.info("");
            this.log.info("---- " + actor.name + " \u56de\u5408\u5f00\u59cb\uff08\u62bd " + n3 + " \u5f20\uff09  \u4f60 " + this.hero.hp + "/" + this.hero.maxHp + " " + this.hero.statusText() + "  \u654c " + this.enemy.hp + "/" + this.enemy.maxHp + " " + this.enemy.statusText() + " ----");
            Sound.turn(actor == this.hero);
            if (actor == this.hero) {
                if (!this.qiaobianBefore(this.hero, 2)) {
                    this.player.playTurn(this, this.hero);
                }
            } else {
                this.enemy.playIntent(this, this.log);
            }
            if (this.isOver()) break;
            this.endTurn(actor);
            if (this.finished) break;
            actor = this.other(actor);
        }
        return this.heroWon;
    }

    boolean playCard(Actor actor, int n) {
        boolean bl;
        boolean bl2;
        boolean bl3;
        if (n < 0 || n >= actor.hand.size()) {
            return false;
        }
        if (actor.frozenTurn || actor.noMoreCardsThisTurn) {
            return false;
        }
        Card card = actor.hand.get(n);
        boolean bl4 = actor.canPlay(card);
        boolean bl5 = bl3 = actor == this.hero && card.type == CardType.FUNCTION && this.hero.hasRelic(Relic.WARLOCK_SEAL) && !this.relicTriggers.contains((Object)Relic.WARLOCK_SEAL);
        if (!bl4 && !bl3) {
            this.log.info("!! \u69fd\u4f4d\u4e0d\u8db3\uff0c\u65e0\u6cd5\u6253\u51fa " + card.label() + "\uff08\u5269\u4f59\uff1a" + actor.slotSummary() + "\uff09");
            return false;
        }
        actor.mythicSlots = Math.max(0, actor.effectiveAttackCap() - actor.playedAttacks);
        Card card2 = actor.lastPlayed;
        actor.hand.remove(n);
        actor.recordCardMotion(card, CardMotion.Kind.PLAY);
        boolean bl6 = card.type == CardType.EQUIPMENT;
        boolean bl7 = card.destroysOnUse();
        boolean bl8 = bl2 = !bl6 && !bl7 && (card.swapPiles || "098".equals(card.id));
        if (!(bl6 || bl7 || bl2)) {
            actor.discardCard(card.afterEnhancement());
        }
        this.shadowOnLost(actor, card, true);
        if (actor instanceof Hero) {
            ((Hero)actor).afterLoseCards(this, "\u5931\u53bb\u6700\u540e\u4e00\u5f20\u624b\u724c", 1);
        }
        ++actor.playedTotal;
        boolean bl9 = bl = card.type == CardType.ATTACK && actor.hasEquipEffect(EquipEffect.HERMES_FEATHER);
        if (!(card.slotFree || actor.freePlayThisTurn || bl || bl3)) {
            if (card.type == CardType.ATTACK) {
                actor.playedAttacks = actor.playedAttacks + ("054".equals(card.id) && !actor.sevenUsed ? 2 : 1);
            } else {
                ++actor.playedFunctions;
            }
        }
        if ("086".equals(card.id) && !actor.freePlayThisTurn) {
            ++actor.playedFunctions;
        }
        if (bl3) {
            this.relicTriggers.add(Relic.WARLOCK_SEAL);
        }
        if ("053".equals(card.id)) {
            actor.playedAttacks = actor.effectiveAttackCap();
        }
        Actor actor2 = this.other(actor);
        Sound.card(card.type, actor == this.hero);
        this.log.info(actor.name + " \u6253\u51fa " + card.fullText() + (card.slotFree ? "\uff08\u4e0d\u5360\u69fd\u4f4d\uff09" : ""));
        if (bl6) {
            Card card3 = actor.equipped(card.equip);
            actor.equip(card);
            if (card3 != null) {
                this.log.info("  \u2192 \u6362\u4e0a\u3010" + card.name + "\u3011\uff0c\u9876\u6389\u5e76\u9500\u6bc1\u3010" + card3.name + "\u3011\uff08\u88c5\u5907\u680f\uff1a" + actor.equipSummary() + "\uff09");
            } else {
                this.log.info("  \u2192 \u88c5\u5907\u3010" + card.name + "\u3011\uff08" + card.equip.cn + "\u683c\uff0c\u88c5\u5907\u680f\uff1a" + actor.equipSummary() + "\uff09");
            }
            if (card.equipEffect == EquipEffect.SWORD_IN_STONE) {
                actor.turnDamageBonus += card.equipAmount;
                this.log.info("  \u2192 \u3010\u77f3\u4e2d\u5251\u3011\u672c\u56de\u5408\u6bcf\u6b21\u9020\u6210\u4f24\u5bb3 +" + card.equipAmount + "\uff08\u56de\u5408\u7ed3\u675f\u540e\u5b83\u81ea\u5df1\u8fdb\u5165\u5f03\u724c\u5806\uff09");
            }
            actor.lastPlayed = card.afterEnhancement();
            if (actor instanceof Hero) {
                ((Hero)actor).afterPlay(this, card, card2);
            }
            this.isOver();
            return true;
        }
        this.resolve(actor, actor2, card, card2);
        if (bl2) {
            actor.discardCard(card.afterEnhancement());
        }
        if (card.type == CardType.FUNCTION && actor.hasEquipEffect(EquipEffect.KINGDOM_CREST)) {
            int n2 = actor.equipAmount(EquipEffect.KINGDOM_CREST);
            actor.blockPoints += n2;
            this.log.info("  \u2192 \u3010\u738b\u56fd\u81c2\u7ae0\u3011\u4f7f\u7528\u529f\u80fd\u724c\uff0c\u83b7\u5f97 " + n2 + " \u70b9\u683c\u6321\uff08\u5171 " + actor.blockPoints + "\uff09");
        }
        if (card.type == CardType.ATTACK) {
            actor.attackBonus = 0;
        }
        if (bl7) {
            this.log.info("  \u2192 \u3010" + card.name + "\u3011\u7528\u5b8c\u5373\u6bc1\uff0c\u672c\u573a\u6218\u6597\u4e0d\u518d\u56de\u5230\u724c\u5806");
        }
        actor.lastPlayed = card.afterEnhancement();
        if (actor instanceof Hero) {
            ((Hero)actor).afterPlay(this, card, card2);
        }
        this.isOver();
        return true;
    }

    void shadowOnLost(Actor actor, Card card) {
        this.shadowOnLost(actor, card, false);
    }

    private void shadowOnLost(Actor actor, Card card, boolean bl) {
        Hit hit;
        int n;
        if (card == null || !"082".equals(card.id)) {
            return;
        }
        Actor actor2 = this.other(actor);
        if (actor2 == null || actor2.isDead()) {
            return;
        }
        int n2 = n = bl ? actor.nextAttackPotionBonus : 0;
        if (bl) {
            actor.nextAttackPotionBonus = 0;
        }
        double d = actor.attackPower(6 + n + (bl ? card.nextUseDamageBonus : 0));
        boolean bl2 = actor.hasEquipEffect(EquipEffect.PIERCING_LANCE);
        Hit hit2 = hit = bl2 ? actor2.receivePiercingAttack(d) : actor2.receiveAttack(d);
        if (actor == this.hero) {
            this.heroDealtDamage(actor2, hit.dealt);
        }
        this.hitSound(actor2, hit);
        this.afterDamage(actor, actor2, hit, true);
        this.log.info("  \u2192 \u3010\u5f71\u3011\u79bb\u5f00 " + actor.name + " \u7684\u624b\u724c\uff0c\u5bf9 " + actor2.name + " \u9020\u6210 " + hit.dealt + " \u70b9\u4f24\u5bb3\uff08\u5269 " + actor2.hp + "/" + actor2.maxHp + "\uff09");
    }

    boolean handHasAttackCard(Actor actor) {
        for (int i = 0; i < actor.hand.size(); ++i) {
            if (actor.hand.get((int)i).type != CardType.ATTACK) continue;
            return true;
        }
        return false;
    }

    int rampHold(Actor actor, Card card) {
        Integer n = this.rampTable.get(card.afterEnhancement());
        return n == null ? 0 : n;
    }

    void heroDealtDamage(Actor actor, int n) {
        if (n > 0) {
            this.totalHeroDamage += n;
            this.maxHeroHit = Math.max(this.maxHeroHit, n);
            if (actor == this.enemy) {
                this.enemy.recordHeroDamage(n);
            }
        }
        this.hero.onDamageDealt(this, actor, n);
    }

    void applyWeaponOnHit(Actor actor, Actor actor2, Card card) {
        if (card.type != CardType.ATTACK || card.damage <= 0 && card.special != Special.SLOT_STRIKE) {
            return;
        }
        if (actor.hasEquipEffect(EquipEffect.WOOD_SWORD) && actor2.blockPoints > 0) {
            int n = actor.equipAmount(EquipEffect.WOOD_SWORD);
            actor2.blockPoints = Math.max(0, actor2.blockPoints - n);
            this.log.info("  \u2192 \u3010\u6728\u5251\u3011\u524a\u6389 " + actor2.name + " " + n + " \u70b9\u683c\u6321\uff08\u5269 " + actor2.blockPoints + "\uff09");
        }
    }

    int slingshotBonus(Actor actor, Card card) {
        if (card.type != CardType.ATTACK || !actor.hasEquipEffect(EquipEffect.SLINGSHOT)) {
            return 0;
        }
        if (actor.rnd.nextBoolean()) {
            this.log.info("  \u2192 \u3010\u5f39\u5f13\u3011\u672c\u6bb5\u57fa\u7840\u4f24\u5bb3 +2");
            return 2;
        }
        Hit hit = actor.receiveEffectDamage(1.0);
        this.afterDamage(this.other(actor), actor, hit, false);
        this.hitSound(actor, hit);
        this.log.info("  \u2192 \u3010\u5f39\u5f13\u3011\u53cd\u566c\uff0c\u81ea\u8eab\u53d7\u5230 " + hit.dealt + " \u70b9\u4f24\u5bb3");
        return 0;
    }

    void afterDamage(Actor actor, Actor actor2, Hit hit, boolean bl) {
        int n;
        this.afterHit(actor2, hit);
        if (hit == null) {
            return;
        }
        if (bl && !actor2.isDead() && actor2.hasEquipEffect(EquipEffect.CICADA)) {
            n = actor2.hand.size();
            actor2.drawCards(1);
            if (actor2.hand.size() > n) {
                ++actor2.cicadaDraws;
                this.log.info("  \u2192 \u3010\u8749\u3011\u53d7\u5230\u653b\u51fb\uff0c\u64781\u5f20\u724c\uff08" + actor2.cicadaDraws + "/3\uff09");
                if (actor2.cicadaDraws >= actor2.equipAmount(EquipEffect.CICADA)) {
                    actor2.unequip(EquipKind.ARMOR);
                    this.log.info("  \u2192 \u3010\u8749\u3011\u5df2\u6478\u4e09\u5f20\u724c\uff0c\u672c\u573a\u9500\u6bc1");
                }
            }
        }
        if (hit.dealt > 0 && actor2.parryReady && actor != actor2) {
            actor2.parryReady = false;
            n = Math.min(12, hit.dealt);
            Hit hit2 = actor.receiveEffectDamage(Math.min(12, actor2.abilityDamage(n)));
            if (hit2.dealt > 0 && actor.parryReady) {
                actor.parryReady = false;
            }
            this.afterHit(actor, hit2);
            if (actor2 == this.hero) {
                this.heroDealtDamage(actor, hit2.dealt);
            }
            this.hitSound(actor, hit2);
            this.log.info("  \u2192 \u3010\u632f\u5200\u3011\u53cd\u5f39 " + hit2.dealt + " \u70b9\u4f24\u5bb3");
        }
    }

    private void resolve(Actor actor, Actor actor2, Card card, Card card2) {
        this.effectResolver.resolve(actor, actor2, card, card2);
    }

    boolean useActiveSkill(Hero hero) {
        if (hero.frozenTurn) {
            return false;
        }
        return this.skillResolver.useActiveSkill(hero);
    }

    boolean qiaobianBefore(Hero hero, int n) {
        return this.skillResolver.qiaobianBefore(hero, n);
    }

    boolean usePotion(Hero hero, int n) {
        if (hero.frozenTurn) {
            return false;
        }
        boolean bl = PotionEffectResolver.use(this, hero, n);
        if (bl) {
            Sound.potion();
        }
        if (bl && hero == this.hero && hero.hasRelic(Relic.ALCHEMIST_BELT) && this.relicTriggers.add(Relic.ALCHEMIST_BELT)) {
            hero.blockPoints += 4;
            this.log.info("  \u2192 \u3010" + Relic.ALCHEMIST_BELT.name + "\u3011\u83b7\u5f97 4 \u70b9\u683c\u6321");
        }
        return bl;
    }

    int relicAttackBonus(Actor actor, Card card) {
        if (actor == this.hero && card.type == CardType.ATTACK && this.hero.hasRelic(Relic.HUNTER_FANG) && this.relicTriggers.add(Relic.HUNTER_FANG)) {
            this.log.info("  \u2192 \u3010" + Relic.HUNTER_FANG.name + "\u3011\u672c\u573a\u9996\u6b21\u653b\u51fb\u989d\u5916 +2 \u4f24\u5bb3");
            return 2;
        }
        return 0;
    }

    int relicPoisonBonus(Actor actor) {
        if (actor == this.hero && this.hero.hasRelic(Relic.SNAKE_RING) && this.relicTriggers.add(Relic.SNAKE_RING)) {
            this.log.info("  \u2192 \u3010" + Relic.SNAKE_RING.name + "\u3011\u9996\u6b21\u65bd\u52a0\u4e2d\u6bd2\u989d\u5916 +2 \u5c42");
            return 2;
        }
        return 0;
    }

    int applyPoison(Actor actor, Actor actor2, int n) {
        if (n <= 0 || actor2 == null) {
            return 0;
        }
        int n2 = n + this.relicPoisonBonus(actor);
        int n3 = actor2.statusOf(StatusType.POISON);
        actor2.addStatus(StatusType.POISON, n2);
        int n4 = actor2.statusOf(StatusType.POISON) - n3;
        if (n4 > 0) {
            actor2.poisonSource = actor;
        }
        return n4;
    }

    void afterHit(Actor actor, Hit hit) {
        if (actor != this.hero || hit == null) {
            return;
        }
        if (this.hero.hasRelic(Relic.IRON_OATH) && hit.blocked > 0 && this.hero.blockPoints == 0 && this.relicTriggers.add(Relic.IRON_OATH)) {
            this.hero.blockPoints += 6;
            this.log.info("  \u2192 \u3010" + Relic.IRON_OATH.name + "\u3011\u683c\u6321\u7834\u788e\uff0c\u83b7\u5f97 6 \u70b9\u683c\u6321");
        }
    }

    void endTurn(Actor actor) {
        if (actor instanceof Hero && ((Hero)actor).starterDeckMode()) {
            this.endTurnSts((Hero)actor);
            return;
        }
        if (actor.skipDiscardThisTurn) {
            actor.endDiscardPending = 0;
            this.log.info("\u3010\u9884\u77e5\u3011" + actor.name + " \u8df3\u8fc7\u672c\u56de\u5408\u7684\u5f03\u724c\u9636\u6bb5\uff08\u624b\u724c " + actor.hand.size() + " \u5f20\u5168\u7559\uff09");
            if (actor instanceof Hero) {
                ((Hero)actor).endPhaseSkill(this);
            }
            this.endTurnEpicHooks(actor);
            this.resolveEndTurnStatuses(actor);
            return;
        }
        int n = actor.hand.size();
        int n2 = actor.handLimit();
        int n3 = Math.max(0, n - n2);
        if (actor.endDiscardPending > 0) {
            int n4 = Math.min(actor.endDiscardPending, Math.max(0, n - n3));
            actor.endDiscardPending = 0;
            if (n4 > 0) {
                n3 += n4;
                this.log.info("\u3010\u6709\u501f\u6709\u8fd8\u3011\u56de\u5408\u7ed3\u675f\u989d\u5916\u968f\u673a\u5f03 " + n4 + " \u5f20");
            }
        }
        if (n3 > 0) {
            List<Integer> list = this.pickDiscardIndices(actor, n3, "\u56de\u5408\u7ed3\u675f\u5f03\u724c\uff1a\u624b\u724c " + n + " \u5f20\uff0c\u8d85\u51fa\u4e0a\u9650 " + n2 + " \u5f20");
            ArrayList<String> arrayList = new ArrayList<String>();
            for (int i = 0; i < list.size(); ++i) {
                arrayList.add(actor.hand.get((int)list.get((int)i).intValue()).name);
            }
            this.removeIndices(actor, list);
            this.log.info(actor.name + " \u5f03\u7f6e " + arrayList.size() + " \u5f20\u724c\uff1a" + Battle.join(arrayList));
        } else {
            this.log.info(actor.name + " \u65e0\u9700\u5f03\u724c\uff08\u624b\u724c " + n + "\uff0c\u4e0a\u9650 " + n2 + "\uff09");
        }
        if (actor instanceof Hero) {
            ((Hero)actor).endPhaseSkill(this);
        }
        this.endTurnEpicHooks(actor);
        this.resolveEndTurnStatuses(actor);
    }

    private void endTurnSts(Hero hero) {
        if (hero.skipDiscardThisTurn) {
            hero.endDiscardPending = 0;
            this.log.info((hero.frozenTurn ? "\u3010\u51b0\u51bb\u3011" : "\u3010\u9884\u77e5\u3011") + hero.name + " \u8df3\u8fc7\u672c\u56de\u5408\u7684\u5f03\u724c\u9636\u6bb5\uff08\u624b\u724c " + hero.hand.size() + " \u5f20\u5168\u7559\uff09");
            hero.endPhaseSkill(this);
            this.endTurnEpicHooks(hero);
            this.resolveEndTurnStatuses(hero);
            return;
        }
        if (this.qiaobianBefore(hero, 3)) {
            hero.endPhaseSkill(this);
            this.endTurnEpicHooks(hero);
            this.resolveEndTurnStatuses(hero);
            return;
        }
        int n = Math.min(Settings.endTurnKeep, hero.handLimit());
        int n2 = hero.hand.size();
        int n3 = Math.max(0, n2 - n);
        if (hero.endDiscardPending > 0) {
            int n4 = Math.min(hero.endDiscardPending, Math.max(0, hero.hand.size() - n3));
            hero.endDiscardPending = 0;
            if (n4 > 0) {
                n3 += n4;
                this.log.info("\u3010\u6709\u501f\u6709\u8fd8\u3011\u56de\u5408\u7ed3\u675f\u989d\u5916\u968f\u673a\u5f03 " + n4 + " \u5f20");
            }
        }
        if (n3 > 0) {
            List<Integer> list = this.pickDiscardIndices(hero, n3, "\u56de\u5408\u7ed3\u675f\u5f03\u724c\uff1a\u624b\u724c " + n2 + " \u5f20\uff0c\u5f03\u5230 " + n + " \u5f20");
            ArrayList<String> arrayList = new ArrayList<String>();
            for (int i = 0; i < list.size(); ++i) {
                arrayList.add(((Card)hero.hand.get((int)list.get((int)i).intValue())).name);
            }
            this.removeIndices(hero, list);
            this.log.info(hero.name + " \u7ed3\u675f\u56de\u5408\uff0c\u5f03\u5230 " + hero.hand.size() + " \u5f20\uff08\u5f03\u6389 " + arrayList.size() + " \u5f20\uff09\uff1a" + Battle.join(arrayList));
        } else {
            this.log.info(hero.name + " \u7ed3\u675f\u56de\u5408\uff0c\u624b\u724c " + n2 + " \u5f20\uff08\u6ca1\u8d85\u8fc7 " + n + " \u5f20\uff0c\u4e0d\u5f03\u724c\uff09");
        }
        hero.endPhaseSkill(this);
        this.endTurnEpicHooks(hero);
        this.resolveEndTurnStatuses(hero);
    }

    private void endTurnEpicHooks(Actor actor) {
        actor.nextAttackPotionBonus = 0;
        for (int i = 0; i < actor.hand.size(); ++i) {
            int n;
            int n2;
            Card card = actor.hand.get(i);
            if (card.rampStep <= 0 || (n2 = Math.min(card.rampCap - card.damage, (n = this.rampHold(actor, card)) + card.rampStep)) <= n) continue;
            this.rampTable.put(card.afterEnhancement(), n2);
            this.log.info("\u3010" + card.name + "\u3011\u56de\u5408\u7ed3\u675f\u4ecd\u5728\u624b\u724c\uff1a\u4f24\u5bb3 +" + card.rampStep + "\uff08\u73b0 " + (card.damage + n2) + " / \u4e0a\u9650 " + card.rampCap + "\uff09");
        }
        Card card = actor.equipped(EquipKind.WEAPON);
        if (card != null && card.equipEffect == EquipEffect.SWORD_IN_STONE) {
            actor.unequip(EquipKind.WEAPON);
            actor.turnDamageBonus = 0;
            actor.discardCard(card);
            this.log.info("\u3010\u77f3\u4e2d\u5251\u3011\u672c\u56de\u5408\u7ed3\u675f\uff0c\u5251\u8eab\u79bb\u5f00\u6b66\u5668\u683c\u8fdb\u5165\u5f03\u724c\u5806\uff08\u6b66\u5668\u683c\uff1a" + actor.equipSummary() + "\uff09");
        }
    }

    private void resolveEndTurnStatuses(Actor actor) {
        int n = actor.poisonTickDamage();
        if (n > 0 && actor.poisonSource != null) {
            n += actor.poisonSource.equipAmount(EquipEffect.VIRTUE_BOOK);
        }
        if (n > 0) {
            if (actor.hasEquipEffect(EquipEffect.VERDICT_SHIELD) && n <= actor.equipAmount(EquipEffect.VERDICT_SHIELD)) {
                this.log.info(actor.name + " \u4e2d\u6bd2\u53d1\u4f5c\uff08" + actor.statusOf(StatusType.POISON) + " \u5c42\uff09\uff1a" + n + " \u70b9\u4f24\u5bb3\u88ab\u3010\u4ec1\u738b\u76fe\u3011\u5b8c\u5168\u9632\u5fa1 \u2192 " + actor.hp + "/" + actor.maxHp);
            } else if (actor.nextHitBecomesHeal) {
                actor.nextHitBecomesHeal = false;
                int n2 = actor.hp;
                actor.heal(n);
                this.log.info("\u3010\u4e71\u6b66\u3011" + actor.name + " \u4e2d\u6bd2\u7684 " + n + " \u70b9\u4f24\u5bb3\u53d8\u6210\u56de\u8840 \u2192 " + n2 + " \u2192 " + actor.hp + "/" + actor.maxHp);
            } else {
                Hit hit = actor.receivePoisonDamage(n);
                this.afterDamage(actor.poisonSource == null ? this.other(actor) : actor.poisonSource, actor, hit, false);
                n = hit.dealt;
                Sound.hit(actor == this.hero, n);
                this.log.info(actor.name + " \u4e2d\u6bd2\u53d1\u4f5c\uff08" + actor.statusOf(StatusType.POISON) + " \u5c42\uff09\uff1a\u53d7\u5230 " + n + " \u70b9\u4f24\u5bb3 \u2192 " + actor.hp + "/" + actor.maxHp);
            }
        }
        actor.decayStatuses();
        this.isOver();
    }

    void refillBeggarHand(Beggar beggar, String string) {
        if (!beggar.hand.isEmpty() || beggar.isDead()) {
            return;
        }
        beggar.drawCards(1);
        if (!beggar.hand.isEmpty()) {
            beggar.recordPassive("\u56fa\u5b88", "\u5931\u53bb\u6700\u540e\u624b\u724c\uff0c\u64781\u5f20");
        }
        this.log.info("  \u2605 \u4e5e\u4e10\u3010\u56fa\u5b88\u3011" + string + "\uff1a\u6478 1 \u5f20\u724c\uff08\u624b\u724c " + beggar.hand.size() + "\uff09");
    }

    List<Integer> pickDiscardIndices(Actor actor, int n, String string) {
        if (n <= 0 || actor.hand.isEmpty()) {
            return new ArrayList<Integer>();
        }
        int n2 = Math.min(n, actor.hand.size());
        if (actor == this.hero) {
            return this.player.chooseCards(this, actor, n2, string);
        }
        return AiBrain.pickWorst(actor, n2);
    }

    void removeIndices(Actor actor, List<Integer> list) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
        Collections.sort(arrayList, Collections.reverseOrder());
        int n = 0;
        for (int i = 0; i < arrayList.size(); ++i) {
            int n2 = (Integer)arrayList.get(i);
            if (n2 < 0 || n2 >= actor.hand.size()) continue;
            Card card = actor.hand.remove(n2);
            actor.recordCardMotion(card, CardMotion.Kind.DISCARD);
            ++n;
            actor.discardCard(card);
            if ("085".equals(card.id)) {
                actor.hp = Math.max(0, actor.hp - 10);
                this.log.info("  \u2192 \u70b8\u5f39\u88ab\u5f03\u7f6e\uff0c\u81ea\u8eab\u5931\u53bb10\u70b9\u751f\u547d");
            }
            this.shadowOnLost(actor, card);
        }
        if (actor instanceof Hero) {
            ((Hero)actor).afterLoseCards(this, "\u5f03\u724c\u540e", n);
        }
        if (actor == this.hero && n > 0 && this.player != null) {
            this.player.cardsDiscarded(this, this.hero);
        }
    }

    static int distinctNameCount(List<Card> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (int i = 0; i < list.size(); ++i) {
            if (arrayList.contains(list.get((int)i).name)) continue;
            arrayList.add(list.get((int)i).name);
        }
        return arrayList.size();
    }

    static List<Integer> keepDistinct(Actor actor, List<Integer> list, int n) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        for (int i = 0; i < list.size() && arrayList.size() < n; ++i) {
            String string;
            int n2 = list.get(i);
            if (n2 < 0 || n2 >= actor.hand.size() || arrayList2.contains(string = actor.hand.get((int)n2).name)) continue;
            arrayList2.add(string);
            arrayList.add(n2);
        }
        return arrayList;
    }

    static String join(List<String> list) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < list.size(); ++i) {
            if (i > 0) {
                stringBuilder.append('\u3001');
            }
            stringBuilder.append(list.get(i));
        }
        return stringBuilder.toString();
    }
}

