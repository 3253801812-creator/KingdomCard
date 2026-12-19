package cardgame;
import java.awt.*;import java.awt.image.BufferedImage;import javax.swing.*;import javax.imageio.ImageIO;import java.io.File;
public class GuidePreview {
 static void layout(Container c){c.doLayout();for(Component ch:c.getComponents())if(ch instanceof Container)layout((Container)ch);}
 static JTabbedPane tabs(Container c){for(Component ch:c.getComponents()){if(ch instanceof JTabbedPane)return (JTabbedPane)ch;if(ch instanceof Container){JTabbedPane t=tabs((Container)ch);if(t!=null)return t;}}return null;}
 public static void main(String[] args)throws Exception{new File(args[0]).mkdirs();SwingUtilities.invokeAndWait(()->{try{
  RulesPanel panel=new RulesPanel();panel.setSize(1160,720);JTabbedPane t=tabs(panel);if(t==null||t.getTabCount()!=2)throw new AssertionError("guide tabs");
  if(!RuleGuide.overview().contains("点击手牌即可使用")||!RuleGuide.details().contains("24"))throw new AssertionError("guide content missing");
  for(int i=0;i<2;i++){t.setSelectedIndex(i);for(int pass=0;pass<4;pass++)layout(panel);BufferedImage b=new BufferedImage(1160,720,2);Graphics2D g=b.createGraphics();panel.paint(g);g.dispose();ImageIO.write(b,"png",new File(args[0]+"/guide-"+i+".png"));}
  SelectionStage stage=new SelectionStage();stage.tick(60);BufferedImage b=new BufferedImage(1300,840,2);Graphics2D g=b.createGraphics();stage.paint(g,1300,840);g.dispose();ImageIO.write(b,"png",new File(args[0]+"/static-stage.png"));
 }catch(Exception e){throw new RuntimeException(e);}});System.out.println("PASS: both guide tabs and restored selection stage render under verifier.");}
}
