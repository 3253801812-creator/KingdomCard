package cardgame;
import java.awt.*;import java.awt.image.BufferedImage;
final class SelectionSizeArt {
 private static final int[][] EYES={{258,178}, {301,364}, {344,290}, {320,358}, {293,331}};
 static void paint(Graphics2D g,String name,int x,int y,int w,int h){
  int i=0;switch(name){case "骑士":i=1;break;case "乞丐":i=2;break;case "领头羊":i=3;break;case "大祭司":i=4;break;}
  BufferedImage image=PixelHeroArt.sprite(name);int eyeX=EYES[i][0],eyeY=EYES[i][1];
  double scale=h*.80/(748-eyeY);int width=(int)Math.round(image.getWidth()*scale),height=(int)Math.round(image.getHeight()*scale);
  Graphics2D layer=(Graphics2D)g.create();layer.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  layer.drawImage(image,x+w/2-(int)Math.round(eyeX*scale),y+h-(int)Math.round(748*scale),width,height,null);layer.dispose();
 }
}