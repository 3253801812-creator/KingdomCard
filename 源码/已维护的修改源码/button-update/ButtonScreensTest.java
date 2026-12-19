package cardgame;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.util.*;
import java.io.File;

public class ButtonScreensTest {
    static int checks;
    static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;}
    static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container)layout((Container)child);}
    static java.util.List<FancyButton> buttons(Container c){java.util.List<FancyButton> found=new ArrayList<>();for(Component child:c.getComponents()){if(child instanceof FancyButton)found.add((FancyButton)child);if(child instanceof Container)found.addAll(buttons((Container)child));}return found;}
    static void draw(JComponent panel,String path)throws Exception {panel.setSize(1160,720);for(int i=0;i<4;i++)layout(panel);BufferedImage image=new BufferedImage(1160,720,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();panel.paint(g);g.dispose();javax.imageio.ImageIO.write(image,"png",new File(path));}
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{try {
            Sound.setEnabled(false);
            MainMenuPanel menu=new MainMenuPanel();
            draw(menu,args[0]);
            check(buttons(menu).size()>=5,"real home menu constructs with new button ABI");
            for(FancyButton button:buttons(menu)){
                if(!button.isVisible())continue;
                check(button.getWidth()>0 && button.getHeight()>0,"home button laid out");
                check(button.scaleForTest()==1,"home button initially still");
                button.resetTransientState();
            }
            StarterBlessingPanel blessing=new StarterBlessingPanel();
            blessing.prepare(CardBook.starterBlessingChoices(new Random(11)));
            draw(blessing,args[1]);
            FancyButton confirm=null;
            for(FancyButton button:buttons(blessing))if(!button.isEnabled())confirm=button;
            check(confirm!=null,"real blessing has disabled confirmation");
            confirm.dispatchEvent(new MouseEvent(confirm,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,10,10,1,false,MouseEvent.BUTTON1));
            check(confirm.disabledFeedbackForTest().contains("2张"),"real blessing explains missing selection");
            confirm.resetTransientState();
            BattlePanel battle=new BattlePanel();draw(battle,args[2]);
            check(buttons(battle).size()>3,"real combat controls construct and render");
            for(FancyButton button:buttons(battle))button.resetTransientState();
        }catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("PASS: "+checks+" current menu/blessing/combat integration checks at 1160x720.");
    }
}
