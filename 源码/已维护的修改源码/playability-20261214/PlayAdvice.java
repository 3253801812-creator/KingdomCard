package cardgame;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Set;

/** Read-only view of combat state. Never roll random numbers or spend a trigger. */
final class PlayAdvice {
    private PlayAdvice() {}
    // Keep the original battle engine binary intact. Its ordinary relic methods consume the bonus.
    private static final VarHandle TRIGGERS = triggerSet();
    private static VarHandle triggerSet() {
        try {
            return MethodHandles.privateLookupIn(Battle.class, MethodHandles.lookup())
                .findVarHandle(Battle.class, "relicTriggers", Set.class);
        } catch (ReflectiveOperationException | SecurityException unavailable) {
            return null;
        }
    }
    static boolean ready(Battle b, Relic relic) {
        return b != null && TRIGGERS != null && b.hero.hasRelic(relic)
            && !((Set<?>)TRIGGERS.get(b)).contains(relic);
    }
    static boolean seal(Battle b, Card c) {
        return c.type == CardType.FUNCTION && ready(b, Relic.WARLOCK_SEAL);
    }
    static int attacks(Actor a) {return Math.max(0, a.effectiveAttackCap() - a.playedAttacks);}
    static int functions(Actor a) {return Math.max(0, a.effectiveFunctionCap() - a.playedFunctions);}
    static boolean freeAttack(Actor a, Card c) {
        return c.slotFree || a.freePlayThisTurn || a.hasEquipEffect(EquipEffect.HERMES_FEATHER);
    }
    static String blocked(Battle b, Actor a, Card c) {
        if (a.frozenTurn) return "冰冻中，无法行动";
        if (a.noMoreCardsThisTurn) return "本回合已停止出牌";
        if (a.canPlay(c) || b != null && b.hero == a && seal(b,c)) return "";
        if ("052".equals(c.id) && a.equipWeapon == null) return "请先装备武器";
        if ("086".equals(c.id) && functions(a)==0)
            return attacks(a)==0 && !freeAttack(a,c) ? "缺攻击槽和功能槽" : "还需 1 个功能槽";
        if ("054".equals(c.id) && !a.sevenUsed) return "首用需 2 个攻击槽";
        if ("053".equals(c.id)) return "至少需 1 个攻击槽";
        return c.type==CardType.ATTACK ? "攻击槽已用完" : "功能槽已用完";
    }
    static String cost(Battle b, Hero h, Card c) {
        if ("053".equals(c.id)) return "消耗全部攻击槽（剩 "+attacks(h)+"）";
        if (h.freePlayThisTurn) return "本回合免槽";
        if (seal(b,c)) return "解缚纹章免槽";
        if (c.type==CardType.ATTACK) {
            if ("086".equals(c.id)) return freeAttack(h,c) ? "功能槽 ×1" : "攻击槽 ×1  +  功能槽 ×1";
            if (freeAttack(h,c)) return "不占攻击槽";
            return "054".equals(c.id) && !h.sevenUsed ? "首用攻击槽 ×2" : "攻击槽 ×1";
        }
        return c.slotFree ? "不占槽位" : "功能槽 ×1";
    }
    static int keep(Hero h) {
        return h.starterDeckMode() ? Math.min(h.handLimit(),Settings.endTurnKeep) : h.handLimit();
    }
    static String endHint(Hero h) {
        int size=h.hand.size(), limit=keep(h);
        int discard=Math.min(size,Math.max(0,size-limit)+h.endDiscardPending);
        if (h.skipDiscardThisTurn) return "本回合保留全部手牌";
        if (discard==0) return "结束时无需弃牌";
        return "结束时预计弃 "+discard+" 张";
    }
    static String preview(Battle b, Hero h, Enemy foe, Card c) {
        if (c.type==CardType.EQUIPMENT) {
            Card old=h.equipped(c.equip);
            return old==null ? "装备至"+c.equip.cn+"栏" : "替换并销毁「"+old.name+"」";
        }
        if (c.special==Special.MAGNET) {
            Card last=h.lastPlayed;
            if(last==null) return "尚未出牌，无法复制";
            if(last.special==Special.MAGNET || last.destroysOnUse()) return "无法复制「"+last.name+"」";
            return "本场复制「"+last.name+"」";
        }
        boolean shadow="082".equals(c.id);
        if (!shadow && c.damage<=0 && c.special!=Special.SLOT_STRIKE) return "";
        boolean attack=c.type==CardType.ATTACK;

        int base=c.damage;
        if ("051".equals(c.id)) base=Math.min(25,Math.abs(h.hp-foe.hp));
        if ("053".equals(c.id)) base=9*attacks(h);
        if (c.special==Special.CRUSH) {
            if (h instanceof Beggar && h.hand.size()==1) return "按出牌后的手牌数结算";
            base*=Math.max(0,h.hand.size()-1);
        }
        if (c.dmgIfFoeUnblocked>0 && foe.blockPoints==0) base=c.dmgIfFoeUnblocked;
        if (c.dmgIfNoAttackInHand>0) {
            if (h instanceof Beggar && h.hand.size()==1) return "按补牌后的手牌结算";
            long count=h.hand.stream().filter(x->x.type==CardType.ATTACK).count();
            base=count>(attack?1:0)?(base+1)/2:c.dmgIfNoAttackInHand;
        }
        if (c.rampStep>0 && b!=null) base=Math.min(c.rampCap,base+b.rampHold(h,c));
        if (c.special==Special.SLOT_STRIKE) base=3*Math.max(1,attacks(h)+(freeAttack(h,c)?1:0));
        if (attack && !h.bowUsedThisTurn) base+=h.equipAmount(EquipEffect.WOODEN_BOW);
        base+=c.nextUseDamageBonus+(attack?h.nextAttackPotionBonus:0);
        if (h.doubleNextAttack) base*=2;
        if (attack && ready(b,Relic.HUNTER_FANG)) base+=2;
        if (shadow) base=6+h.nextAttackPotionBonus+c.nextUseDamageBonus;
        if ("051".equals(c.id) && base==0) return "生命相同，预计伤害 0";
        boolean pierce=attack && (c.special==Special.PIERCE || h.hasEquipEffect(EquipEffect.PIERCING_LANCE));
        if (c.hits>1) {
            if (attack && h.hasEquipEffect(EquipEffect.SLINGSHOT)) return c.hits+" 段独立结算，每段可能反噬";
            return c.hits+" 段攻击  ·  首段预计伤害 "+hit(h,foe,attack,pierce,base).dealt;
        }
        Hit hit=hit(h,foe,attack,pierce,base);
        if (attack && !shadow && h.hasEquipEffect(EquipEffect.SLINGSHOT)) {
            int high=hit(h,foe,true,pierce,base+2).dealt;
            return "预计伤害 "+hit.dealt+"～"+high+"，可能反噬";
        }
        if (!pierce && foe.nextHitBecomesHeal) return "本次伤害将转为治疗";
        if (hit.dealt>=foe.hp && foe.hp>0 && !foe.hand.stream().anyMatch(x->x.special==Special.DEATHWARD)) return "预计致命  ·  "+foe.hp+" → 0";
        return "预计伤害 "+hit.dealt+(hit.blocked>0?"  ·  抵挡 "+hit.blocked:"")+
            "  ·  "+foe.hp+" → "+Math.max(0,foe.hp-hit.dealt);
    }
    private static Hit hit(Hero h,Enemy foe,boolean attack,boolean pierce,int base) {
        double power=h.damagePower(base,attack);
        if(pierce) return new Hit(foe.incomingAttackDamage(power),0);
        return attack?foe.previewAttack(power):foe.previewEffectDamage(power);
    }
}
