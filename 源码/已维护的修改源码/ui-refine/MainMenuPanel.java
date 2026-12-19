package cardgame;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

/** One primary action, a quiet secondary action, and a compact utility menu. */
final class MainMenuPanel extends JPanel {
    private Runnable onContinue,onSinglePlayer,onCompendium,onSettings,onExit,onMusic;
    private final FancyButton musicBtn=new FancyButton("音乐选择",FancyButton.Kind.GHOST);
    private final JLabel nowMusic=new JLabel("当前音乐：Subspace");
    private final FancyButton continueBtn=new FancyButton("继续冒险",FancyButton.Kind.PRIMARY);
    private final FancyButton settingsBtn=new FancyButton("设置",FancyButton.Kind.GHOST);
    private final FancyButton startBtn=new FancyButton("开始冒险",FancyButton.Kind.PRIMARY);
    private final FancyButton moreBtn=new FancyButton("更多选项",FancyButton.Kind.GHOST);
    private final JPopupMenu moreMenu=new JPopupMenu();

    MainMenuPanel() {
        setOpaque(false);setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(68,88,38,70));
        JPanel column=new JPanel();column.setOpaque(false);column.setLayout(new BoxLayout(column,BoxLayout.Y_AXIS));
        column.setPreferredSize(new Dimension(370,500));
        JLabel title=new JLabel("Kingdom Card");title.setFont(new Font("Serif",Font.PLAIN,44));title.setForeground(Theme.TEXT);
        column.add(title);column.add(Box.createVerticalStrut(12));
        JLabel subtitle=new JLabel("王国卡牌 · 单人冒险");subtitle.setFont(Theme.plain(15));subtitle.setForeground(Theme.TEXT_DIM);
        column.add(subtitle);column.add(Box.createVerticalGlue());
        prepareButton(continueBtn,52);prepareButton(startBtn,52);prepareButton(moreBtn,40);
        continueBtn.onClick(()->run(onContinue));startBtn.onClick(()->run(onSinglePlayer));
        column.add(continueBtn);column.add(Box.createVerticalStrut(14));
        column.add(startBtn);column.add(Box.createVerticalStrut(12));
        column.add(moreBtn);column.add(Box.createVerticalStrut(24));
        nowMusic.setFont(Theme.plain(12));nowMusic.setForeground(Theme.TEXT_FAINT);
        nowMusic.setMaximumSize(new Dimension(340,24));column.add(nowMusic);column.add(Box.createVerticalStrut(32));
        add(column,BorderLayout.WEST);
        JLabel credit=new JLabel("designed by Freelix&xtc");credit.setFont(Theme.plain(12));credit.setForeground(Theme.TEXT_FAINT);
        add(credit,BorderLayout.SOUTH);
        moreMenu.setBorder(new PanelFrame(PanelFrame.Style.STONE));
        moreMenu.setBackground(Theme.PANEL);
        FancyButton book=new FancyButton("卡牌图鉴",FancyButton.Kind.GHOST);
        FancyButton exit=new FancyButton("退出游戏",FancyButton.Kind.GHOST);
        for(FancyButton button:new FancyButton[]{book,settingsBtn,musicBtn,exit}){
            button.setPreferredSize(new Dimension(230,42));moreMenu.add(button);
        }
        book.onClick(()->{moreMenu.setVisible(false);run(onCompendium);});
        settingsBtn.onClick(()->{moreMenu.setVisible(false);run(onSettings);refreshSettingsText();});
        musicBtn.onClick(()->{moreMenu.setVisible(false);run(onMusic);});
        exit.onClick(()->{moreMenu.setVisible(false);run(onExit);});
        moreBtn.onClick(()->{if(moreMenu.isVisible())moreMenu.setVisible(false);else if(moreBtn.isShowing())moreMenu.show(moreBtn,0,moreBtn.getHeight()+6);});
        refreshContinue();
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"),"primary");
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"),"primary");
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"),"close");
        getActionMap().put("primary",new AbstractAction(){public void actionPerformed(ActionEvent event){Sound.uiStone();if(continueBtn.isVisible())run(onContinue);else run(onSinglePlayer);}});
        getActionMap().put("close",new AbstractAction(){public void actionPerformed(ActionEvent event){if(moreMenu.isVisible())moreMenu.setVisible(false);}});
    }
    private void prepareButton(FancyButton button,int height){button.setAlignmentX(0);button.setMaximumSize(new Dimension(340,height));button.setPreferredSize(new Dimension(340,height));}
    void setOnContinue(Runnable action){onContinue=action;}
    void setOnSinglePlayer(Runnable action){onSinglePlayer=action;}
    void setOnCompendium(Runnable action){onCompendium=action;}
    void setOnSettings(Runnable action){onSettings=action;}
    void setOnMusic(Runnable action){onMusic=action;}
    void setOnExit(Runnable action){onExit=action;}
    void refreshContinue(){
        SaveGame save=SaveGame.exists()?SaveGame.load():null;
        boolean present=save!=null;continueBtn.setVisible(present);continueBtn.setEnabled(present);
        continueBtn.setLabel("继续冒险");continueBtn.setToolTipText(present?save.summary():null);
        startBtn.setLabel(present?"开始新冒险":"开始冒险");
        startBtn.setKind(present?FancyButton.Kind.GHOST:FancyButton.Kind.PRIMARY);
        prepareButton(startBtn,present?40:52);
        revalidate();repaint();
    }
    boolean robotContinue(){if(onContinue==null||!continueBtn.isVisible()||!continueBtn.isEnabled())return false;run(onContinue);return true;}
    boolean robotSinglePlayer(){if(onSinglePlayer==null)return false;run(onSinglePlayer);return true;}
    void refreshSettingsText(){settingsBtn.setLabel("设置");}
    void refreshMusic(MusicPlayer player){String label="当前音乐："+player.requested().title+(player.isManual()?" · 手动":" · 自动")+(Settings.musicEnabled?"":"（已关闭）");nowMusic.setText(label);nowMusic.setToolTipText(label+" / "+player.requested().artist);}
    FancyButton musicButton(){return musicBtn;}
    String musicText(){return nowMusic.getText();}
    @Override protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);if(getWidth()<=0||getHeight()<=0)return;
        Graphics2D g=(Graphics2D)graphics.create();Theme.aa(g);SceneArt.paint(g,"exterior",getWidth(),getHeight());
        g.setPaint(new GradientPaint(0,0,new Color(12,18,25,220),getWidth()*.78f,0,new Color(12,18,25,15)));
        g.fillRect(0,0,getWidth(),getHeight());g.dispose();
    }
    private static void run(Runnable action){if(action!=null)action.run();}
}
