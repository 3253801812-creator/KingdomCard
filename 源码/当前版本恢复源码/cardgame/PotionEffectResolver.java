/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Hero;
import cardgame.Hit;
import cardgame.Potion;
import cardgame.Sound;
import cardgame.StatusType;

final class PotionEffectResolver {
    private PotionEffectResolver() {
    }

    static boolean use(Battle battle, Hero hero, int n) {
        if (hero == null || hero != battle.hero) {
            return false;
        }
        Potion potion = hero.potionAt(n);
        Actor actor = battle.other(hero);
        if (potion == null || hero.isDead() || actor.isDead() || battle.isFinished()) {
            return false;
        }
        String string = PotionEffectResolver.apply(battle, hero, actor, potion);
        if (string == null) {
            return false;
        }
        hero.removePotion(n);
        Sound.blip();
        battle.log.info(">> " + hero.name + " \u4f7f\u7528\u3010" + potion.name + "\u3011\uff1a" + string);
        battle.isOver();
        return true;
    }

    private static String apply(Battle battle, Hero hero, Actor actor, Potion potion) {
        switch (potion.kind) {
            case HEAL: {
                hero.heal(potion.amount);
                return "\u56de\u590d" + potion.amount + "\u70b9\u751f\u547d";
            }
            case BLOCK: {
                hero.blockPoints += potion.amount;
                return "\u83b7\u5f97" + potion.amount + "\u70b9\u683c\u6321";
            }
            case DRAW: {
                hero.drawCards(potion.amount);
                return "\u62bd" + potion.amount + "\u5f20\u724c";
            }
            case POISON: {
                int n = battle.applyPoison(hero, actor, potion.amount);
                return "\u7ed9" + actor.name + "\u65bd\u52a0" + n + "\u5c42\u4e2d\u6bd2";
            }
            case STRENGTH: {
                hero.potionDamageBonus += potion.amount;
                return "\u672c\u573a\u6218\u6597\u4f24\u5bb3+" + potion.amount;
            }
            case WEAK: {
                actor.addStatus(StatusType.WEAKEN, potion.amount);
                return "\u4f7f" + actor.name + "\u865a\u5f31" + potion.amount + "\u56de\u5408";
            }
            case VULNERABLE: {
                actor.addStatus(StatusType.VULNERABLE, potion.amount);
                return "\u4f7f" + actor.name + "\u6613\u4f24" + potion.amount + "\u56de\u5408";
            }
            case CLEANSE: {
                return "\u6e05\u9664" + hero.clearNegativeStatuses() + "\u79cd\u8d1f\u9762\u72b6\u6001";
            }
            case TACTICS: {
                hero.drawCards(potion.amount);
                ++hero.turnAttackCapBonus;
                return "\u62bd" + potion.amount + "\u5f20\u724c\uff0c\u672c\u56de\u5408\u653b\u51fb\u69fd+1";
            }
            case CHARGE: {
                hero.nextAttackPotionBonus += potion.amount;
                return "\u672c\u56de\u5408\u4e0b\u4e00\u5f20\u653b\u51fb\u724c\u9996\u6bb5\u57fa\u7840\u4f24\u5bb3+" + potion.amount;
            }
            case RESERVE: {
                hero.nextTurnBlock += potion.amount;
                return "\u4e0b\u4e00\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u65f6\u83b7\u5f97" + potion.amount + "\u70b9\u683c\u6321";
            }
        }
        return PotionEffectResolver.applyAdvanced(battle, hero, actor, potion);
    }

    private static String applyAdvanced(Battle battle, Hero hero, Actor actor, Potion potion) {
        switch (potion.kind) {
            case FIRE: {
                return "\u5bf9" + actor.name + "\u9020\u6210" + PotionEffectResolver.damage(battle, actor, potion.amount) + "\u70b9\u4f24\u5bb3";
            }
            case REGENERATION: {
                hero.potionRegenTurns += 3;
                return "\u63a5\u4e0b\u6765" + hero.potionRegenTurns + "\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u65f6\u5404\u56de\u590d4\u70b9\u751f\u547d";
            }
            case FOCUS: {
                hero.turnFunctionCapBonus += potion.amount;
                return "\u672c\u56de\u5408\u529f\u80fd\u69fd+" + potion.amount;
            }
            case ACID: {
                int n = Math.min(actor.blockPoints, potion.amount);
                actor.blockPoints -= n;
                actor.addStatus(StatusType.VULNERABLE, 1);
                return "\u79fb\u9664" + actor.name + n + "\u70b9\u683c\u6321\uff0c\u5e76\u65bd\u52a01\u56de\u5408\u6613\u4f24";
            }
            case IRONSKIN: {
                hero.potionAttackReduction += potion.amount;
                return "\u5230\u4e0b\u4e2a\u81ea\u8eab\u56de\u5408\u5f00\u59cb\u524d\uff0c\u6bcf\u6bb5\u53d7\u5230\u7684\u653b\u51fb\u4f24\u5bb3\u51cf\u5c11" + hero.potionAttackReduction + "\u70b9";
            }
            case DRAIN: {
                int n = PotionEffectResolver.damage(battle, actor, potion.amount);
                hero.heal(n);
                return "\u5bf9" + actor.name + "\u9020\u6210" + n + "\u70b9\u4f24\u5bb3\uff0c\u56de\u590d\u7b49\u91cf\u751f\u547d";
            }
        }
        return null;
    }

    private static int damage(Battle battle, Actor actor, int n) {
        int n2 = actor.hp;
        Hit hit = actor.receiveEffectDamage(battle.hero.abilityDamage(n));
        battle.afterDamage(battle.hero, actor, hit, false);
        int n3 = Math.min(n2, hit.dealt);
        battle.heroDealtDamage(actor, n3);
        battle.hitSound(actor, hit);
        return n3;
    }
}

