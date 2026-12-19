package cardgame;
import java.awt.*;import java.awt.image.BufferedImage;import java.lang.reflect.*;import java.util.*;
final class PixelBattleArt {
 private static final Map<String,BufferedImage> IMAGES=new HashMap<>();
 private static final Map<BufferedImage,BufferedImage> CROPPED=new IdentityHashMap<>();
 private static Field HERO,ENEMY;
 private static String heroId(String n){switch(n){case "富商":return "magnate";case "骑士":return "knight";case "乞丐":return "beggar";case "领头羊":return "bellwether";case "大祭司":return "high-priest";default:return "knight";}}
 private static BufferedImage load(String key){if(!IMAGES.containsKey(key))IMAGES.put(key,ArtAssets.load(key+".png"));return IMAGES.get(key);}
 static BufferedImage portrait(String name,boolean hero){return load("portraits/"+(hero?heroId(name):BattlePortraitArt.enemyAsset(name)));}
 static void paint(Object panel,Graphics2D g){try{
  if(HERO==null){HERO=panel.getClass().getDeclaredField("hero");HERO.setAccessible(true);ENEMY=panel.getClass().getDeclaredField("enemy");ENEMY.setAccessible(true);}
  Actor hero=(Actor)HERO.get(panel),enemy=(Actor)ENEMY.get(panel);if(hero==null||enemy==null)return;
  Component c=(Component)panel;int w=c.getWidth(),h=c.getHeight();if(w<700||h<500)return;
  int baseline=(int)(h*.65),height=(int)Math.min(260,h*.30);
  body(g,load("heroes/"+heroId(hero.name)),(int)(w*.43),baseline,height,false);
  String id=BattlePortraitArt.enemyAsset(enemy.name);body(g,load("bodies/"+id),(int)(w*.64),baseline,height,true);
 }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
 private static void body(Graphics2D g,BufferedImage image,int cx,int baseline,int height,boolean foe){if(image==null)return;
  BufferedImage cut=CROPPED.get(image);if(cut==null){int left=image.getWidth(),top=image.getHeight(),right=0,bottom=0;
  for(int yy=0;yy<image.getHeight();yy++)for(int xx=0;xx<image.getWidth();xx++)if((image.getRGB(xx,yy)>>>24)>48){left=Math.min(left,xx);right=Math.max(right,xx);top=Math.min(top,yy);bottom=Math.max(bottom,yy);}
  cut=image.getSubimage(left,top,right-left+1,bottom-top+1);CROPPED.put(image,cut);}
  int width=(int)Math.round(height*cut.getWidth()/(double)cut.getHeight());
  if(width>height){width=height;height=(int)Math.round(width*cut.getHeight()/(double)cut.getWidth());}
  Graphics2D layer=(Graphics2D)g.create();
  layer.setColor(new Color(0,0,0,110));layer.fillOval(cx-width/3,baseline-6,width*2/3,14);
  layer.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  layer.drawImage(cut,cx-width/2,baseline-height,width,height,null);layer.dispose();
 }
}
