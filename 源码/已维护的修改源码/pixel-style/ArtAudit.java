package cardgame;
import java.awt.*;import java.awt.image.BufferedImage;import java.util.*;import javax.imageio.ImageIO;import java.io.*;
public class ArtAudit{
 public static void main(String[] args)throws Exception{
  new File(args[0]).mkdirs();int count=0;BufferedImage grid=new BufferedImage(8*148,10*200,2);Graphics2D g=grid.createGraphics();
  java.util.List<Card> cards=CardBook.shopable();for(int i=0;i<cards.size();i++){
   Card c=cards.get(i);String before=c.fullText();CardFace.paint(g,c,(i%8)*148,(i/8)*200,148,200);if(!before.equals(c.fullText()))throw new AssertionError("card rules mutated");count++;
  }g.dispose();ImageIO.write(grid,"png",new File(args[0]+"/all-cards.png"));
  for(HeroKind k:HeroKind.values())if(BattlePortraitArt.portrait(k.cn,true)==null||PixelHeroArt.sprite(k.cn)==null)throw new AssertionError("missing hero "+k);
  for(String name:new String[]{"游荡者","拾荒者","毒蛛","铁卫","深渊之主","城外流寇","饥饿野犬","腐囊虫","持盾逃兵","缚咒信徒","废墟弩手","铁甲处刑者","疫病医师","饥饿兽王"})if(BattlePortraitArt.portrait(name,false)==null)throw new AssertionError("missing enemy "+name);
  System.out.println("PASS: "+count+" formal card faces render without changing rules; all 19 actor portraits resolve.");
 }
}
