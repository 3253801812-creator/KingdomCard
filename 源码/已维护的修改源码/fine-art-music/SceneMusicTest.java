package cardgame;
import java.awt.*;import java.awt.image.BufferedImage;import java.util.*;import javax.sound.sampled.*;import javax.swing.*;import java.io.*;
public class SceneMusicTest {
 static class Owner extends JPanel {private final MusicPlayer music=new MusicPlayer();}
 static int count;static void check(boolean b,String s){if(!b)throw new AssertionError(s);count++;}
 public static void main(String[]args)throws Exception{
  for(MusicTrack t:MusicTrack.values())try(AudioInputStream a=t.open()){check(a.getFormat().getSampleRate()==44100&&a.getFormat().getSampleSizeInBits()==16&&a.getFormat().getChannels()==2,t.title);check(a.read(new byte[8192])>0,"decode "+t);}
  MusicTrack last=null;Set<MusicTrack> seen=new HashSet<>();for(int i=0;i<12;i++){MusicTrack t=MusicTrack.forScreen("node",false,false);check(t!=last,"map no repeat");last=t;seen.add(t);}check(seen.size()==2,"two map tracks");
  Owner o=new Owner();o.music.select(MusicTrack.EXPLORE);MusicTrack first;
  try(ScenePlaylist.ShopVisit visit=ScenePlaylist.shop(o)){first=o.music.requested();check(first==MusicTrack.SHOP_ITEM||first==MusicTrack.SHOP_FURNITURE,"shop switches");}check(o.music.requested()==MusicTrack.EXPLORE,"shop restores map");
  try(ScenePlaylist.ShopVisit visit=ScenePlaylist.shop(o)){check(o.music.requested()!=first,"shop alternates");}
  o.music.selectManual(MusicTrack.RISE);try(ScenePlaylist.ShopVisit visit=ScenePlaylist.shop(o)){check(o.music.requested()==MusicTrack.RISE,"manual respected");}check(o.music.requested()==MusicTrack.RISE,"manual retained");
  SwingUtilities.invokeAndWait(()->{MusicSelectionPanel p=new MusicSelectionPanel(o.music,()->{},()->{});for(MusicTrack t:MusicTrack.values())check(p.trackButton(t)!=null,"selectable "+t);});
  for(HeroKind h:HeroKind.values())check(BattlePortraitArt.portrait(h.cn,true)!=null,"fine portrait "+h);
  BufferedImage canvas=new BufferedImage(500,500,BufferedImage.TYPE_INT_ARGB);PixelBattleArt.paint(new Object(),canvas.createGraphics());check(canvas.getRGB(250,250)==0,"no full body in battle");
  System.out.println("PASS: "+count+" decoding, scene switching, shop restoration, manual selection, portrait and full-body removal checks");
 }
}
