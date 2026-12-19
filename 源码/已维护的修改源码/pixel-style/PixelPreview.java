package cardgame;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.*;
import java.util.*;
import javax.swing.*;

public class PixelPreview {
    static int checks;
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container)layout((Container)child);}
    static java.util.List<FancyButton> buttons(Container c){java.util.List<FancyButton> result=new ArrayList<>();for(Component child:c.getComponents()){if(child instanceof FancyButton)result.add((FancyButton)child);if(child instanceof Container)result.addAll(buttons((Container)child));}return result;}
    static Object field(Object owner,String name)throws Exception{Field f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);}
    static void click(FancyButton b){b.dispatchEvent(new MouseEvent(b,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,10,10,1,false,MouseEvent.BUTTON1));b.dispatchEvent(new MouseEvent(b,MouseEvent.MOUSE_RELEASED,System.currentTimeMillis(),0,10,10,1,false,MouseEvent.BUTTON1));b.resetTransientState();}
    static void render(JComponent c,int w,int h,String path)throws Exception{c.setSize(w,h);for(int i=0;i<5;i++)layout(c);BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();c.paint(g);g.dispose();javax.imageio.ImageIO.write(image,"png",new File(path));}
    static void run(String output)throws Exception{
        Sound.setEnabled(false);
        check(!Theme.bold(14).isBold() && Theme.bold(24).isBold(),"body and title weights differ");
        BufferedImage sample=new BufferedImage(200,60,BufferedImage.TYPE_INT_RGB);Graphics2D g=sample.createGraphics();
        Theme.text(g,"42 / 60",10,30,Theme.plain(16),Theme.TEXT);
        check(g.getFont().isBold(),"numeric values have their own weight");
        Theme.text(g,"回合开始",10,30,Theme.plain(14),Theme.TEXT);
        check(!g.getFont().isBold(),"prose remains normal weight");g.dispose();
        MainMenuPanel menu=new MainMenuPanel();int[] actions=new int[6];
        menu.setOnContinue(()->actions[0]++);menu.setOnSinglePlayer(()->actions[1]++);menu.setOnCompendium(()->actions[2]++);menu.setOnSettings(()->actions[3]++);menu.setOnMusic(()->actions[4]++);menu.setOnExit(()->actions[5]++);
        for(int[] size:new int[][]{{1160,720},{1600,900}}){
            render(menu,size[0],size[1],output+"/menu-"+size[0]+".png");
            int primary=0;
            for(FancyButton button:buttons(menu)){
                if(!button.isVisible())continue;
                FancyButton.Kind kind=(FancyButton.Kind)field(button,"mutableKind");
                if(kind==FancyButton.Kind.PRIMARY || kind==FancyButton.Kind.GOLD)primary++;
                Point p=SwingUtilities.convertPoint(button,0,0,menu);
                check(p.x>=0 && p.y>=0 && p.x+button.getWidth()<=size[0] && p.y+button.getHeight()<=size[1],"visible menu control fits");
            }
            check(primary==1,"one primary action without save");
        }
        check(menu.robotSinglePlayer() && actions[1]==1,"new adventure callback preserved");
        JPopupMenu more=(JPopupMenu)field(menu,"moreMenu");check(more.getComponentCount()==4,"four utilities in secondary menu");
        for(Component component:more.getComponents()){component.setSize(230,42);click((FancyButton)component);}
        check(actions[2]==1 && actions[3]==1 && actions[4]==1 && actions[5]==1,"all utility callbacks reachable");
        Hero hero=HeroKind.KNIGHT.create(new Random(0));hero.enableStarterDeck();
        for(String name:new String[]{"斩击","回旋","火柴","简易盔甲","弹弓"})for(Card card:CardBook.shopable())if(card.name.equals(name)){hero.hand.add(card);break;}
        while(hero.hand.size()<5)hero.hand.add(CardBook.shopable().get(hero.hand.size()));
        SaveGame saved=SaveGame.capture(17,HeroKind.KNIGHT,hero,Collections.emptyList(),hero.deck,1);
        check(SaveGame.write(saved),"isolated save fixture");menu.refreshContinue();
        render(menu,1160,720,output+"/menu-continue.png");
        check(((FancyButton)field(menu,"continueBtn")).isVisible(),"continue shown for saved adventure");
        check(field(field(menu,"startBtn"),"mutableKind")==FancyButton.Kind.GHOST,"new adventure becomes secondary when continue available");
        check(menu.robotContinue() && actions[0]==1,"continue callback preserved");
        menu.getActionMap().get("primary").actionPerformed(new ActionEvent(menu,0,"test"));
        check(actions[0]==2,"enter follows the visible primary action");
        StarterBlessingPanel blessing=new StarterBlessingPanel();blessing.prepare(CardBook.starterBlessingChoices(new Random(7)));
        render(blessing,1300,840,output+"/blessing.png");
        SettingsPanel settings=new SettingsPanel();render(settings,1160,720,output+"/settings.png");
        BattlePanel battle=new BattlePanel();Enemy enemy=Enemies.forStage(1,new Random(1));
        Battle engine=new Battle(hero,enemy,new Random(1),null,text->{});battle.attach(engine,hero,enemy,1,5);battle.enterPlayMode();
        render(battle,1300,840,output+"/battle.png");
        check(buttons(battle).size()>3,"combat actions still present");
        HeroSelectPanel selection=new HeroSelectPanel();render(selection,1300,840,output+"/selection.png");
        for(JComponent panel:new JComponent[]{menu,blessing,settings,battle,selection})for(FancyButton button:buttons(panel))button.resetTransientState();
    }
    public static void main(String[] args)throws Exception{new File(args[0]).mkdirs();SwingUtilities.invokeAndWait(()->{try{run(args[0]);}catch(Exception error){throw new RuntimeException(error);}});System.out.println("PASS: "+checks+" typography, one-primary-action, layout, utility, save and screen checks.");}
}
