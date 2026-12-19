package cardgame;
import java.awt.Component;
import java.awt.Window;
import java.lang.reflect.Field;
import java.util.Random;
import javax.swing.SwingUtilities;
final class ScenePlaylist {
 private static boolean map=new Random().nextBoolean(),shop=new Random().nextBoolean();
 static synchronized MusicTrack explore(){map=!map;return map?MusicTrack.EXPLORE:MusicTrack.EXPLORE_MOMENT;}
 static synchronized MusicTrack nextShop(){shop=!shop;return shop?MusicTrack.SHOP_FURNITURE:MusicTrack.SHOP_ITEM;}
 static final class ShopVisit implements AutoCloseable {
  final MusicPlayer player;final MusicTrack previous;
  ShopVisit(MusicPlayer p,MusicTrack t){player=p;previous=t;}
  public void close(){if(player!=null)player.select(previous);}
 }
 static ShopVisit shop(Component component){
  Component owner=component;
  while(owner!=null){
   try{
    Field music=owner.getClass().getDeclaredField("music");music.setAccessible(true);MusicPlayer p=(MusicPlayer)music.get(owner);
    Field automatic=MusicPlayer.class.getDeclaredField("automatic");automatic.setAccessible(true);MusicTrack old=(MusicTrack)automatic.get(p);
    p.select(nextShop());return new ShopVisit(p,old);
   }catch(NoSuchFieldException e){}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
   owner=owner instanceof Window?((Window)owner).getOwner():SwingUtilities.getWindowAncestor(owner);
  }
  return new ShopVisit(null,null);
 }
}
