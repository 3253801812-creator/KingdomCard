package cardgame;
import java.util.*;
import java.nio.file.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.List;
public class PlayTest {
 static int tests=0,plays,ends;
 static void check(boolean pass,String why){if(!pass)throw new AssertionError(why);tests++;}
 static Card card(String id){return Objects.requireNonNull(CardBook.byId(id),id);}
 static void key(JComponent v, String name){v.getActionMap().get(name).actionPerformed(new ActionEvent(v,0,name));}
 static void draw(Component c,String name) {
  BufferedImage img=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB);
  Graphics2D g=img.createGraphics();c.paint(g);g.dispose();
  try{ImageIO.write(img,"png",new File(name+".png"));}catch(IOException e){throw new RuntimeException(e);}
 }
 static void mouse(CardView v,int event,int btn){v.dispatchEvent(new MouseEvent(v,event,System.currentTimeMillis(),0,60,80,1,false,btn));}
 static Object get(Object o,String name){try{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new RuntimeException(e);}}
 static void dialog(String title,String shot,Runnable action) {
  boolean[] seen={false};
  javax.swing.Timer timer=new javax.swing.Timer(220,e->{
    for(Window win:Window.getWindows()) if(win instanceof JDialog d && d.isShowing() && d.getTitle().equals(title)){
      seen[0]=true; draw(d.getContentPane(),shot);
      d.dispose();return;
    }
  });timer.setRepeats(false); timer.start();action.run();timer.stop();check(seen[0],title);
 }
 static void verify() throws Exception {
  Sound.setEnabled(false);
  var r=new Random(73);
  var h=new Knight(r);h.enableStarterDeck();
  var foe=Enemies.forMapNode(1,false,false,r);
  var b=new Battle(h,foe,r,null,new SilentLog());b.prepare();h.beginDeckBattle();
  h.hand.addAll(List.of(card("087"),card("052"),card("054"),card("086"),card("027"),card("013")));
  h.playedAttacks=1;h.playedFunctions=2;foe.blockPoints=2;
  String reason=PlayAdvice.blocked(b,h,card("052"));
  check(reason.contains("武器"),reason);
  check(PlayAdvice.blocked(b,h,card("054")).contains("2"),"seven");
  check(PlayAdvice.blocked(b,h,card("086")).contains("功能"),"cross");
  check(PlayAdvice.endHint(h).contains("弃 2"),"discard");
  h.skipDiscardThisTurn=true;check(PlayAdvice.endHint(h).contains("全部"),"keep");h.skipDiscardThisTurn=false;
  check(PlayAdvice.blocked(b,h,card("027")).isEmpty(),"equipment");
  h.addRelic(Relic.WARLOCK_SEAL);
  check(PlayAdvice.blocked(b,h,card("013")).isEmpty(),"relic");
  check(PlayAdvice.preview(b,h,foe,card("087")).contains("伤害 3"),"preview");
  check(foe.blockPoints==2 && h.playedAttacks==1,"no side effects");
  var frame=new JFrame();frame.setUndecorated(true);frame.setLocation(-6000,-6000);
  var panel=new BattlePanel(); frame.setContentPane(panel);frame.setSize(1160,720);frame.setVisible(true);
  panel.setController(new BattlePanel.Controller(){
   public void onPlayCard(int i){plays++;} public void onEndTurn(){ends++;}
   public void onUseSkill(){} public void onUsePotion(int i){throw new AssertionError("empty slot");}
  });
  panel.attach(b,h,foe,1,12);panel.setTurnText(panel.turnText(h));panel.enterPlayMode();panel.suppressBannerForTest(true);frame.validate();
  for(int i=0;i<50;i++)panel.tick(1);
  draw(panel,"battle");
  var v=panel.handViews().get(0);
  mouse(v,504,0);for(int i=0;i<20;i++)panel.tick(1);draw(panel,"hover");
  check(((ActorPanel)get(panel,"enemyCard")).previewForTest().contains("伤害 3"),"damage hover");
  check(((ActorPanel)get(panel,"heroCard")).previewForTest().contains("格挡"),"shield hover");
  mouse(v,505,0);
  dialog("卡牌详情","detail",()->mouse(v,501,3));
  mouse(v,501,2);check(plays==0,"mouse safety");
  BattlePanel.click(panel.handViews().get(1));check(plays==0 && panel.promptLabelForTest().getText().contains("武器"),"blocked");
  key(panel,"potion1Hotkey");check(panel.modeName().equals("PLAY"),"empty potion");
  dialog("查看牌堆","browser",()->BattlePanel.click((Component)get(panel,"deckBtn")));
  dialog("查看牌堆","discard",()->BattlePanel.click((Component)get(panel,"discardPileBtn")));
  var browser=new PileBrowser(h,2,()->{});
  check(browser.matches().size()==24,"master");browser.query.setText("斩");
  check(browser.matches().stream().allMatch(c->c.name.contains("斩")),"search");
  browser.query.setText("");browser.filters[1].setSize(84,37);BattlePanel.click(browser.filters[1]);check(browser.matches().size()==12,"type filter");
  key(panel,"card1");panel.enterPlayMode();key(panel,"card1");check(plays==1,"held key input");
  key(panel,"card1-release");key(panel,"card1");check(plays==2,"release");key(panel,"card1-release");
  panel.enterPlayMode();key(panel,"endTurnHotkey");check(panel.modeName().equals("IDLE") && ends==1,"end");key(panel,"endTurnHotkey-release");
  List<Integer> chosen=new ArrayList<>();panel.enterDiscardMode(1,"【突围】",chosen::addAll);
  key(panel,"card1");key(panel,"card1-release");key(panel,"card2");key(panel,"card2-release");key(panel,"confirmChoice");key(panel,"confirmChoice-release");check(chosen.equals(List.of(0)),"maximum picks");
  panel.enterDiscardMode(1,"【巧变】",l->check(l.isEmpty(),"cancelled"));key(panel,"battle-menu");key(panel,"battle-menu-release");check(panel.modeName().equals("IDLE"),"cancel");
  panel.enterDiscardMode(1,"【巧变】",chosen::addAll);BattlePanel.click(panel.handViews().get(1));check(chosen.equals(List.of(0,1)),"quick skill");
  panel.enterPlayMode();
  var h2=new Knight(r);h2.enableStarterDeck();h2.beginDeckBattle();
  var b2=new Battle(h2,Enemies.forStage(1,r),r,null,new SilentLog());
  h2.addRelic(Relic.WARLOCK_SEAL);h2.playedFunctions=2;h2.hand.add(card("013"));
  check(b2.playCard(h2,0) && !PlayAdvice.blocked(b2,h2,card("013")).isEmpty(),"relic consumed exactly once");
  for(HeroKind kind:HeroKind.values()){
    var a=kind.create(r);a.enableStarterDeck();a.beginDeckBattle();var enemy=Enemies.forStage(1,r);
    var skills=new SkillPanel();skills.setHero(a);skills.setSize(314,264);draw(skills,kind.name());
    check(skills.rowCountForTest()==a.skills().size(),"skills missing: "+kind);
    Battle game=new Battle(a,enemy,r,null,new SilentLog());
    for(Card c:CardBook.all()){
     a.hand.clear();a.hand.add(c);PlayAdvice.preview(game,a,enemy,c);PlayAdvice.cost(game,a,c);
     check(a.canPlay(c)==PlayAdvice.blocked(game,a,c).isEmpty(),kind+" "+c.name);
    }
  }
  var path=Path.of("guard-save.txt");Settings.savePath=path.toAbsolutePath().toString();
  check(SaveGame.load()!=null,"read save");AdventureGuard.backup(path);
  check(Files.mismatch(path,Path.of("guard-save.txt.previous"))==-1,"backup");
  var select=new HeroSelectPanel();frame.setContentPane(select);frame.validate();
  dialog("开始新冒险","guard",()->select.robotStep(0));check(!select.readyForTest(),"cancel new run");
  check(RuleGuide.overview().contains("右键"),"guide");
  check(RuleGuide.details().contains("Enter"),"keys");
  frame.dispose();
 }
 public static void main(String[]args)throws Exception{
  try {SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS "+tests+" UI and combat checks");System.exit(0);}
  catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
}
