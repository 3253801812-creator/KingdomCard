/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.DeckSpec;
import cardgame.EnemySkill;
import cardgame.Hit;
import cardgame.Intent;
import cardgame.Log;
import cardgame.StatusType;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class Enemy
extends Actor {
    double aggression;
    final EnemySkill skill;
    int turnsTaken;
    String catalogId;
    String description = "";
    int strength;
    int strengthCap = Integer.MAX_VALUE;
    private final List<Intent> intentLoop;
    private int intentIndex;
    private int interruptDamage;
    private boolean playerTurn;

    Enemy(String string, int n, double d, DeckSpec deckSpec, EnemySkill enemySkill, List<Intent> list, Random random) {
        super(string, n, deckSpec, random);
        this.catalogId = string;
        this.aggression = d;
        this.skill = enemySkill;
        this.intentLoop = list;
    }

    @Override
    void resetBattleState() {
        super.resetBattleState();
        this.strength = 0;
        this.turnsTaken = 0;
        this.intentIndex = 0;
        this.interruptDamage = 0;
        this.playerTurn = false;
    }

    @Override
    void beginTurn() {
        super.beginTurn();
        ++this.turnsTaken;
    }

    @Override
    double attackPower(int n) {
        return super.attackPower(n + this.strength);
    }

    void onTurnStart(Battle battle) {
        if (this.skill != null) {
            this.skill.onTurnStart(battle, this);
        }
        this.attackBonus = this.flatDamageBonus;
    }

    void onPlayerTurnStart() {
        this.interruptDamage = 0;
        this.playerTurn = true;
    }

    void recordHeroDamage(int n) {
        if (this.playerTurn && this.upcomingIntent().interruptThreshold > 0) {
            this.interruptDamage += Math.max(0, n);
        }
    }

    double currentAggression() {
        return this.aggression;
    }

    Intent upcomingIntent() {
        return this.intentLoop.get(this.intentIndex % this.intentLoop.size());
    }

    List<Intent> intentCycle() {
        return Collections.unmodifiableList(this.intentLoop);
    }

    Intent.Kind upcomingIntentKind() {
        Intent intent = this.upcomingIntent();
        return intent.kind == Intent.Kind.COMPOSITE ? intent.parts.get((int)0).kind : intent.kind;
    }

    String upcomingIntentText() {
        return this.upcomingIntentText(null);
    }

    String upcomingIntentText(Actor actor) {
        Object object = this.intentText(this.upcomingIntent(), actor);
        if (this.skill != null && this.skill.willTrigger(this, this.intentIndex + 1)) {
            object = (String)object + " \u2605" + this.skill.name;
        }
        return object;
    }

    String traitSummary() {
        if (this.strengthCap != Integer.MAX_VALUE) {
            return "\u653b\u51fb\u5f3a\u5316 " + this.strength + "/" + this.strengthCap;
        }
        if (this.strength > 0) {
            return "\u653b\u51fb\u5f3a\u5316 +" + this.strength;
        }
        if (this.upcomingIntent().interruptThreshold > 0) {
            return "\u91cd\u65a9\u53ef\u6253\u65ad";
        }
        return this.skill == null ? "" : "\u4e13\u5c5e\uff1a" + this.skill.name;
    }

    String intentDescription(Actor actor) {
        Intent intent = this.upcomingIntent();
        String string = this.description + "\n\u5f53\u524d\uff1a" + this.intentText(intent, actor);
        if (intent.interruptThreshold > 0) {
            string = string + "\n\u672c\u73a9\u5bb6\u56de\u5408\u9020\u6210 " + intent.interruptThreshold + " \u70b9\u751f\u547d\u4f24\u5bb3\u540e\uff0c\u91cd\u65a9\u57fa\u7840\u4f24\u5bb3\u964d\u4e3a " + intent.interruptedDamage + "\u3002\u683c\u6321\u5438\u6536\u548c\u56de\u5408\u7ed3\u675f\u4e2d\u6bd2\u4e0d\u8ba1\u5165\u8fdb\u5ea6\u3002";
        }
        return string + "\n\u653b\u51fb\u6570\u5b57\u5df2\u8ba1\u5165\u5f53\u524d\u5f3a\u5316\u3001\u865a\u5f31\u4e0e\u76ee\u6807\u6613\u4f24\uff1b\u683c\u6321\u548c\u88c5\u5907\u51cf\u4f24\u5728\u53d7\u51fb\u65f6\u9010\u6bb5\u7ed3\u7b97\u3002";
    }

    private int attackBase(Intent intent) {
        return intent.interruptThreshold > 0 && this.interruptDamage >= intent.interruptThreshold ? intent.interruptedDamage : intent.value;
    }

    private String intentText(Intent intent, Actor actor) {
        if (intent.kind == Intent.Kind.COMPOSITE) {
            StringBuilder stringBuilder = new StringBuilder();
            for (Intent intent2 : intent.parts) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append("\uff0b");
                }
                stringBuilder.append(this.intentText(intent2, actor));
            }
            return stringBuilder.toString();
        }
        if (intent.kind == Intent.Kind.ATTACK) {
            int n = this.skill == null ? 0 : this.skill.upcomingAttackBonus(this, this.intentIndex + 1);
            double d = super.attackPower(this.attackBase(intent) + this.strength + this.flatDamageBonus - this.attackBonus + n);
            int n2 = actor == null ? (int)Math.floor(d) : actor.incomingAttackDamage(d);
            String string = (intent.name.isEmpty() ? "\u653b\u51fb" : intent.name) + " " + n2 + (String)(intent.hits > 1 ? "\u00d7" + intent.hits : "");
            if (intent.interruptThreshold > 0) {
                string = string + "\uff5c\u6253\u65ad " + Math.min(this.interruptDamage, intent.interruptThreshold) + "/" + intent.interruptThreshold;
            }
            return string;
        }
        if (intent.kind == Intent.Kind.BUFF && this.strength >= this.strengthCap) {
            return "\u5f3a\u5316\u5df2\u6ee1";
        }
        return intent.shortText();
    }

    void playIntent(Battle battle, Log log) {
        if (this.frozenTurn) {
            return;
        }
        Intent intent = this.upcomingIntent();
        this.playerTurn = false;
        ++this.intentIndex;
        this.execute(intent, battle, log);
    }

    private void execute(Intent intent, Battle battle, Log log) {
        Actor actor = battle.other(this);
        block0 : switch (intent.kind) {
            case COMPOSITE: {
                for (Intent intent2 : intent.parts) {
                    this.execute(intent2, battle, log);
                    if (!battle.isOver()) continue;
                    break block0;
                }
                break;
            }
            case ATTACK: {
                for (int i = 0; i < intent.hits; ++i) {
                    double d = this.attackPower(this.attackBase(intent));
                    boolean bl = actor.nextHitBecomesHeal;
                    int n = actor.hp;
                    Hit hit = actor.receiveAttack(d);
                    battle.hitSound(actor, hit);
                    battle.afterDamage(this, actor, hit, true);
                    log.info("  " + this.name + " " + (intent.name.isEmpty() ? "\u653b\u51fb" : intent.name) + (String)(intent.hits > 1 ? "\uff08\u7b2c" + (i + 1) + "/" + intent.hits + "\u6bb5\uff09" : "") + (bl ? " \u7684\u4f24\u5bb3\u53d8\u6210\u56de\u8840\uff1a" + n + " \u2192 " + actor.hp : "\uff1a\u5bf9 " + actor.name + " \u9020\u6210 " + hit.dealt + " \u70b9\u4f24\u5bb3" + (String)(hit.blocked > 0 ? "\uff08\u683c\u6321/\u9632\u5fa1\u5438\u6536 " + hit.blocked + "\uff09" : "")));
                    if (battle.isOver()) break block0;
                }
                break;
            }
            case POISON: 
            case WEAKEN: 
            case VULNERABLE: {
                StatusType statusType;
                StatusType statusType2 = intent.kind == Intent.Kind.POISON ? StatusType.POISON : (statusType = intent.kind == Intent.Kind.WEAKEN ? StatusType.WEAKEN : StatusType.VULNERABLE);
                if (statusType == StatusType.POISON) {
                    battle.applyPoison(this, actor, intent.value);
                } else {
                    actor.addStatus(statusType, intent.value);
                }
                log.info("  " + this.name + " \u65bd\u52a0" + statusType.cn + " " + intent.value + "\uff08\u73b0 " + actor.statusOf(statusType) + " " + statusType.unit() + "\uff09");
                break;
            }
            case BLOCK: {
                this.blockPoints += intent.value;
                log.info("  " + this.name + " \u83b7\u5f97 " + intent.value + " \u70b9\u683c\u6321\uff08\u5269\u4f59 " + this.blockPoints + "\uff09");
                break;
            }
            case HEAL: {
                int n = this.hp;
                this.heal(intent.value);
                log.info("  " + this.name + " \u56de\u590d " + (this.hp - n) + " \u70b9\u751f\u547d\uff08" + this.hp + "/" + this.maxHp + "\uff09");
                break;
            }
            case DRAW: {
                this.drawCards(intent.value);
                log.info("  " + this.name + " \u62bd " + intent.value + " \u5f20\u724c");
                break;
            }
            case BUFF: {
                int n = Math.min(intent.value, Math.max(0, this.strengthCap - this.strength));
                this.strength += n;
                log.info("  " + this.name + " \u653b\u51fb\u5f3a\u5316 +" + n + "\uff08\u672c\u573a\u6bcf\u6bb5\u4f24\u5bb3 +" + this.strength + "\uff09");
                break;
            }
            case CLEANSE: {
                StatusType statusType = this.clearOneNegativeStatus(null);
                log.info("  " + this.name + " \u8c03\u914d\u89e3\u836f\uff1a" + (String)(statusType == null ? "\u6ca1\u6709\u8d1f\u9762\u72b6\u6001\u9700\u8981\u6e05\u9664" : "\u6e05\u9664" + statusType.cn));
                break;
            }
            case REST: {
                log.info("  " + this.name + " " + intent.name + "\uff0c\u672c\u56de\u5408\u4e0d\u884c\u52a8");
                break;
            }
            default: {
                throw new IllegalStateException("\u672a\u77e5\u610f\u56fe\uff1a" + String.valueOf((Object)intent.kind));
            }
        }
    }
}

