package cardgame;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** A short-lived isolated window validates the actual disabled-click popup path. */
public class ButtonPopupTest {
    public static void main(String[] args)throws Exception {
        CountDownLatch finished=new CountDownLatch(1);
        AtomicReference<Throwable> failure=new AtomicReference<>();
        JFrame[] window={null};
        SwingUtilities.invokeAndWait(()->{try{
            JFrame frame=new JFrame("按钮反馈检查");window[0]=frame;
            JPanel body=new JPanel(null);body.setBackground(Theme.BG_BOTTOM);
            FancyButton button=new FancyButton("金币不足",FancyButton.Kind.GOLD);
            button.setBounds(35,20,250,48);button.setEnabled(false);body.add(button);
            frame.setContentPane(body);frame.setSize(420,220);frame.setLocationRelativeTo(null);frame.setVisible(true);
            button.dispatchEvent(new MouseEvent(button,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,20,20,1,false,MouseEvent.BUTTON1));
            Field popup=FancyButton.class.getDeclaredField("reasonPopup");popup.setAccessible(true);
            if(popup.get(button)==null)throw new AssertionError("Disabled click popup not shown");
            Timer capture=new Timer(60,event->{try{
                BufferedImage image=new BufferedImage(420,220,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();frame.paint(g);g.dispose();javax.imageio.ImageIO.write(image,"png",new java.io.File(args[0]));
            }catch(Throwable error){failure.set(error);}});capture.setRepeats(false);capture.start();
            Timer check=new Timer(1800,event->{try{
                if(popup.get(button)!=null)throw new AssertionError("Reason did not disappear automatically");
            }catch(Throwable error){failure.set(error);}finally{frame.dispose();finished.countDown();}});check.setRepeats(false);check.start();
        }catch(Throwable error){failure.set(error);if(window[0]!=null)window[0].dispose();finished.countDown();}});
        if(!finished.await(5,TimeUnit.SECONDS)) {SwingUtilities.invokeAndWait(()->{if(window[0]!=null)window[0].dispose();});throw new AssertionError("Popup check timed out");}
        if(failure.get()!=null)throw new AssertionError(failure.get());
        System.out.println("PASS: real visible disabled button shows themed reason popup and closes it automatically.");
    }
}
