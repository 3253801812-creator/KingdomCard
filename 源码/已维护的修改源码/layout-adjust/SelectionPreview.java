package cardgame;
import java.awt.*;import java.awt.image.BufferedImage;import java.io.*;import javax.imageio.ImageIO;
public class SelectionPreview {public static void main(String[] args)throws Exception{
 new File(args[0]).mkdirs();BufferedImage contact=new BufferedImage(1300,220,2);Graphics2D page=contact.createGraphics();int i=0;
 for(HeroKind k:HeroKind.values()){
  SelectionStage stage=new SelectionStage();stage.select(k,false);BufferedImage b=new BufferedImage(1300,840,2);Graphics2D g=b.createGraphics();stage.paint(g,1300,840);g.dispose();ImageIO.write(b,"png",new File(args[0]+"/selection-"+i+".png"));
  page.drawImage(b,i*260,0,i*260+260,220,0,0,650,550,null);i++;
 }page.dispose();ImageIO.write(contact,"png",new File(args[0]+"/selection-comparison.png"));System.out.println("All five selection poses rendered.");
}}
