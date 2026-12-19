package cardgame;
import java.nio.file.*;
import javax.swing.*;
import java.util.*;
import java.awt.*;
import java.util.concurrent.atomic.*;
public class RunTest {
 static GameFrame f;
 static boolean seenNode,done;
 static int turns=0, steps=0;
 static Set<String> screens=new LinkedHashSet<>();
 static long start;
 static void drive(boolean resume) {
    String s=f.currentScreen();
    if(screens.add(s)) System.out.println("Screen "+s);
    switch(s) {
      case "title" -> f.robotStartTitle();
      case "menu" -> { if(resume) f.mainMenuPanelRef().robotContinue(); else f.robotStartMenu(); }
      case "hero" -> { if(!resume) f.heroSelectPanel().robotStep(1); }
      case "blessing" -> f.starterBlessingPanelRef().robotStep();
      case "node" -> {seenNode=true;f.nodeChoicePanelRef().robotStep();}
      case "battle" -> {
        BattlePanel p=f.battlePanelRef();
        if(p.heroRef()==null)return;
        if(steps==0 && p.modeName().equals("PLAY")) {
            if(resume && !(p.heroRef() instanceof Magnate)) throw new AssertionError("wrong save hero");
            PlayTest.draw(f.getContentPane(),resume?"continued":"newgame");
        }
        if (p.modeName().equals("PLAY")) {
          if(p.handViews().stream().anyMatch(v->v.inTransit()))return;
          var v=p.handViews().stream().filter(c->c.isPlayable()).findFirst().orElse(null);
          if(v==null){BattlePanel.click((Component)PlayTest.get(p,"endTurnBtn"));turns++;}
          else BattlePanel.click(v);
          steps++;
        } else if(!p.modeName().equals("IDLE")) p.robotStep();
        if(turns>=2 && p.modeName().equals("PLAY"))done=true;
      }
      case "reward" -> done=true;
    }
 }
 public static void main(String[]args) throws Exception {
   boolean resume=args.length>0;
   Settings.savePath=Path.of(resume?"resume-copy.txt":"new-test.txt").toAbsolutePath().toString();
   if(!resume)Files.deleteIfExists(Path.of(Settings.savePath));
   AtomicBoolean failed=new AtomicBoolean();
   Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();failed.set(true);System.exit(1);});
   Settings.pickDelayMs=5; Settings.musicVolume=0;Sound.setEnabled(false);
   SwingUtilities.invokeAndWait(()->{
    f=new GameFrame(42);f.setLocation(-6000,-6000);f.setVisible(true);f.setUiPaceMs(1);f.setAnimWaitMs(5);
    f.startNewRun();
   });
   start=System.currentTimeMillis();
   while(!done && System.currentTimeMillis()-start<22000){
     Thread.sleep(185);
     SwingUtilities.invokeAndWait(()->{Sound.setEnabled(false);drive(resume);});
   }
   SwingUtilities.invokeAndWait(()->f.dispose());
   System.out.println("turns "+turns+" actions "+steps+" done "+done+" seen node "+seenNode+" saved "+(SaveGame.load()!=null));
   if(!done || !seenNode || steps<2 || failed.get() || SaveGame.load()==null)System.exit(1);
   System.exit(0);
 }
}
