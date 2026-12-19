/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.Battle;
import cardgame.Bellwether;
import cardgame.Card;
import cardgame.CardLibrary;
import cardgame.CardPoolCatalog;
import cardgame.CardRarity;
import cardgame.CardType;
import cardgame.Hero;
import cardgame.HighPriest;
import cardgame.Knight;
import cardgame.Magnate;
import cardgame.StatusType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

final class HeroSkillResolver {
    private final Battle battle;

    HeroSkillResolver(Battle battle) {
        this.battle = battle;
    }

    boolean useActiveSkill(Hero hero) {
        if (!hero.canUseSkill()) {
            this.battle.log.info("!! " + hero.name + " \u73b0\u5728\u7528\u4e0d\u4e86\u4e3b\u52a8\u6280\u80fd\uff08" + hero.skillUsesText() + "\uff09\u3002");
            return false;
        }
        if (hero instanceof Magnate) {
            return this.magnateSkill((Magnate)hero);
        }
        if (hero instanceof Knight) {
            return this.knightSkill((Knight)hero);
        }
        if (hero instanceof HighPriest) {
            return this.highPriestSkill((HighPriest)hero);
        }
        this.battle.log.info("!! " + hero.name + " \u6ca1\u6709\u53ef\u4ee5\u4e3b\u52a8\u4f7f\u7528\u7684\u6280\u80fd\u3002");
        return false;
    }

    private boolean highPriestSkill(HighPriest highPriest) {
        List<Integer> list;
        if (highPriest.skillBlockedReason() != null) {
            this.battle.log.info("!! \u3010\u795e\u5370\u3011" + highPriest.skillBlockedReason());
            return false;
        }
        List<Integer> list2 = list = highPriest == this.battle.hero ? this.battle.player.chooseCards(this.battle, highPriest, 2, "\u3010\u795e\u5370\u3011\u9009\u62e9\u4e24\u5f20\u540c\u7a00\u6709\u5ea6\u7684\u724c\u9500\u6bc1\uff08\u4ec5\u672c\u573a\u6218\u6597\uff09") : HighPriest.sealPair(highPriest);
        if (list == null || list.size() != 2 || list.get(0) == null || list.get(1) == null || list.get(0).equals(list.get(1))) {
            return false;
        }
        int n = list.get(0);
        int n2 = list.get(1);
        if (n < 0 || n2 < 0 || n >= highPriest.hand.size() || n2 >= highPriest.hand.size()) {
            return false;
        }
        Card card = (Card)highPriest.hand.get(n);
        Card card2 = (Card)highPriest.hand.get(n2);
        CardRarity cardRarity = CardLibrary.rarity(card);
        if (cardRarity != CardLibrary.rarity(card2)) {
            this.battle.log.info("!! \u3010\u795e\u5370\u3011\u4e24\u5f20\u6750\u6599\u7a00\u6709\u5ea6\u5fc5\u987b\u76f8\u540c\uff0c\u672a\u9500\u6bc1\u4efb\u4f55\u724c");
            return false;
        }
        List<Card> list3 = HighPriest.higherCards(cardRarity, CardPoolCatalog.forHero(highPriest));
        if (list3.isEmpty()) {
            this.battle.log.info("!! \u3010\u795e\u5370\u3011\u5f53\u524d\u6ca1\u6709\u66f4\u9ad8\u7a00\u6709\u5ea6\u7684\u724c\uff0c\u672a\u9500\u6bc1\u4efb\u4f55\u724c");
            return false;
        }
        highPriest.hand.remove(Math.max(n, n2));
        highPriest.hand.remove(Math.min(n, n2));
        this.battle.shadowOnLost(highPriest, card);
        this.battle.shadowOnLost(highPriest, card2);
        Card card3 = list3.get(this.battle.rnd.nextInt(list3.size())).temporaryCopy();
        highPriest.hand.add(card3);
        highPriest.markSkillUsed();
        this.battle.log.info(highPriest.name + " \u4f7f\u7528\u3010\u795e\u5370\u3011\uff1a\u672c\u573a\u9500\u6bc1\u300c" + card.name + "\u300d\u300c" + card2.name + "\u300d\uff0c\u4e34\u65f6\u83b7\u5f97\u300c" + card3.name + "\u300d\uff08" + CardLibrary.rarity((Card)card3).cn + "\uff09");
        this.battle.isOver();
        return true;
    }

    private boolean knightSkill(Knight knight) {
        if (knight.skillBlockedReason() != null) {
            return false;
        }
        List<Integer> list = this.battle.pickDiscardIndices(knight, 1, "\u3010\u7a81\u56f4\u3011\u5f03\u7f6e 1 \u5f20\u724c\uff1a\u672c\u56de\u5408\u653b\u51fb\u69fd +1\uff0c\u653b\u51fb\u724c\u989d\u5916\u6478 1 \u5f20");
        if (!this.validSkillSelection(knight, list, 1)) {
            return false;
        }
        Card card = (Card)knight.hand.get(list.get(0));
        this.battle.removeIndices(knight, list);
        ++knight.turnAttackCapBonus;
        knight.markSkillUsed();
        if (card.type == CardType.ATTACK) {
            knight.drawCards(1);
        }
        this.battle.log.info(knight.name + " \u4f7f\u7528\u3010\u7a81\u56f4\u3011\uff1a\u5f03\u7f6e\u300c" + card.name + "\u300d\uff0c\u672c\u56de\u5408\u653b\u51fb\u69fd +1" + (card.type == CardType.ATTACK ? "\uff0c\u6478 1 \u5f20\u724c" : ""));
        this.battle.isOver();
        return true;
    }

    private boolean magnateSkill(Magnate magnate) {
        if (magnate.skillBlockedReason() != null) {
            this.battle.log.info("!! \u3010\u8d22\u4ee4\u3011\u9700\u8981\u81f3\u5c11 3 \u5f20\u624b\u724c\u3002");
            return false;
        }
        List<Integer> list = this.battle.pickDiscardIndices(magnate, 3, "\u3010\u8d22\u4ee4\u3011\u5f03\u7f6e 3 \u5f20\u624b\u724c\uff0c\u7136\u540e\u6478 3 \u5f20");
        if (!this.validSkillSelection(magnate, list, 3)) {
            return false;
        }
        this.battle.removeIndices(magnate, list);
        magnate.drawCards(3);
        magnate.markSkillUsed();
        this.battle.log.info(magnate.name + " \u4f7f\u7528\u3010\u8d22\u4ee4\u3011\uff1a\u5f03 3 \u5f20\uff0c\u6478 3 \u5f20\uff0c\u624b\u724c " + magnate.hand.size());
        this.battle.isOver();
        return true;
    }

    private boolean validSkillSelection(Actor actor, List<Integer> list, int n) {
        if (list == null || list.size() != n) {
            return false;
        }
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (Integer n2 : list) {
            if (n2 != null && n2 >= 0 && n2 < actor.hand.size() && hashSet.add(n2)) continue;
            return false;
        }
        return true;
    }

    boolean qiaobianBefore(Hero hero, int n) {
        if (!(hero instanceof Bellwether) || !hero.starterDeckMode()) {
            return false;
        }
        Bellwether bellwether = (Bellwether)hero;
        if (bellwether.qiaobianLeft() <= 0 || hero.hand.isEmpty()) {
            return false;
        }
        String string = Bellwether.phaseName(n);
        List<Integer> list = this.battle.player.chooseQiaobianDiscard(this.battle, bellwether, n);
        if (list == null || list.isEmpty() || list.get(0) < 0 || list.get(0) >= bellwether.hand.size()) {
            this.battle.log.info("  \u2605 \u9886\u5934\u7f8a\u3010\u5de7\u53d8\u3011\uff1a\u6ca1\u6709\u9009\u51fa\u8981\u5f03\u7684\u724c\uff0c" + string + "\u9636\u6bb5\u7167\u5e38\u8fdb\u884c");
            return false;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        arrayList.add(list.get(0));
        String string2 = ((Card)bellwether.hand.get((int)list.get((int)0).intValue())).name;
        this.battle.removeIndices(bellwether, arrayList);
        bellwether.useQiaobian();
        this.battle.log.info("  \u2605 \u9886\u5934\u7f8a\u3010\u5de7\u53d8\u3011\u5f03\u7f6e\u300c" + string2 + "\u300d\uff0c\u8df3\u8fc7" + string + "\u9636\u6bb5\uff08\u672c\u56de\u5408\u8fd8\u5269 " + bellwether.qiaobianLeft() + " \u6b21\uff09");
        this.qiaobianReward(bellwether, n);
        return true;
    }

    private void qiaobianReward(Bellwether bellwether, int n) {
        if (n == 1) {
            List<Card> list = bellwether.takeFromDiscardPile(2);
            if (list.isEmpty()) {
                this.battle.log.info("  \u2192 \u5f03\u724c\u5806\u662f\u7a7a\u7684\uff0c\u4ec0\u4e48\u4e5f\u6ca1\u62ff\u56de\u6765\uff08\u624b\u724c " + bellwether.hand.size() + "\uff09");
            } else {
                this.battle.log.info("  \u2192 \u4ece\u5f03\u724c\u5806\u53d6\u56de " + list.size() + " \u5f20\uff1a" + HeroSkillResolver.names(list) + "\uff08\u624b\u724c " + bellwether.hand.size() + "\uff09");
            }
        } else if (n == 2) {
            StatusType statusType = this.pickNegativeToClear(bellwether);
            int n2 = bellwether.hp;
            bellwether.heal(8);
            this.battle.log.info("  \u2192 " + (String)(statusType == null ? "\u8eab\u4e0a\u6ca1\u6709\u8d1f\u9762\u72b6\u6001\u53ef\u6e05" : "\u6e05\u9664\u3010" + statusType.cn + "\u3011") + "\uff0c\u56de\u590d " + (bellwether.hp - n2) + " \u70b9\u751f\u547d\uff08" + bellwether.hp + "/" + bellwether.maxHp + "\uff09");
        } else if (n == 3) {
            List<Card> list = bellwether.topOfDrawPile(2);
            if (list.isEmpty()) {
                this.battle.log.info("  \u2192 \u724c\u5806\u5df2\u7ecf\u7a7a\u4e86\uff0c\u6ca1\u724c\u53ef\u770b");
                return;
            }
            List<Integer> list2 = this.battle.player.chooseOptions(this.battle, bellwether, new String[]{"\u7f6e\u5165\u5f03\u724c\u5806", "\u7559\u5728\u724c\u5806"}, 1, "\u3010\u5de7\u53d8\u3011\u4f60\u770b\u5230\u724c\u5806\u9876 " + list.size() + " \u5f20\uff1a" + HeroSkillResolver.names(list) + " \u2014\u2014 \u628a\u5b83\u4eec\u7f6e\u5165\u5f03\u724c\u5806\u5417\uff1f");
            if (list2 != null && !list2.isEmpty() && list2.get(0) == 0) {
                List<Card> list3 = bellwether.millTopOfDrawPile(list.size());
                this.battle.log.info("  \u2192 \u628a\u8fd9 " + list3.size() + " \u5f20\u7f6e\u5165\u5f03\u724c\u5806\uff1a" + HeroSkillResolver.names(list3));
            } else {
                this.battle.log.info("  \u2192 \u8fd9 " + list.size() + " \u5f20\u7559\u5728\u724c\u5806\u91cc\uff1a" + HeroSkillResolver.names(list));
            }
        }
    }

    private StatusType pickNegativeToClear(Bellwether bellwether) {
        ArrayList<StatusType> arrayList = new ArrayList<StatusType>();
        StatusType[] statusTypeArray = StatusType.values();
        for (int i = 0; i < statusTypeArray.length; ++i) {
            if (!statusTypeArray[i].negative() || bellwether.statusOf(statusTypeArray[i]) <= 0) continue;
            arrayList.add(statusTypeArray[i]);
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        if (arrayList.size() == 1) {
            return bellwether.clearOneNegativeStatus((StatusType)((Object)arrayList.get(0)));
        }
        String[] stringArray = new String[arrayList.size()];
        for (int i = 0; i < arrayList.size(); ++i) {
            stringArray[i] = ((StatusType)((Object)arrayList.get((int)i))).cn + "\uff08" + bellwether.statusOf((StatusType)((Object)arrayList.get(i))) + ((StatusType)((Object)arrayList.get(i))).unit() + "\uff09";
        }
        List<Integer> list = this.battle.player.chooseOptions(this.battle, bellwether, stringArray, 1, "\u3010\u5de7\u53d8\u3011\u6e05\u9664\u54ea\u4e00\u79cd\u8d1f\u9762\u72b6\u6001\uff1f");
        int n = list != null && !list.isEmpty() && list.get(0) >= 0 && list.get(0) < arrayList.size() ? list.get(0) : 0;
        return bellwether.clearOneNegativeStatus((StatusType)((Object)arrayList.get(n)));
    }

    private static String names(List<Card> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (int i = 0; i < list.size(); ++i) {
            arrayList.add(list.get((int)i).name);
        }
        return Battle.join(arrayList);
    }
}

