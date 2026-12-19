package cardgame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.*;
public class MenuPopupTest {
 static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static void click(FancyButton b){for(int id:new int[]{MouseEvent.MOUSE_PRESSED,MouseEvent.MOUSE_RELEASED})b.dispatchEvent(new MouseEvent(b,id,System.currentTimeMillis(),0,12,12,1,false,MouseEvent.BUTTON1));b.resetTransientState();}
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(()->{JFrame frame=new JFrame("菜单入口检查");try{
   Sound.setEnabled(false); MainMenuPanel menu=new MainMenuPanel();int[] calls={0};menu.setOnCompendium(()->calls[0]++);
   frame.setContentPane(menu);frame.setSize(1160,720);frame.setLocationRelativeTo(null);frame.setVisible(true);frame.validate();
   JPopupMenu popup=(JPopupMenu)field(menu,"moreMenu");click((FancyButton)field(menu,"moreBtn"));
   if(!popup.isShowing())throw new AssertionError("More menu did not open");
   Rectangle screen=frame.getGraphicsConfiguration().getBounds();Rectangle box=new Rectangle(popup.getLocationOnScreen(),popup.getSize());
   if(!screen.contains(box))throw new AssertionError("Popup outside screen");
   for(Component c:popup.getComponents())if(c.getWidth()<=0||c.getHeight()<=0)throw new AssertionError("Invisible utility");
   click((FancyButton)popup.getComponent(0));if(calls[0]!=1||popup.isVisible())throw new AssertionError("Utility failed to close and dispatch");
   click((FancyButton)field(menu,"moreBtn"));menu.getActionMap().get("close").actionPerformed(new ActionEvent(menu,0,"test"));
   if(popup.isVisible())throw new AssertionError("Escape did not close menu");
  }catch(Exception e){throw new RuntimeException(e);}finally{frame.dispose();}});
  System.out.println("PASS: visible More menu opens, fits screen, dispatches utility and closes with Escape.");
 }
}
