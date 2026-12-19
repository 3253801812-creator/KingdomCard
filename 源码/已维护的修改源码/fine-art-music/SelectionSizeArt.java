package cardgame;
import java.awt.Graphics2D;
final class SelectionSizeArt {
 static void paint(Graphics2D g,String name,int x,int y,int w,int h){int height=(int)Math.round(h*.64);PixelHeroArt.paintGrounded(g,name,x,y+h-height,w,height);}
}
