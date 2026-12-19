package cardgame;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.lang.reflect.*;
import java.util.*;

public class HitFeedbackTest {
    static int checks;
    static void check(boolean ok,String name) { if(!ok)throw new AssertionError(name);checks++; }
    static Object state(Object panel)throws Exception {
        Field f=HitFeedback.class.getDeclaredField("STATES");f.setAccessible(true);
        return ((Map<?,?>)f.get(null)).get(panel);
    }
    static double value(Object panel,String name)throws Exception {
        Field f=HitFeedback.class.getDeclaredField(name);f.setAccessible(true);return ((Number)f.get(state(panel))).doubleValue();
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{try {run();}catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("PASS: "+checks+" impact timing, visual, verifier and current-panel integration checks.");
    }
    static void run()throws Exception {
        JPanel panel=new JPanel();panel.setSize(400,240);
        double frame=(1000.0/120)/33;
        check(HitFeedback.tick(panel,frame)==frame,"idle time unchanged");
        HitFeedback.arm(panel,CardBook.byId("001"),true);
        check(HitFeedback.schedule(panel,190,7)==7,"discard never attacks");
        HitFeedback.arm(panel,CardBook.byId("023"),false);
        check(HitFeedback.schedule(panel,190,4)==4,"block card unchanged");
        for(String id:new String[]{"001","020"}) {
            HitFeedback.arm(panel,CardBook.byId(id),false);
            check(HitFeedback.schedule(panel,190,7)==0,"no duplicate shake");
            for(int i=0;i<22;i++)HitFeedback.tick(panel,frame);
            check(value(panel,"hold")==0,"wait for hit contact");
            HitFeedback.tick(panel,frame);
            check(value(panel,"holdFrames")== (id.equals("001")?6:9),"hit stop frames");
            check(value(panel,"flashFrames")== (id.equals("001")?2:3),"flash frames");
            check(value(panel,"amplitude")>=8 && value(panel,"amplitude")<=16,"shake amplitude");
            check(HitFeedback.tick(panel,frame)==0,"visual animation pauses");
            BufferedImage image=new BufferedImage(400,240,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=image.createGraphics();HitFeedback.translate(panel,g);
            check(Math.abs(g.getTransform().getTranslateX())<=16 && Math.abs(g.getTransform().getTranslateY())<=16,"bounded translation");
            HitFeedback.paint(panel,g);g.dispose();
            check((image.getRGB(200,120)&0xffffff)!=0,"flash visible");
            for(int i=0;i<24;i++)HitFeedback.tick(panel,frame);
            check(value(panel,"hold")==0 && value(panel,"flash")==0 && value(panel,"shake")==0,"effects finish");
            check(HitFeedback.tick(panel,frame)==frame,"animation clock resumes");
        }
        BattlePanel actual=new BattlePanel();actual.setSize(1300,840);
        for(int i=0;i<4;i++)layout(actual);
        Method spawn=BattlePanel.class.getDeclaredMethod("spawnLeaveAnim",java.util.List.class,boolean.class,boolean.class);
        spawn.setAccessible(true);
        CardView card=new CardView(CardBook.byId("001"));card.setBounds(0,0,148,244);
        spawn.invoke(actual,Collections.singletonList(card),false,false);
        check(value(actual,"wait")>=0,"actual attack hooks schedule effect");
        for(int i=0;i<24;i++)actual.tick(frame);
        check(value(actual,"hold")>0,"actual panel hits contact");
        BufferedImage image=new BufferedImage(1300,840,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();actual.paint(g);g.dispose();
        javax.imageio.ImageIO.write(image,"png",new java.io.File(argsPath()));
        for(int i=0;i<60;i++)actual.tick(frame);
        check(value(actual,"hold")==0,"actual panel recovers");
        actual.paint(image.getGraphics());
    }
    static String argsPath(){return System.getProperty("impact.shot","impact-preview.png");}
    static void layout(Container component){component.doLayout();for(Component child:component.getComponents())if(child instanceof Container)layout((Container)child);}
}
