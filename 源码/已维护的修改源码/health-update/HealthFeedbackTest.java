package cardgame;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import javax.swing.*;
public class HealthFeedbackTest {
 static int checks;
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;}
 static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static double value(Object o,String n)throws Exception{return ((Number)field(o,n)).doubleValue();}
 static void ms(ActorPanel p,double amount){p.tick(amount/33.0);}
 static void settle(ActorPanel p){for(int i=0;i<180;i++)ms(p,8.333);}
 static BufferedImage render(ActorPanel p)throws Exception{p.setSize(650,132);BufferedImage b=new BufferedImage(650,132,BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();p.paint(g);g.dispose();return b;}
 static void image(ActorPanel p,String path)throws Exception{javax.imageio.ImageIO.write(render(p),"png",new File(path));}
 static void run(String dir)throws Exception{
  Sound.setEnabled(false);Hero hero=HeroKind.KNIGHT.create(new Random(1));hero.maxHp=60;hero.hp=60;
  ActorPanel p=new ActorPanel(true);p.setActor(hero);image(p,dir+"/01-full.png");
  hero.hp=40;ms(p,0);
  check(value(p,"shownHp")==40,"red drops immediately");check(value(p,"trailHp")==60,"loss retains old health");
  image(p,dir+"/02-damage.png");ms(p,100);check(value(p,"trailHp")==60,"loss trail holds first 100ms");
  ms(p,79);check(value(p,"trailHp")==60,"loss trail holds until 180ms");ms(p,30);
  check(value(p,"trailHp")<60&&value(p,"trailHp")>40,"loss trail shrinks after hold");
  double oldTrail=value(p,"trailHp");hero.hp=30;ms(p,0);check(value(p,"trailHp")>=oldTrail,"successive damage preserves outstanding loss");
  settle(p);check(value(p,"trailHp")==30&&value(p,"shownHp")==30,"damage converges exactly");
  hero.hp=50;ms(p,0);check(value(p,"shownHp")==30,"red waits on healing");check(value(p,"trailHp")==50&&(Boolean)field(p,"healing"),"green reaches new HP immediately");
  image(p,dir+"/03-heal.png");ms(p,80);check(value(p,"shownHp")==30,"healing lead visible before red grows");ms(p,40);
  check(value(p,"shownHp")>30&&value(p,"shownHp")<50,"red follows green");
  hero.hp=35;ms(p,0);check(value(p,"shownHp")==35&&!(Boolean)field(p,"healing"),"damage interrupts healing cleanly");settle(p);
  hero.hp=60;ms(p,0);settle(p);check(value(p,"shownHp")==60,"healing converges exactly");
  hero.blockPoints=10;check(p.tick(0),"shield change requests repaint");image(p,dir+"/04-full-shield.png");
  BufferedImage shield=render(p);boolean white=false;for(int x=600;x<626;x++){Color c=new Color(shield.getRGB(x,60));white|=c.getRed()>150&&c.getGreen()>160&&c.getBlue()>160;}
  check(white,"white shield remains visible at full health");
  Hit blocked=hero.receiveAttack(6);check(blocked.blocked==6&&hero.hp==60&&hero.blockPoints==4,"shield absorbs before health");ms(p,0);image(p,dir+"/05-shield-hit.png");
  Hit spill=hero.receiveAttack(9);check(spill.blocked==4&&spill.dealt==5&&hero.hp==55&&hero.blockPoints==0,"excess damage reaches HP after shield depleted");ms(p,0);image(p,dir+"/06-spillover.png");
  hero.blockPoints=5;int hp=hero.hp;hero.receivePoisonDamage(2);check(hero.hp==hp-2&&hero.blockPoints==5,"existing poison bypass rule preserved");
  p.setActor(null);check(!p.tick(1),"detached actor idle");render(p);
  p.setActor(hero);check(value(p,"shownHp")==hero.hp&&value(p,"trailHp")==hero.hp&&value(p,"hpDelayMs")==0,"rebind clears previous animation");
  p.setSize(260,132);render(p);hero.hp=0;ms(p,0);settle(p);check(value(p,"shownHp")==0&&value(p,"trailHp")==0,"lethal damage converges without negative widths");
  // Validate cached PCM and Sound.hit delegation without opening an audio device.
  Field mixerField=Sound.class.getDeclaredField("MIXER");mixerField.setAccessible(true);SoundMixer mixer=(SoundMixer)mixerField.get(null);
  Field thread=SoundMixer.class.getDeclaredField("thread");thread.setAccessible(true);Object oldThread=thread.get(mixer);thread.set(mixer,new Thread());
  Field enabled=Sound.class.getDeclaredField("enabled");enabled.setAccessible(true);Field available=Sound.class.getDeclaredField("available");available.setAccessible(true);
  Object oldAvailable=available.get(null);available.setBoolean(null,true);
  try{
   Sound.hit(false,10);check(mixer.idle(),"muted hits silent");enabled.setBoolean(null,true);
   Sound.hit(false,0);Sound.hit(false,-4);check(mixer.idle(),"zero and negative damage silent");
   Sound.hit(false,3);check(!mixer.idle(),"actual damage immediately reaches mixer");
   byte[] mixed=mixer.mixBlock(441);int peak=0;for(int i=0;i<mixed.length;i+=2)peak=Math.max(peak,Math.abs((short)((mixed[i]&255)|(mixed[i+1]<<8))));
   check(peak>500,"audible onset in first 10ms");mixer.clear();
   Sound.hit(true,15);check(!mixer.idle(),"player damage supported");mixer.clear();available.setBoolean(null,false);Sound.hit(false,8);check(mixer.idle(),"unavailable audio safely silent");
   Field clips=DamageAudio.class.getDeclaredField("CLIPS");clips.setAccessible(true);byte[][][] pcm=(byte[][][])clips.get(null);
   check(pcm.length==4&&pcm[0].length==3&&pcm[0][0].length>10000,"four variants and three intensity levels predecoded");
   check(!Arrays.equals(pcm[0][0],pcm[0][2]),"large damage has distinct intensity");
  }finally{enabled.setBoolean(null,false);available.set(null,oldAvailable);mixer.clear();thread.set(mixer,oldThread);}
 }
 public static void main(String[] args)throws Exception{new File(args[0]).mkdirs();SwingUtilities.invokeAndWait(()->{try{run(args[0]);}catch(Exception e){throw new RuntimeException(e);}});System.out.println("PASS: "+checks+" health timing, interruption, shield, PCM onset and real Sound.hit routing checks.");}
}
