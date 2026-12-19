package cardgame;
import java.util.*;
public class PreviewTest {
 public static void main(String[]args){
  Sound.setEnabled(false); int count=0, bad=0;
  for(HeroKind kind:HeroKind.values()) for(Card c:CardBook.all()) for(int mode=0;mode<3;mode++){
   if (c.type!=CardType.ATTACK || c.hits>1) continue;
   var r=new Random(51);
   Hero h=kind.create(r); h.enableStarterDeck();
   Enemy e=Enemies.forStage(1,r);Battle b=new Battle(h,e,r,null,new SilentLog());b.prepare();h.beginDeckBattle();h.hand.add(c);
   e.hp=e.maxHp=120;
   if(mode>0){h.hand.add(CardBook.byId("001"));h.nextAttackPotionBonus=3;h.doubleNextAttack=true;e.blockPoints=4;h.addRelic(Relic.HUNTER_FANG);}
   if(mode==2){e.addStatus(StatusType.VULNERABLE,1);h.addStatus(StatusType.WEAKEN,1);}
   if(!h.canPlay(c))continue;
   String txt=PlayAdvice.preview(b,h,e,c);
   if(!txt.startsWith("预计伤害 ")) continue;
   int estimate=Integer.parseInt(txt.split(" ")[1]);int hp=e.hp;
   if(!b.playCard(h,0))throw new AssertionError(c.name);
   count++;
   if(estimate!=hp-e.hp){System.out.println(kind+" "+c.id+" mode "+mode+" predicted "+estimate+" actual "+(hp-e.hp));bad++;}
  }
  System.out.println(count+" compared, "+bad+" mismatches");
  if(bad!=0)System.exit(1);
 }
}
