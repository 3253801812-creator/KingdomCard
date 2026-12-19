package cardgame;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import javax.swing.*;

public class ButtonFeelTest {
    static int checks;
    static void check(boolean condition,String name) { if(!condition)throw new AssertionError(name);checks++; }
    static void event(FancyButton b,int kind,int x,int y,int button) {
        b.dispatchEvent(new MouseEvent(b,kind,System.currentTimeMillis(),0,x,y,1,false,button));
    }
    static void press(FancyButton b){event(b,MouseEvent.MOUSE_PRESSED,40,20,MouseEvent.BUTTON1);}
    static void release(FancyButton b){event(b,MouseEvent.MOUSE_RELEASED,40,20,MouseEvent.BUTTON1);}
    static void advance(FancyButton b,String field,long millis)throws Exception {
        Field f=FancyButton.class.getDeclaredField(field);f.setAccessible(true);f.setLong(b,System.nanoTime()-millis*1_000_000);
        Method method=FancyButton.class.getDeclaredMethod("animateMotion");method.setAccessible(true);method.invoke(b);
    }
    static BufferedImage render(FancyButton b){BufferedImage im=new BufferedImage(220,64,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();g.setColor(new Color(0x171b22));g.fillRect(0,0,220,64);b.paint(g);g.dispose();return im;}
    static void run()throws Exception {
        FancyButton b=new FancyButton("确认选择",FancyButton.Kind.PRIMARY);b.setSize(220,64);b.setClickSound(false);
        int[] actions={0};b.onClick(()->actions[0]++);
        check(b.scaleForTest()==1 && b.depthForTest()==0,"resting geometry");
        BufferedImage idle=render(b);
        press(b);
        check(b.scaleForTest()==.965,"press responds synchronously");
        check(b.depthForTest()==3,"face visibly sinks");
        check(actions[0]==0,"press never executes action early");
        check(b.getWidth()==220 && b.getHeight()==64,"hit area remains stable");
        BufferedImage down=render(b);
        int changed=0;for(int y=0;y<64;y++)for(int x=0;x<220;x++)if(idle.getRGB(x,y)!=down.getRGB(x,y))changed++;
        check(changed>500,"press produces visible image change");
        release(b);check(actions[0]==1,"release executes immediately exactly once");
        advance(b,"releaseAt",95);
        check(b.scaleForTest()>1 && b.scaleForTest()<1.03,"release has subtle elastic overshoot");
        BufferedImage spring=render(b);
        advance(b,"releaseAt",300);
        check(b.scaleForTest()==1 && b.depthForTest()==0,"spring returns exactly to rest");
        release(b);check(actions[0]==1,"stray release does not activate");
        press(b);event(b,MouseEvent.MOUSE_EXITED,230,20,MouseEvent.NOBUTTON);release(b);
        check(actions[0]==1,"drag out cancels click");b.resetTransientState();
        press(b);event(b,MouseEvent.MOUSE_RELEASED,230,20,MouseEvent.BUTTON1);
        check(actions[0]==1,"release outside cancels");b.resetTransientState();
        event(b,MouseEvent.MOUSE_PRESSED,40,20,MouseEvent.BUTTON3);event(b,MouseEvent.MOUSE_RELEASED,40,20,MouseEvent.BUTTON3);
        check(actions[0]==1,"right click does not execute");
        press(b);b.setEnabled(false);release(b);check(actions[0]==1,"disable during press cancels activation");b.resetTransientState();
        b.setDisabledReason("还差1张牌，请先选满2张");press(b);release(b);
        check(actions[0]==1,"disabled clicks cannot execute action");
        check(b.disabledFeedbackForTest().contains("还差1张"),"explicit reason displayed");
        advance(b,"shakeAt",45);BufferedImage denied=render(b);
        Field offset=FancyButton.class.getDeclaredField("shakeOffset");offset.setAccessible(true);
        check(Math.abs(offset.getDouble(b))>0 && Math.abs(offset.getDouble(b))<=4,"disabled click shakes within four pixels");
        advance(b,"shakeAt",300);check(offset.getDouble(b)==0,"shake settles");
        b.setDisabledReason(null);b.setToolTipText("空药水槽");press(b);check(b.disabledFeedbackForTest().equals("空药水槽"),"existing precise reason reused");
        b.setToolTipText(null);b.setLabel("金币不足");press(b);check(b.disabledFeedbackForTest().contains("金币不足"),"purchase reason");
        b.setLabel("药水已满");press(b);check(b.disabledFeedbackForTest().contains("药水槽"),"potion capacity reason");
        b.setLabel("已售");press(b);check(b.disabledFeedbackForTest().contains("售出"),"sold item reason");
        b.setLabel("继续游戏");press(b);check(b.disabledFeedbackForTest().contains("存档"),"continue reason");
        b.resetTransientState();b.setEnabled(true);b.setLabel("确认选择");press(b);release(b);
        check(actions[0]==2,"reenabling restores activation");b.resetTransientState();
        Field timer=FancyButton.class.getDeclaredField("motionTimer");timer.setAccessible(true);
        check(!((Timer)timer.get(b)).isRunning(),"idle timer stops");
        JPanel blessing=new JPanel();blessing.setSize(320,150);blessing.add(b);b.setKind(FancyButton.Kind.GOLD);b.fitPreferredSize();
        check(b.label().equals("确认选择") && b.getPreferredSize().width>80,"label kind and sizing API preserved");
        BufferedImage sheet=new BufferedImage(440,128,BufferedImage.TYPE_INT_RGB);Graphics2D page=sheet.createGraphics();page.drawImage(idle,0,0,null);page.drawImage(down,220,0,null);page.drawImage(spring,0,64,null);page.drawImage(denied,220,64,null);page.dispose();
        javax.imageio.ImageIO.write(sheet,"png",new java.io.File("button-update/button-states.png"));
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("PASS: "+checks+" button press, release, cancellation, disabled-feedback and lifecycle checks.");
    }
}
