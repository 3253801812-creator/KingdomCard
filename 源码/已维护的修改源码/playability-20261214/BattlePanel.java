/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.ActorPanel;
import cardgame.AiBrain;
import cardgame.Battle;
import cardgame.BattlePortraitArt;
import cardgame.Card;
import cardgame.CardDialog;
import cardgame.CardLibrary;
import cardgame.CardMotion;
import cardgame.CardPoolCatalog;
import cardgame.CardSprite;
import cardgame.CardType;
import cardgame.CardView;
import cardgame.DiscardFx;
import cardgame.Ease;
import cardgame.Enemy;
import cardgame.EquipBar;
import cardgame.EquipEffect;
import cardgame.EquipKind;
import cardgame.FancyButton;
import cardgame.FlyCardFx;
import cardgame.FxLayer;
import cardgame.HaloFx;
import cardgame.HandPanel;
import cardgame.Hero;
import cardgame.HighPriest;
import cardgame.Hit;
import cardgame.HitFeedback;
import cardgame.ImpactFx;
import cardgame.LogPanel;
import cardgame.MythicRules;
import cardgame.PassiveProc;
import cardgame.PassivePulseFx;
import cardgame.PileButton;
import cardgame.PileTransferFx;
import cardgame.PixelBattleArt;
import cardgame.Potion;
import cardgame.PotionArt;
import cardgame.PublicExpansion;
import cardgame.RelicDialog;
import cardgame.RuleGuide;
import cardgame.SceneArt;
import cardgame.Settings;
import cardgame.SkillPanel;
import cardgame.SlotMeter;
import cardgame.Sound;
import cardgame.SoundButton;
import cardgame.Special;
import cardgame.StatusType;
import cardgame.TextLabel;
import cardgame.Theme;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

final class BattlePanel
extends JPanel {
    private Runnable onBattleMenu;
    private final FancyButton menuBtn = new FancyButton("菜单", FancyButton.Kind.GHOST);
    private static final int PAD = 16;
    private static final int TOP_H = 92;
    private static final int HAND_H = 264;
    private static final int PROMPT_H = 76;
    private static final int SIDE_W = 336;
    private static final int SLOT_H = 66;
    private static final int VERSION_GUTTER = 96;
    private final ActorPanel enemyCard = new ActorPanel(false);
    private final ActorPanel heroCard = new ActorPanel(true);
    private final SlotMeter slots = new SlotMeter();
    private final EquipBar equips = new EquipBar();
    private final HandPanel hand = new HandPanel();
    private final JScrollPane handScroll = new JScrollPane(this.hand, 21, 30);
    private final LogPanel logPanel = new LogPanel();
    private final SkillPanel skillPanel = new SkillPanel();
    private final TextLabel stageLabel = new TextLabel("", Theme.bold(19), Theme.TEXT, TextLabel.Align.LEFT);
    private final TextLabel turnLabel = new TextLabel("", Theme.plain(15), Theme.TEXT_DIM, TextLabel.Align.LEFT);
    private final TextLabel goldLabel = new TextLabel("", Theme.bold(16), Theme.GOLD, TextLabel.Align.LEFT);
    private final TextLabel promptLabel = new TextLabel("", Theme.bold(15), Theme.TEXT, TextLabel.Align.LEFT);
    private final TextLabel numberLabel = new TextLabel("", Theme.bold(20), Theme.GOLD, TextLabel.Align.CENTER);
    private final FancyButton endTurnBtn = new FancyButton("结束回合", FancyButton.Kind.PRIMARY);
    private final FancyButton confirmBtn = new FancyButton("确认", FancyButton.Kind.PRIMARY);
    private final FancyButton cancelSkillBtn = new FancyButton("取消技能", FancyButton.Kind.GHOST);
    private boolean skillPending;
    private boolean skillCancelRequested;
    private boolean quickSkillDiscard;
    private boolean quickChoice;
    private final FancyButton autoBtn = new FancyButton("自动选择", FancyButton.Kind.GHOST);
    private final FancyButton minusBtn = new FancyButton("−", FancyButton.Kind.GHOST);
    private final FancyButton plusBtn = new FancyButton("+", FancyButton.Kind.GHOST);
    private final PileButton drawPileBtn = new PileButton("抽牌堆", Theme.PLAYER, "点击查看还可以抽到的牌");
    private final PileButton discardPileBtn = new PileButton("弃牌堆", Theme.ENEMY, "点击查看本场战斗中已经弃掉的牌");
    private final PileButton deckBtn = new PileButton("牌库", Theme.GOLD, "点击查看本局完整牌组");
    private final JPanel promptButtons = new JPanel(new FlowLayout(2, 8, 0));
    private final SoundButton soundBtn = new SoundButton();
    private final JPanel potionBar = new JPanel(new FlowLayout(0, 6, 0));
    private final List<FancyButton> potionBtns = new ArrayList<FancyButton>();
    private JPanel topRightHolder;
    private Controller controller;
    private Battle battle;
    private Hero hero;
    private Enemy enemy;
    private Mode mode = Mode.IDLE;
    private int needCount;
    private Consumer<List<Integer>> discardDone;
    private boolean discardDistinct;
    private Consumer<Integer> numberDone;
    private int numberValue;
    private int numberMin;
    private int numberMax;
    private Consumer<List<Integer>> choiceDone;
    private String[] choiceOptions = new String[0];
    private int choiceMax = 1;
    private final List<Integer> choicePicked = new ArrayList<Integer>();
    private final List<FancyButton> optionBtns = new ArrayList<FancyButton>();
    private JPanel promptPanel;
    private final List<CardView> pickOrder = new ArrayList<CardView>();
    private final java.util.Set<Integer> heldKeys = new java.util.HashSet<>();
    private String basePrompt = "";
    private long hintUntil;
    private CardView previewed;
    private final java.awt.event.WindowFocusListener clearHeldKeys = new java.awt.event.WindowAdapter() {
        @Override public void windowLostFocus(java.awt.event.WindowEvent e) { heldKeys.clear(); }
    };

    @Override public void addNotify(){
        super.addNotify();
        java.awt.Window window=SwingUtilities.getWindowAncestor(this);
        if(window!=null) window.addWindowFocusListener(clearHeldKeys);
    }
    @Override public void removeNotify(){
        java.awt.Window window=SwingUtilities.getWindowAncestor(this);
        if(window!=null) window.removeWindowFocusListener(clearHeldKeys);
        super.removeNotify();
    }
    private String bannerText = "";
    private double bannerLife;
    private String bannerCaster = "";
    private boolean bannerHero;
    private CardView focusCard;
    private final FxLayer fx = new FxLayer();
    private volatile boolean animating;
    private int lastHeroHp = -1;
    private boolean discardStyleNext;
    private boolean suppressFx;
    private boolean suppressBanner;
    static boolean robotDebug = false;
    private boolean choiceRequired;
    private boolean discardSameRarity;
    private static final double FLY_MS = 260.0;
    private static final double IMPACT_DELAY_MS = 190.0;
    private static final double IMPACT_MS = 300.0;
    private double shakeAmp;
    private double shakeAtMs;
    private double pendingShake;
    private double animMs;
    private int animWaitMs = Settings.animWaitMs;
    private long ticks;
    private static final int BANNER_BAND_UP = 270;
    private static final int BANNER_BAND_DOWN = 120;

    void setOnBattleMenu(Runnable runnable) {
        this.onBattleMenu = runnable;
    }

    FancyButton menuButtonForTest() {
        return this.menuBtn;
    }

    void openBattleMenu() {
        if (this.menuBtn.isEnabled() && this.onBattleMenu != null) {
            this.onBattleMenu.run();
        }
    }

    void suppressBannerForTest(boolean bl) {
        this.suppressBanner = bl;
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        SceneArt.paint(graphics2D, "interior", this.getWidth(), this.getHeight());
        SceneArt.parchment(graphics2D, 10, 7, Math.min(570, this.getWidth() - 180), 53);
        Rectangle rectangle = this.rectInPanel(this.slots);
        SceneArt.parchment(graphics2D, rectangle.x - 8, rectangle.y - 5, rectangle.width + 16, rectangle.height + 10);
        Rectangle rectangle2 = this.rectInPanel(this.promptLabel);
        if (rectangle2.width > 0 && rectangle2.height > 0 && !this.promptLabel.getText().isEmpty()) {
            SceneArt.parchment(graphics2D, rectangle2.x - 5, rectangle2.y - 3, rectangle2.width + 10, rectangle2.height + 6);
        }
        graphics2D.dispose();
    }

    BattlePanel() {
        JComponent jComponent;
        this.setOpaque(false);
        this.setLayout(new BorderLayout());
        JPanel jPanel = new JPanel(null){

            @Override
            public void doLayout() {
                int n = this.getWidth();
                if (BattlePanel.this.topRightHolder != null) {
                    int n2 = 560;
                    BattlePanel.this.topRightHolder.setBounds(Math.max(456, n - 16 - n2), 0, n2, 54);
                }
                BattlePanel.this.potionBar.setBounds(16, 54, 500, 36);
            }
        };
        jPanel.setOpaque(false);
        jPanel.setPreferredSize(new Dimension(100, 92));
        this.stageLabel.setBounds(16, 10, 420, 24);
        this.turnLabel.setBounds(18, 34, 520, 20);
        jPanel.add(this.stageLabel);
        jPanel.add(this.turnLabel);
        JPanel jPanel2 = new JPanel(new FlowLayout(2, 8, 8));
        jPanel2.setOpaque(false);
        FancyButton fancyButton = new FancyButton("角色特性", FancyButton.Kind.GHOST);
        fancyButton.onClick(this::showHelp);
        FancyButton fancyButton2 = new FancyButton("遗物", FancyButton.Kind.GHOST);
        fancyButton2.onClick(this::showRelics);
        this.goldLabel.setVisible(false);
        jPanel2.add(this.goldLabel);
        jPanel2.add(fancyButton2);
        jPanel2.add(this.soundBtn.component());
        jPanel2.add(fancyButton);
        this.menuBtn.onClick(this::openBattleMenu);
        jPanel2.add(this.menuBtn);
        jPanel.add(jPanel2);
        this.topRightHolder = jPanel2;
        this.potionBar.setOpaque(false);
        int n = 0;
        while (n < 4) {
            int n2 = n++;
            jComponent = new FancyButton("空", FancyButton.Kind.GHOST);
            jComponent.setPreferredSize(new Dimension(118, 36));
            jComponent.setFont(Theme.plain(12));
            ((FancyButton)jComponent).setEnabled(false);
            ((FancyButton)jComponent).onClick(() -> hotkeyPotion(n2));
            this.potionBtns.add((FancyButton)jComponent);
            this.potionBar.add(jComponent);
        }
        jPanel.add(this.potionBar);
        this.add((Component)jPanel, "North");
        JPanel jPanel3 = new JPanel(null){

            @Override
            public void doLayout() {
                int n = this.getWidth();
                int n2 = this.getHeight();
                int n3 = Math.min(360, Math.max(320, (n - 32) * 5 / 9));
                int n4 = 140;
                int n5 = Math.max(140, Math.min(300, n - 32 - n3 - 12));
                int n6 = n2 - n4 - 6 - 66 - 8;
                boolean bl = n6 < 74;
                int n7 = bl ? Math.max(56, Math.min(n4, n2 - n4 - 24)) : Math.max(56, Math.min(n4, n6 - 6 - 12));
                BattlePanel.this.equips.setBounds(16, 6, n5, n7);
                BattlePanel.this.enemyCard.setBounds(n - 16 - n3, 6, n3, n4);
                BattlePanel.this.heroCard.setBounds(16, n2 - n4 - 6, n3, n4);
                int n8 = Math.min(440, n3);
                BattlePanel.this.slots.setBounds(bl ? n - 16 - n8 : 18, bl ? n2 - 66 - 6 : n6, n8, 66);
            }
        };
        jPanel3.setOpaque(false);
        jPanel3.add(this.equips);
        jPanel3.add(this.enemyCard);
        jPanel3.add(this.heroCard);
        jPanel3.add(this.slots);
        jPanel3.setComponentZOrder(this.equips, 0);
        JPanel jPanel4 = new JPanel(new BorderLayout());
        jPanel4.setOpaque(false);
        jPanel4.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        jPanel4.add((Component)jPanel3, "Center");
        this.add((Component)jPanel4, "Center");
        jComponent = new JPanel(new BorderLayout());
        jComponent.setOpaque(false);
        JPanel jPanel5 = new JPanel(new BorderLayout());
        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new Dimension(100, 264));
        jPanel5.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
        this.handScroll.setBorder(null);
        this.handScroll.setOpaque(false);
        this.handScroll.getViewport().setOpaque(false);
        this.handScroll.setWheelScrollingEnabled(true);
        this.handScroll.setBackground(Theme.BG_BOTTOM);
        JScrollBar jScrollBar = this.handScroll.getHorizontalScrollBar();
        jScrollBar.setUnitIncrement(56);
        jScrollBar.setBlockIncrement(148);
        jScrollBar.setBackground(Theme.BG_BOTTOM);
        jPanel5.add((Component)this.handScroll, "Center");
        JPanel jPanel6 = new JPanel(null){

            @Override
            public void doLayout() {
                int n;
                int n2;
                int n3;
                int n4 = this.getWidth();
                if (BattlePanel.this.mode == Mode.CHOICE) {
                    int n5;
                    BattlePanel.this.promptLabel.setBounds(24, 4, n4 - 32 - 16, 42);
                    int n6 = 24;
                    int n7 = Math.min(230, (n4 - 32 - 200 - BattlePanel.this.optionBtns.size() * 8) / Math.max(1, BattlePanel.this.optionBtns.size()));
                    for (n5 = 0; n5 < BattlePanel.this.optionBtns.size(); ++n5) {
                        FancyButton fancyButton = BattlePanel.this.optionBtns.get(n5);
                        if (!fancyButton.isVisible()) continue;
                        fancyButton.setBounds(n6, 50, n7, 42);
                        n6 += n7 + 8;
                    }
                    n5 = 168;
                    BattlePanel.this.promptButtons.setBounds(n4 - 16 - 96 - n5, 46, n5, 56);
                    return;
                }
                int n8 = 24;
                if (BattlePanel.this.drawPileBtn.isVisible()) {
                    n3 = 112;
                    n2 = 58;
                    n = 1;
                    BattlePanel.this.drawPileBtn.setBounds(16, n, n3, n2);
                    BattlePanel.this.discardPileBtn.setBounds(16 + n3 + 6, n, n3, n2);
                    BattlePanel.this.deckBtn.setBounds(16 + (n3 + 6) * 2, n, n3, n2);
                    n8 = 16 + (n3 + 6) * 3 + 8;
                }
                n3 = BattlePanel.this.mode==Mode.PLAY ? 196 : 476;
                n2 = Math.max(316, n4 - 16 - 96 - n3);
                BattlePanel.this.promptButtons.setBounds(n2, 8, n3, 56);
                n = n2 - 12 - 46;
                BattlePanel.this.plusBtn.setBounds(n, 12, 46, 36);
                BattlePanel.this.minusBtn.setBounds(n -= 54, 12, 46, 36);
                BattlePanel.this.numberLabel.setBounds(n -= 104, 14, 96, 26);
                BattlePanel.this.promptLabel.setBounds(n8, 8, Math.max(150, (BattlePanel.this.mode == Mode.NUMBER ? n : n2) - 12 - n8), 44);
            }
        };
        jPanel6.setOpaque(false);
        this.promptPanel = jPanel6;
        jPanel6.setPreferredSize(new Dimension(100, 76));
        jPanel6.add(this.promptLabel);
        jPanel6.add(this.numberLabel);
        jPanel6.add(this.minusBtn);
        jPanel6.add(this.plusBtn);
        this.promptButtons.setOpaque(false);
        jPanel6.add(this.promptButtons);
        this.drawPileBtn.setVisible(false);
        this.discardPileBtn.setVisible(false);
        this.deckBtn.setVisible(false);
        this.drawPileBtn.onClick(() -> openPiles(0));
        this.discardPileBtn.onClick(() -> openPiles(1));
        this.deckBtn.onClick(() -> openPiles(2));
        jPanel6.add(this.drawPileBtn);
        jPanel6.add(this.discardPileBtn);
        jPanel6.add(this.deckBtn);
        JPanel jPanel7 = new JPanel(new BorderLayout());
        jPanel7.setOpaque(false);
        jPanel7.add((Component)jPanel6, "Center");
        JPanel jPanel8 = new JPanel(new BorderLayout());
        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new Dimension(336, 264));
        jPanel8.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 16));
        jPanel8.add((Component)this.skillPanel, "Center");
        jComponent.add((Component)jPanel5, "Center");
        jComponent.add((Component)jPanel8, "East");
        jComponent.add((Component)jPanel7, "South");
        this.add((Component)jComponent, "South");
        this.hand.setListener(this::onCardClicked);
        this.hand.setHoverChanged(this::refreshPreview);
        this.installHotkeys();
        this.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED)!=0) heldKeys.clear();
        });
        this.endTurnBtn.setToolTipText("结束回合（E）");
        this.endTurnBtn.onClick(this::hotkeyEndTurn);
        this.skillPanel.setListener(() -> {
            if (this.skillPending) {
                this.cancelSkillSelection();
                return;
            }
            if (this.mode == Mode.PLAY && this.hero != null && this.hero.canUseSkill() && this.hero.skillBlockedReason() == null && this.controller != null) {
                if (robotDebug) {
                    System.out.println("      [skill] 面板被点击 → onUseSkill");
                }
                this.skillPending = true;
                this.skillCancelRequested = false;
                this.skillPanel.setSelectingSkill(true);
                this.setMode(Mode.IDLE, "选择技能材料…再次点击技能可取消");
                this.controller.onUseSkill();
            } else if (robotDebug) {
                System.out.println("      [skill] 面板被点击但被拦下：mode=" + String.valueOf((Object)this.mode) + " canUse=" + (this.hero != null && this.hero.canUseSkill()) + " blocked=" + (this.hero == null ? "-" : this.hero.skillBlockedReason()));
            }
        });
        this.endTurnBtn.setPreferredSize(new Dimension(178, 50));
        this.confirmBtn.onClick(this::confirmPrompt);
        this.cancelSkillBtn.onClick(this::cancelSkillSelection);
        this.autoBtn.onClick(() -> {
            if (this.mode == Mode.DISCARD && this.discardDone != null) {
                List<Integer> list = this.discardSameRarity ? HighPriest.sealPair(this.hero) : (this.discardDistinct ? AiBrain.pickWorstDistinct(this.hero, this.needCount) : AiBrain.pickWorst(this.hero, this.needCount));
                Consumer<List<Integer>> consumer = this.discardDone;
                this.discardDone=null;
                this.skillPending=false;
                this.skillPanel.setSelectingSkill(false);
                this.setMode(Mode.IDLE, "（自动选择）");
                consumer.accept(list);
            }
        });
        this.minusBtn.onClick(() -> {
            this.numberValue = Math.max(this.numberMin, this.numberValue - 1);
            this.numberLabel.setText(this.numberValue + " 张");
        });
        this.plusBtn.onClick(() -> {
            this.numberValue = Math.min(this.numberMax, this.numberValue + 1);
            this.numberLabel.setText(this.numberValue + " 张");
        });
        this.setMode(Mode.IDLE, "准备中…");
    }

    void setController(Controller controller) {
        this.controller = controller;
    }

    LogPanel log() {
        return this.logPanel;
    }

    SoundButton soundButton() {
        return this.soundBtn;
    }

    int[] bannerCenterForTest() {
        return this.playZoneCenter();
    }

    Hero heroForTest() {
        return this.hero;
    }

    Component[] stageComponentsForTest() {
        return new Component[]{this.equips, this.enemyCard, this.heroCard, this.slots};
    }

    void confirmPromptForTest() {
        this.confirmPrompt();
    }

    String stageText() {
        return this.stageLabel.getText();
    }

    Hero heroRef() {
        return this.hero;
    }

    void refreshSoundButton() {
        this.soundBtn.refresh();
    }

    List<CardView> handViews() {
        return this.hand.views();
    }

    EquipBar equipBarForTest() {
        return this.equips;
    }

    String modeName() {
        return this.mode.name();
    }

    static void click(Component component) {
        long l = System.currentTimeMillis();
        component.dispatchEvent(new MouseEvent(component, 504, l, 0, component.getWidth() / 2, component.getHeight() / 2, 0, false));
        component.dispatchEvent(new MouseEvent(component, 501, l + 1L, 0, component.getWidth() / 2, component.getHeight() / 2, 1, false, 1));
        component.dispatchEvent(new MouseEvent(component, 502, l + 2L, 0, component.getWidth() / 2, component.getHeight() / 2, 1, false, 1));
        component.dispatchEvent(new MouseEvent(component, 500, l + 3L, 0, component.getWidth() / 2, component.getHeight() / 2, 1, false, 1));
        component.dispatchEvent(new MouseEvent(component, 505, l + 4L, 0, component.getWidth() / 2, component.getHeight() / 2, 0, false));
    }

    boolean robotStep() {
        if (this.mode == Mode.PLAY) {
            List<CardView> list = this.hand.views();
            for (int i = 0; i < list.size(); ++i) {
                if (!list.get(i).isPlayable()) continue;
                BattlePanel.click(list.get(i));
                return true;
            }
            if (this.skillPanel.activeUsable()) {
                this.robotUseSkill();
                return true;
            }
            BattlePanel.click(this.endTurnBtn);
            return true;
        }
        if (this.mode == Mode.DISCARD) {
            BattlePanel.click(this.autoBtn);
            return true;
        }
        if (this.mode == Mode.NUMBER) {
            BattlePanel.click(this.confirmBtn);
            return true;
        }
        if (this.mode == Mode.CHOICE) {
            if (this.choiceRequired && this.choicePicked.isEmpty() && !this.optionBtns.isEmpty()) {
                BattlePanel.click(this.optionBtns.get(0));
            }
            BattlePanel.click(this.confirmBtn);
            return true;
        }
        if (robotDebug) {
            System.out.println("      [robot] 卡在模式 " + String.valueOf((Object)this.mode) + " hero.canUseSkill=" + (this.hero != null && this.hero.canUseSkill()) + " activeUsable=" + this.skillPanel.activeUsable() + " 手牌=" + (this.hero == null ? -1 : this.hero.hand.size()));
        }
        return false;
    }

    boolean robotUseSkill() {
        Rectangle rectangle = this.skillPanel.activeRowRect();
        if (robotDebug) {
            System.out.println("      [skill] 机器人点技能面板：rect=" + String.valueOf(rectangle) + " activeUsable=" + this.skillPanel.activeUsable());
        }
        if (rectangle.width <= 0) {
            return false;
        }
        int n = rectangle.x + rectangle.width / 2;
        int n2 = rectangle.y + rectangle.height / 2;
        long l = System.currentTimeMillis();
        this.skillPanel.dispatchEvent(new MouseEvent(this.skillPanel, 504, l, 0, n, n2, 0, false));
        this.skillPanel.dispatchEvent(new MouseEvent(this.skillPanel, 501, l + 1L, 0, n, n2, 1, false, 1));
        this.skillPanel.dispatchEvent(new MouseEvent(this.skillPanel, 502, l + 2L, 0, n, n2, 1, false, 1));
        this.skillPanel.dispatchEvent(new MouseEvent(this.skillPanel, 500, l + 3L, 0, n, n2, 1, false, 1));
        return true;
    }

    void attach(Battle battle, Hero hero, Enemy enemy, int n, int n2) {
        this.fx.clear();
        this.heldKeys.clear();
        this.setMode(Mode.IDLE,"准备战斗…");
        this.skillPanel.setSelectingSkill(false);
        this.skillPending=false;
        this.skillCancelRequested=false;
        this.discardDone=null;
        this.hand.clearCards();
        this.focusCard = null;
        this.discardStyleNext = false;
        this.pickOrder.clear();
        hero.trackCardMotions();
        hero.trackPassiveProcs();
        this.battle = battle;
        this.hero = hero;
        this.enemy = enemy;
        this.enemyCard.setActor(enemy);
        this.heroCard.setActor(hero);
        this.enemyCard.setSubtitle((String)(enemy.skill == null ? "" : "专属：" + enemy.skill.name));
        this.refreshIntent();
        this.lastHeroHp = hero.hp;
        this.heroCard.setSubtitle(hero.skillNamesText().replace("【","").replace("】",""));
        this.slots.setHero(hero);
        this.equips.setHero(hero);
        this.skillPanel.setHero(hero);
        if (n2 == 12) {
            this.stageLabel.setText("第 1 层 · 节点 " + n + " / " + n2 + "   " + enemy.name);
        } else {
            this.stageLabel.setText("第 " + n + " / " + n2 + " 关   " + enemy.name);
        }
        this.turnLabel.setText("战斗开始 · 你的生命 " + hero.hp + "/" + hero.maxHp);
        this.refreshHand(false);
        this.refreshPotions();
        this.logPanel.clear();
        this.banner("战斗开始");
    }

    private void refreshIntent() {
        if (this.enemy == null) {
            this.enemyCard.setIntent("", null);
        } else {
            this.enemyCard.setIntent(this.enemy.upcomingIntentText(this.hero), this.enemy.upcomingIntentKind());
            this.enemyCard.setSubtitle(this.enemy.traitSummary());
            this.enemyCard.setToolTipText("<html>" + this.enemy.intentDescription(this.hero).replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>") + "</html>");
        }
    }

    private void spawnIncomingHitFx(int n) {
        Rectangle rectangle = this.rectInPanel(this.heroCard);
        if (rectangle.width <= 0 || rectangle.height <= 0) {
            return;
        }
        this.fx.add(new ImpactFx(rectangle.x, rectangle.y, rectangle.width, rectangle.height, Theme.ENEMY, 0.0, 280.0, false));
        this.scheduleShake(0.0, Math.min(6.0, 2.0 + (double)n * 0.35));
        this.animating = true;
        this.repaint();
    }

    private void refreshPreview() {
        if (this.mode != Mode.PLAY || this.hero == null || this.enemy == null || this.battle == null || this.battle.isFinished()) {
            this.enemyCard.setPreview("", null);
            this.heroCard.setPreview("", null);
            return;
        }
        CardView cardView = this.hand.hoveredCard();
        if (cardView!=null && previewed==cardView) return;
        previewed=cardView;
        if (cardView == null) {
            if (hintUntil==0 && !basePrompt.equals(promptLabel.getText())) promptLabel.setText(basePrompt);
            this.enemyCard.setPreview("", null);
            this.heroCard.setPreview("", null);
            return;
        }
        Card card = cardView.card();
        boolean bl = card.targetsFoe();
        ActorPanel actorPanel = bl ? this.enemyCard : this.heroCard;
        ActorPanel actorPanel2 = bl ? this.heroCard : this.enemyCard;
        actorPanel2.setPreview("", null);
        String reason=PlayAdvice.blocked(battle,hero,card);
        String estimate=PlayAdvice.preview(battle,hero,enemy,card);
        if(!reason.isEmpty()) {
            actorPanel.setPreview(reason,new Color(253,175,142));
        } else {
            actorPanel.setPreview(estimate.isEmpty()?previewText(card):estimate,previewColor(card));
            if(bl && card.block>0) heroCard.setPreview("格挡 "+hero.blockPoints+" → "+(hero.blockPoints+card.block),Theme.PLAYER);
        }
        if (hintUntil==0) {
            String cost=reason.isEmpty()?PlayAdvice.cost(battle,hero,card):reason;
            String text=card.name+"  ·  "+cost+"  ·  右键查看详情";
            if (!text.equals(promptLabel.getText())) promptLabel.setText(text);
        }
    }

    private Color previewColor(Card card) {
        if (!PlayAdvice.blocked(battle,hero,card).isEmpty()) {
            return Theme.TEXT_FAINT;
        }
        if (card.targetsFoe()) {
            return Theme.ENEMY;
        }
        return Theme.PLAYER;
    }

    private int negativeTypeCount(Actor actor) {
        int n = (actor.statusOf(StatusType.VULNERABLE) > 0 ? 1 : 0) + (actor.statusOf(StatusType.FROZEN) > 0 ? 1 : 0);
        if (actor.statusOf(StatusType.POISON) > 0) {
            ++n;
        }
        if (actor.statusOf(StatusType.WEAKEN) > 0) {
            ++n;
        }
        return n;
    }

    private static void sepPreview(StringBuilder stringBuilder) {
        if (stringBuilder.length() > 0) {
            stringBuilder.append("，");
        }
    }

    private String previewText(Card card) {
        int n;
        int n2;
        Hero hero = this.hero;
        Enemy enemy = this.enemy;
        if (MythicRules.text(card.id) != null || "082".equals(card.id) || card.equip != EquipKind.NONE || !card.spawnId.isEmpty() || card.regen > 0 || card.skipDraw || card.endDiscard > 0 || card.rampStep > 0 || card.hits > 1 || card.dmgIfFoeUnblocked > 0 || card.dmgIfNoAttackInHand > 0 || card.nextHitBecomesHeal || card.tripleFoeDebuffs || card.slotBoostThisTurn || card.swapPiles || card.lockPlayThisTurn || card.skipDiscardThisTurn || card.special == Special.SLOT_STRIKE || card.stripBlock > 0) {
            return card.faceText();
        }
        if (PublicExpansion.text(card) != null || card.nextUseDamageBonus > 0) {
            return card.faceText();
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (!PlayAdvice.blocked(battle,hero,card).isEmpty()) {
            stringBuilder.append("缺槽 | ");
        }
        if (card.poison > 0) {
            n2 = card.poison+(PlayAdvice.ready(battle,Relic.SNAKE_RING)?2:0);
            int n3 = enemy.statusOf(StatusType.POISON);
            n = Math.min(enemy.statusLimit(StatusType.POISON), n3 + n2);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("☠ 中毒 ").append(n3).append("→").append(n);
            if (n >= enemy.statusLimit(StatusType.POISON)) {
                stringBuilder.append("（满）");
            }
        }
        if (card.weaken > 0) {
            n2 = card.weaken;
            int n4 = enemy.statusOf(StatusType.WEAKEN);
            n = Math.min(enemy.statusLimit(StatusType.WEAKEN), n4 + n2);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("▼ 虚弱 ").append(n4).append("→").append(n);
            if (n >= enemy.statusLimit(StatusType.WEAKEN)) {
                stringBuilder.append("（满）");
            }
        }
        if (card.draw > 0) {
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("抽 ").append(card.draw).append(" 张");
        }
        if (card.block > 0) {
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("◆ 格挡 ").append(hero.blockPoints).append("→").append(hero.blockPoints + card.block);
        }
        if (card.heal > 0 && !card.cleanse) {
            n2 = card.heal;
            int n5 = Math.min(hero.maxHp, hero.hp + n2);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("✚ 回复 ").append(n5 - hero.hp).append("（").append(hero.hp).append("→").append(n5).append("）");
        }
        if (card.cleanse) {
            n2 = this.negativeTypeCount(hero);
            int n6 = card.heal + 2 * n2;
            n = Math.min(hero.maxHp, hero.hp + n6);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("✚ 清 ").append(n2).append(" 种，回 ").append(n - hero.hp);
        }
        switch (card.special) {
            case FEINT: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("下一张伤害牌伤害×2");
                break;
            }
            case DISASTER: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("双方所有负面状态层数×2");
                break;
            }
            case MAGNET: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append((String)(hero.lastPlayed == null ? "磁铁：无上一张牌" : (hero.lastPlayed.special == Special.MAGNET || hero.lastPlayed.destroysOnUse() ? "磁铁：不能复制磁铁或用后销毁的牌" : "获得上一张「" + hero.lastPlayed.name + "」的临时复制（仅本场）")));
                break;
            }
            case BLOCK_ALL: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("完全格挡 1 次");
                break;
            }
            case HEAL_FULL: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("回满血（+").append(hero.maxHp - hero.hp).append("）");
                break;
            }
            case DEATHWARD: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("死亡时留 10 血");
                break;
            }
        }
        if (stringBuilder.length() == 0) {
            stringBuilder.append("无额外效果");
        }
        stringBuilder.append(" · ").append(PlayAdvice.cost(battle,hero,card));
        return stringBuilder.toString();
    }

    void setTurnText(String string) {
        this.turnLabel.setText(string);
    }

    String turnText(Hero hero) {
        return "你的回合  ·  手牌 "+hero.hand.size()+"  ·  已出 "+hero.playedTotal+"  ·  "+PlayAdvice.endHint(hero)
            +(hero.skipDrawNextTurn?"  ·  下回合跳过摸牌":"");
    }

    void syncAfterDraw() {
        if (this.hero == null) {
            return;
        }
        this.refreshHand(true);
        this.refreshPiles();
        this.setTurnText(this.turnText(this.hero));
        this.repaint();
    }

    private void setMode(Mode mode, String string) {
        if (mode == Mode.PLAY) {
            this.skillPending = false;
            this.skillCancelRequested = false;
            this.skillPanel.setSelectingSkill(false);
        }
        if (this.mode == Mode.CHOICE && mode != Mode.CHOICE) {
            this.choicePicked.clear();
            this.choiceOptions = new String[0];
            this.choiceDone = null;
            for (FancyButton fancyButton : this.optionBtns) {
                fancyButton.setKind(FancyButton.Kind.GHOST);
                fancyButton.setEnabled(false);
                fancyButton.setVisible(false);
                fancyButton.resetTransientState();
            }
        }
        this.mode = mode;
        previewed=null;
        this.menuBtn.setEnabled(mode == Mode.PLAY || mode == Mode.DISCARD || mode == Mode.NUMBER || mode == Mode.CHOICE);
        if (robotDebug) {
            System.out.println("      [mode] -> " + String.valueOf((Object)mode) + " : " + string);
        }
        setPrompt(string);
        this.promptPanel.setPreferredSize(new Dimension(100, mode == Mode.CHOICE ? 112 : 76));
        this.revalidate();
        this.promptButtons.removeAll();
        boolean bl = false;
        switch (mode.ordinal()) {
            case 1: {
                this.promptButtons.add(this.endTurnBtn);
                this.endTurnBtn.setVisible(true);
                break;
            }
            case 2: {
                if (!this.quickSkillDiscard) {
                    this.promptButtons.add(this.autoBtn);
                    this.promptButtons.add(this.confirmBtn);
                }
                if (!this.skillPending) break;
                this.promptButtons.add(this.cancelSkillBtn);
                break;
            }
            case 3: {
                bl = true;
                this.promptButtons.add(this.confirmBtn);
                break;
            }
            case 4: {
                if (this.quickChoice) break;
                this.promptButtons.add(this.confirmBtn);
                break;
            }
        }
        this.numberLabel.setVisible(bl);
        this.minusBtn.setVisible(bl);
        this.plusBtn.setVisible(bl);
        this.promptButtons.revalidate();
        this.promptButtons.repaint();
        this.skillPanel.setMode(mode);
        this.refreshIntent();
        this.refreshPiles();
        this.refreshPotions();
        this.repaint();
    }

    void enterPlayMode() {
        this.refreshHand(true);
        boolean playable = hand.views().stream().anyMatch(CardView::isPlayable);
        this.setMode(Mode.PLAY, playable ? "数字键出牌    右键详情    D 牌库    E 结束回合"
            : "暂无可出手牌，可查看技能和药水，或按 E 结束回合");
    }

    private void refreshPiles() {
        boolean bl = (this.mode == Mode.PLAY || this.mode == Mode.IDLE) && this.hero != null && this.hero.starterDeckMode();
        this.drawPileBtn.setVisible(bl);
        this.discardPileBtn.setVisible(bl);
        this.deckBtn.setVisible(bl);
        this.drawPileBtn.setEnabled(this.mode == Mode.PLAY);
        this.discardPileBtn.setEnabled(this.mode == Mode.PLAY);
        this.deckBtn.setEnabled(this.mode == Mode.PLAY);
        if (bl) {
            this.drawPileBtn.setCount(this.hero.drawPileView().size());
            this.discardPileBtn.setCount(this.hero.discardPileView().size());
            this.deckBtn.setCount(this.hero.masterDeckView().size());
        }
        if (this.promptPanel != null) {
            this.promptPanel.revalidate();
            this.promptPanel.doLayout();
            this.promptPanel.repaint();
        }
    }

    private void openPiles(int page) {
        if (this.hero != null && this.hero.starterDeckMode()) {
            if (mode==Mode.PLAY) PileBrowser.show(this,hero,page);
        }
    }

    int potionButtonCountForTest() {
        return this.potionBtns.size();
    }

    void setGold(int n) {
        this.goldLabel.setText("金币 " + n);
        this.goldLabel.setVisible(true);
    }

    void setGoldVisible(boolean bl) {
        this.goldLabel.setVisible(bl);
    }

    private void installHotkeys() {
        this.bindKey(27, "battle-menu", () -> {
            if (mode==Mode.DISCARD && skillPending) cancelSkillSelection();
            else openBattleMenu();
        });
        this.bindKey(10, "confirmChoice", () -> {
            if (mode==Mode.DISCARD || mode==Mode.NUMBER || mode==Mode.CHOICE) confirmPrompt();
        });
        this.bindKey(84, "potion4Hotkey", () -> hotkeyPotion(3));
        for (int i = 0; i < 9; ++i) {
            final int n = i;
            this.bindKey(49 + i, "card" + (i + 1), new Runnable(){

                @Override
                public void run() {
                    BattlePanel.this.hotkeyCard(n);
                }
            });
        }
        this.bindKey(69, "endTurnHotkey", new Runnable(){

            @Override
            public void run() {
                BattlePanel.this.hotkeyEndTurn();
            }
        });
        this.bindKey(81, "potion1Hotkey", new Runnable(){

            @Override
            public void run() {
                BattlePanel.this.hotkeyPotion(0);
            }
        });
        this.bindKey(87, "potion2Hotkey", new Runnable(){

            @Override
            public void run() {
                BattlePanel.this.hotkeyPotion(1);
            }
        });
        this.bindKey(82, "potion3Hotkey", new Runnable(){

            @Override
            public void run() {
                BattlePanel.this.hotkeyPotion(2);
            }
        });
        this.bindKey(68, "deckHotkey", new Runnable(){

            @Override
            public void run() {
                if (BattlePanel.this.hero != null && BattlePanel.this.hero.starterDeckMode()) {
                    openPiles(2);
                }
            }
        });
    }

    private void bindKey(int n, String string, final Runnable runnable) {
        // A held number, E or Enter must never cascade into the next selection.
        this.getInputMap(2).put(KeyStroke.getKeyStroke(n, 0), string);
        String release=string+"-release";
        this.getInputMap(2).put(KeyStroke.getKeyStroke(n,0,true),release);
        this.getActionMap().put(release,new AbstractAction(){
            public void actionPerformed(ActionEvent e){heldKeys.remove(n);}
        });
        this.getActionMap().put(string, new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                if (heldKeys.add(n)) {
                    runnable.run();
                    if (n==68) heldKeys.remove(n);
                }
            }
        });
    }

    private void hotkeyCard(int n) {
        if (mode!=Mode.PLAY && mode!=Mode.DISCARD) return;
        List<CardView> list = this.hand.views();
        if (n >= 0 && n < list.size()) {
            this.onCardClicked(list.get(n));
        }
    }

    private void hotkeyEndTurn() {
        if (this.mode == Mode.PLAY && this.controller != null) {
            this.setMode(Mode.IDLE,"结算中…");
            this.controller.onEndTurn();
        }
    }

    private void hotkeyPotion(int n) {
        if (this.mode == Mode.PLAY && this.controller != null) {
            if (hero==null || n>=hero.potionSlotCount() || hero.potionAt(n)==null) {
                hint("这个药水槽是空的");return;
            }
            setMode(Mode.IDLE,"使用药水中…");
            this.controller.onUsePotion(n);
        }
    }

    private void refreshPotions() {
        if (this.hero == null) {
            return;
        }
        for (int i = 0; i < this.potionBtns.size(); ++i) {
            FancyButton fancyButton = this.potionBtns.get(i);
            fancyButton.setVisible(i < this.hero.potionSlotCount());
            if (i >= this.hero.potionSlotCount()) continue;
            Potion potion = this.hero.potionAt(i);
            if (potion == null) {
                fancyButton.setImage(null);
                fancyButton.setLabel("空");
                fancyButton.setToolTipText("空药水槽");
                fancyButton.setEnabled(false);
                continue;
            }
            fancyButton.setImage(PotionArt.image(potion, 30));
            fancyButton.setLabel(potion.name);
            fancyButton.setToolTipText("快捷键 "+ "QWRT".charAt(i)+"  ·  "+potion.desc);
            fancyButton.setEnabled(this.mode == Mode.PLAY);
        }
    }

    private void showRelics() {
        if (this.hero == null || this.hero.relics().isEmpty()) {
            JOptionPane.showMessageDialog(this, "本局还没有获得遗物。", "遗物", 1);
            return;
        }
        RelicDialog.showOwned(this, this.hero.relics());
    }

    void enterWaitingMode(String string) {
        this.setMode(Mode.IDLE, string + " 行动中…");
        this.refreshHand(false);
    }

    void enterDiscardMode(int n, String string, boolean bl, Consumer<List<Integer>> consumer) {
        boolean bl2;
        boolean bl3 = bl2 = string != null && (string.startsWith("【神印】") || string.startsWith("【财令】") || string.startsWith("【突围】") || string.startsWith("【巧变】"));
        if (bl2 && this.skillCancelRequested) {
            this.skillCancelRequested = false;
            this.skillPending = false;
            this.skillPanel.setSelectingSkill(false);
            consumer.accept(new ArrayList<>());
            return;
        }
        this.skillPending = bl2;
        this.quickSkillDiscard = bl2 && n == 1 && string.startsWith("【巧变】");
        this.skillPanel.setSelectingSkill(bl2);
        this.cancelSkillBtn.setLabel(this.quickSkillDiscard ? "不发动（阶段照常）" : "取消技能");
        this.needCount = n;
        this.discardDone = consumer;
        this.discardDistinct = bl;
        this.discardSameRarity = string != null && string.startsWith("【神印】");
        this.pickOrder.clear();
        this.hand.clearSelection();
        this.refreshHand(false);
        this.discardStyleNext = true;
        if (string==null) string="选择手牌";
        for(int i=0;i<hand.views().size();i++) hand.views().get(i).describe(i+1,"","");
        this.setMode(Mode.DISCARD, (string.startsWith("【") ? string+"  " : "【"+string+"】")+"请点选 " + n + (this.discardSameRarity ? " 张牌销毁（稀有度相同）" : " 张牌弃置") + (bl ? "（牌名不可重复）" : "") + "（已选 0/" + n + "）");
    }

    void enterDiscardMode(int n, String string, Consumer<List<Integer>> consumer) {
        this.enterDiscardMode(n, string, false, consumer);
    }

    void enterNumberMode(int n, int n2, String string, Consumer<Integer> consumer) {
        this.numberDone = consumer;
        this.numberMin = n;
        this.numberMax = n2;
        this.numberValue = Math.max(n, Math.min(n2, this.hero != null && this.hero.hand.size() <= 3 ? n2 : 2));
        this.numberLabel.setText(this.numberValue + " 张");
        this.setMode(Mode.NUMBER, "【" + string + "】选择数量：");
    }

    void enterChoiceMode(String[] stringArray, int n, String string, Consumer<List<Integer>> consumer) {
        int n2;
        this.quickChoice = string != null && string.startsWith("【巧变】") && n == 1;
        this.choiceRequired = string != null && string.startsWith("【巧变】清除");
        this.choiceDone = consumer;
        this.choiceOptions = (String[])stringArray.clone();
        this.choiceMax = n;
        this.choicePicked.clear();
        for (n2 = 0; n2 < this.optionBtns.size(); ++n2) {
            this.optionBtns.get(n2).setKind(FancyButton.Kind.GHOST);
            this.optionBtns.get(n2).setEnabled(false);
            this.optionBtns.get(n2).resetTransientState();
            this.optionBtns.get(n2).setVisible(false);
        }
        while (this.optionBtns.size() < stringArray.length) {
            final int option = n2 = this.optionBtns.size();
            FancyButton fancyButton = new FancyButton(stringArray[n2], FancyButton.Kind.GHOST);
            fancyButton.onClick(new Runnable(){

                @Override
                public void run() {
                    BattlePanel.this.toggleOption(option);
                }
            });
            this.optionBtns.add(fancyButton);
            this.promptPanel.add(fancyButton);
        }
        for (n2 = 0; n2 < stringArray.length; ++n2) {
            this.optionBtns.get(n2).setLabel(stringArray[n2]);
            this.optionBtns.get(n2).setVisible(true);
            this.optionBtns.get(n2).setEnabled(true);
            this.optionBtns.get(n2).setKind(FancyButton.Kind.GHOST);
        }
        this.setMode(Mode.CHOICE, "【" + string + "】已选 0/" + n);
        this.doLayout();
    }

    private void toggleOption(int n) {
        if (this.mode != Mode.CHOICE || n < 0 || n >= this.choiceOptions.length) {
            return;
        }
        if (this.choicePicked.contains(n)) {
            this.choicePicked.remove((Object)n);
        } else {
            if (this.choiceMax == 1) {
                this.choicePicked.clear();
            }
            if (this.choicePicked.size() >= this.choiceMax) {
                this.hint("最多只能选 " + this.choiceMax + " 项");
                return;
            }
            this.choicePicked.add(n);
        }
        for (int i = 0; i < this.optionBtns.size(); ++i) {
            boolean bl;
            this.optionBtns.get(i).setKind((bl = this.choicePicked.contains(i)) ? FancyButton.Kind.GOLD : FancyButton.Kind.GHOST);
        }
        setPrompt("已选 " + this.choicePicked.size() + "/" + this.choiceMax + "（再次点击可取消）");
        if (this.quickChoice && !this.choicePicked.isEmpty()) {
            this.confirmPrompt();
        }
        this.repaint();
    }

    private void cancelSkillSelection() {
        if (!this.skillPending) {
            return;
        }
        if (this.discardDone == null || this.mode != Mode.DISCARD) {
            this.skillCancelRequested = true;
            this.skillPanel.setSelectingSkill(false);
            return;
        }
        Consumer<List<Integer>> consumer = this.discardDone;
        this.discardDone = null;
        this.skillPending = false;
        this.skillCancelRequested = false;
        this.hand.clearSelection();
        this.pickOrder.clear();
        this.skillPanel.setSelectingSkill(false);
        this.setMode(Mode.IDLE, "已取消技能");
        consumer.accept(new ArrayList<>());
    }

    private void confirmPrompt() {
        if (this.mode == Mode.DISCARD && this.discardDone != null) {
            List<Integer> list = this.selectedIndices();
            if (list.size() != this.needCount) {
                this.hint("还需要选 " + (this.needCount - list.size()) + " 张");
                return;
            }
            Consumer<List<Integer>> consumer = this.discardDone;
            this.discardDone = null;
            this.skillPending = false;
            this.skillPanel.setSelectingSkill(false);
            this.setMode(Mode.IDLE, "处理中…");
            consumer.accept(list);
        } else if (this.mode == Mode.NUMBER && this.numberDone != null) {
            Consumer<Integer> consumer = this.numberDone;
            this.numberDone = null;
            this.setMode(Mode.IDLE, "处理中…");
            consumer.accept(this.numberValue);
        } else if (this.mode == Mode.CHOICE && this.choiceDone != null) {
            if (this.choicePicked.isEmpty() && this.choiceRequired) {
                this.hint("请选择要清除的负面状态");
                return;
            }
            Consumer<List<Integer>> consumer = this.choiceDone;
            this.choiceDone = null;
            ArrayList<Integer> arrayList = new ArrayList<Integer>(this.choicePicked);
            this.setMode(Mode.IDLE, "处理中…");
            consumer.accept(arrayList);
        }
    }

    private List<Integer> selectedIndices() {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        List<CardView> list = this.hand.views();
        for (int i = 0; i < list.size(); ++i) {
            if (!list.get(i).isSelected()) continue;
            arrayList.add(i);
        }
        return arrayList;
    }

    private void onCardClicked(CardView cardView) {
        if (cardView.inTransit()) {
            return;
        }
        if (this.mode == Mode.PLAY) {
            List<CardView> list = this.hand.views();
            int n = list.indexOf(cardView);
            if (n < 0) {
                return;
            }
            if (!cardView.isPlayable()) {
                this.hint(cardView.card().name+"  ·  "+PlayAdvice.blocked(battle,hero,cardView.card()));
                return;
            }
            this.setMode(Mode.IDLE, "出牌中…");
            if (this.controller != null) {
                this.controller.onPlayCard(n);
            }
        } else if (this.mode == Mode.DISCARD) {
            if (!cardView.isSelected() && pickOrder.size()>=needCount) {
                hint("已选满 "+needCount+" 张，再点一次已选牌即可取消");return;
            }
            CardRarity object;
            if (!cardView.isSelected() && this.discardSameRarity) {
                object = CardLibrary.rarity(cardView.card());
                if (HighPriest.higherCards(object, CardPoolCatalog.forHero(this.hero)).isEmpty()) {
                    this.hint("当前没有比这张牌稀有度更高的牌");
                    return;
                }
                for (CardView cardView2 : this.hand.views()) {
                    if (!cardView2.isSelected() || CardLibrary.rarity(cardView2.card()) == object) continue;
                    this.hint("【神印】请选择两张稀有度相同的牌");
                    return;
                }
            }
            if (!cardView.isSelected() && this.discardDistinct && this.pickedSameName(cardView)) {
                this.hint("请选牌名不同的手牌：「" + cardView.card().name + "」已经选过了");
                return;
            }
            cardView.setSelected(!cardView.isSelected());
            Sound.uiStone();
            if (cardView.isSelected()) {
                if (!this.pickOrder.contains(cardView)) {
                    this.pickOrder.add(cardView);
                }
            } else {
                this.pickOrder.remove(cardView);
            }
            this.refreshBadges();
            List<Integer> picks = this.selectedIndices();
            setPrompt("请点选 " + this.needCount + (this.discardSameRarity ? " 张牌销毁（稀有度相同）" : " 张牌弃置") + (this.discardDistinct ? "（牌名不可重复）" : "") + "（已选 " + picks.size() + "/" + this.needCount + "）");
            if (this.quickSkillDiscard && picks.size() == this.needCount) {
                this.confirmPrompt();
            }
        }
    }

    private boolean pickedSameName(CardView cardView) {
        List<CardView> list = this.hand.views();
        for (int i = 0; i < list.size(); ++i) {
            CardView cardView2 = list.get(i);
            if (cardView2 == cardView || !cardView2.isSelected() || !cardView2.card().name.equals(cardView.card().name)) continue;
            return true;
        }
        return false;
    }

    private void refreshBadges() {
        List<CardView> list = this.hand.views();
        for (int i = 0; i < list.size(); ++i) {
            CardView cardView;
            int n = this.pickOrder.indexOf(cardView = list.get(i));
            cardView.setBadge(n >= 0 ? String.valueOf(n + 1) : null);
        }
    }

    void refreshHand(boolean bl) {

        if (this.hero == null) {
            return;
        }
        previewed=null;
        this.hand.setEmptyText(hero.skipDrawNextTurn?"手牌为空 · 下回合跳过摸牌":"手牌为空 · 通常每回合摸 "+hero.normalTurnDrawCount()+" 张");
        List<CardMotion> list = this.hero.drainCardMotions();
        ArrayList<CardView> arrayList = new ArrayList<CardView>(this.hand.views());
        List<CardView> list2 = this.hand.setCards(new ArrayList<Card>(this.hero.hand), false, this.hero, list);
        for(int i=0;i<hand.views().size();i++) {
            CardView v=hand.views().get(i);
            Card c=v.card();
            String reason=bl?PlayAdvice.blocked(battle,hero,c):"";
            String context="";
            if (bl && enemy!=null) {
                String preview=PlayAdvice.preview(battle,hero,enemy,c);
                context=(reason.isEmpty()?PlayAdvice.cost(battle,hero,c):reason)
                    +(preview.isEmpty() || !reason.isEmpty()?"":"\n"+preview);
            }
            v.describe(bl?i+1:0,reason,context);
        }
        this.hand.doLayout();
        boolean bl2 = this.discardStyleNext;
        if (!list2.isEmpty() && this.battle != null && !this.battle.isFinished()) {
            List<CardMotion> collection = new ArrayList<>();
            for (CardMotion object : list) {
                if (object.kind == CardMotion.Kind.DRAW) continue;
                collection.add(object);
            }
            for (CardView cardView : list2) {
                CardMotion leaving = null;
                this.fx.cancelTransfer(cardView);

                for (CardMotion cardMotion : collection) {
                    if (cardMotion.card != cardView.card()) continue;
                    leaving = cardMotion;
                    break;
                }
                if (leaving != null) {
                    collection.remove(leaving);
                }
                boolean bl3 = leaving == null ? bl2 : leaving.kind == CardMotion.Kind.DISCARD;
                this.spawnLeaveAnim(Collections.singletonList(cardView), bl3, leaving == null && bl2 && this.discardSameRarity);
            }
        }
        java.util.Set<CardView> entering = Collections.newSetFromMap(new IdentityHashMap<>());
        int n = 0;
        block3: for (CardMotion cardMotion : list) {
            if (cardMotion.kind != CardMotion.Kind.DRAW) continue;
            for (CardView cardView : this.hand.views()) {
                if (cardView.card() != cardMotion.card || arrayList.contains(cardView) || !entering.add(cardView)) continue;
                cardView.snapToTarget();
                this.fx.add(new PileTransferFx(cardView, true, () -> this.pileCenter(this.drawPileBtn), () -> this.handTargetCenter(cardView), Math.min(n++, 4) * 12));
                this.animating = true;
                continue block3;
            }
        }
        this.discardStyleNext = false;
        if (bl2) {
            this.hand.clearSelection();
            this.pickOrder.clear();
        }
        this.hand.repaint();
        this.slots.setHero(this.hero);
        this.equips.setHero(this.hero);
        this.skillPanel.refresh();
        this.refreshPiles();
        this.repaint();
    }

    private void spawnLeaveAnim(List<CardView> list, boolean bl, boolean bl2) {
        for (int i = 0; i < list.size(); ++i) {
            Point point;
            CardView cardView = list.get(i);
            Rectangle rectangle = SwingUtilities.convertRectangle(this.hand, cardView.getBounds(), this);
            float f = rectangle.x;
            float f2 = rectangle.y;
            if (bl) {
                if (bl2) {
                    Card card = cardView.card();
                    HitFeedback.arm(this, card, bl);
                    this.fx.add(new DiscardFx(CardSprite.make(card, cardView.badgeText(), 0.45f), f, f2, 420.0, "销毁"));
                    continue;
                }
                point = new Point(rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 2);
                this.fx.add(new PileTransferFx(cardView, false, () -> point, () -> this.pileCenter(this.discardPileBtn), Math.min(i, 4) * 12));
                continue;
            }
            Card played = cardView.card();
            HitFeedback.arm(this, played, bl);
            boolean bl3 = (played).targetsFoe();
            ActorPanel actorPanel = bl3 ? this.enemyCard : this.heroCard;
            Rectangle rectangle2 = this.rectInPanel(actorPanel);
            int[] nArray = this.playZoneCenter();
            float f3 = (float)nArray[0] - 74.0f;
            float f4 = (float)nArray[1] - 122.0f;
            this.fx.add(new FlyCardFx(CardSprite.make(played, null, 0.0f), f, f2, f3, f4, 260.0, 96.0, bl3 ? 14.0 : -14.0, 0.62));
            if (rectangle2.width <= 0) continue;
            this.fx.add(new ImpactFx(rectangle2.x, rectangle2.y, rectangle2.width, rectangle2.height, Theme.typeColor((played).type), 190.0, 300.0, bl3));
            this.scheduleShake(190.0, bl3 ? 7.0 : 4.0);
        }
        this.animating = true;
        this.repaint();
    }

    private void scheduleShake(double d, double d2) {
        d2 = HitFeedback.schedule(this, d, d2);
        this.shakeAtMs = this.animMs + d;
        this.pendingShake = Math.max(this.pendingShake, d2);
    }

    private int[] playZoneCenter() {
        Rectangle rectangle = this.rectInPanel(this.enemyCard);
        Rectangle rectangle2 = this.rectInPanel(this.heroCard);
        if (rectangle.width <= 0 || rectangle2.width <= 0) {
            return new int[]{this.getWidth() / 2, (int)((double)this.getHeight() * 0.42)};
        }
        int n = (rectangle.x + rectangle2.x + rectangle2.width) / 2;
        int n2 = (rectangle.y + rectangle.height + rectangle2.y) / 2;
        return new int[]{n, Math.max(80, n2 - 10)};
    }

    private Rectangle rectInPanel(JComponent jComponent) {
        if (jComponent == null || jComponent.getParent() == null) {
            return new Rectangle();
        }
        return SwingUtilities.convertRectangle(jComponent.getParent(), jComponent.getBounds(), this);
    }

    private Point pileCenter(PileButton pileButton) {
        Rectangle rectangle = this.rectInPanel(pileButton);
        if (rectangle.width <= 0 || rectangle.height <= 0) {
            return new Point(pileButton == this.drawPileBtn ? 62 : 175, Math.max(80, this.getHeight() - 42));
        }
        return new Point(rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 2);
    }

    private Point handTargetCenter(CardView cardView) {
        Rectangle rectangle = SwingUtilities.convertRectangle(this.hand, cardView.targetBounds(), this);
        return new Point(rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 2);
    }

    Point drawOriginForTest() {
        return this.pileCenter(this.drawPileBtn);
    }

    Point discardTargetForTest() {
        return this.pileCenter(this.discardPileBtn);
    }

    void skillAnim(String string, String string2) {
        boolean bl = this.hero != null && this.hero.name.equals(string2);
        Rectangle rectangle = this.skillPanelRectInPanel();
        if (bl && rectangle.width > 0) {
            this.fx.add(new HaloFx(rectangle.x, rectangle.y, rectangle.width, rectangle.height, Theme.GOLD, 420.0));
        }
        ActorPanel actorPanel = this.hero != null && string2 != null && this.hero.name.equals(string2) ? this.heroCard : this.enemyCard;
        Rectangle rectangle2 = this.rectInPanel(actorPanel);
        if (rectangle2.width > 0) {
            this.fx.add(new HaloFx(rectangle2.x, rectangle2.y, rectangle2.width, rectangle2.height, Theme.GOLD, 620.0));
        }
        this.banner(string);
        this.bannerCaster = string2 == null ? "" : string2;
        this.bannerHero = bl;
        Sound.skill(string2, bl);
        this.repaint();
    }

    void enemySkillAnim(String string) {
        if (this.enemy != null && string.contains(this.enemy.name)) {
            this.skillHalo(false);
        }
    }

    void skillHalo(boolean bl) {
        if (!bl && this.enemy != null && this.enemy.skill != null) {
            this.skillAnim(this.enemy.skill.name, this.enemy.name);
            return;
        }
        ActorPanel actorPanel = bl ? this.heroCard : this.enemyCard;
        Rectangle rectangle = this.rectInPanel(actorPanel);
        if (rectangle.width > 0) {
            this.fx.add(new HaloFx(rectangle.x, rectangle.y, rectangle.width, rectangle.height, Theme.GOLD, 520.0));
            this.repaint();
        }
    }

    int fxCount() {
        return this.fx.size();
    }

    String fxKinds() {
        return this.fx.kinds();
    }

    boolean animatingNow() {
        return this.animating;
    }

    boolean handSettled() {
        return this.hand.settled();
    }

    int[] flyCenterForTest() {
        return this.fx.firstFlyCenter();
    }

    Rectangle skillBtnRectForTest() {
        return this.skillPanelRectInPanel();
    }

    Rectangle skillPanelRectInPanel() {
        Rectangle rectangle = this.skillPanel.activeRowRect();
        if (rectangle.width <= 0) {
            return new Rectangle();
        }
        return SwingUtilities.convertRectangle(this.skillPanel, rectangle, this);
    }

    SkillPanel skillPanelForTest() {
        return this.skillPanel;
    }

    Rectangle endTurnBtnRectForTest() {
        return this.rectInPanel(this.endTurnBtn);
    }

    TextLabel promptLabelForTest() {
        return this.promptLabel;
    }

    double shakeAmpForTest() {
        return this.shakeAmp;
    }

    void syncHeroHpForTest() {
        this.lastHeroHp = this.hero == null ? -1 : this.hero.hp;
    }

    void clearShakeForTest() {
        this.shakeAmp = 0.0;
        this.pendingShake = 0.0;
        this.shakeAtMs = 0.0;
    }

    boolean bannerActive() {
        return this.bannerLife > 0.0 && !this.bannerText.isEmpty();
    }

    void awaitAnim() {
        int n = this.animWaitMs;
        if (n <= 0) {
            return;
        }
        long l = System.currentTimeMillis() + (long)n;
        while (this.animating && System.currentTimeMillis() < l) {
            try {
                Thread.sleep(6L);
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    void setAnimWaitMs(int n) {
        this.animWaitMs = n;
    }

    private void setPrompt(String text) {
        basePrompt=text;
        hintUntil=0;
        promptLabel.setText(text);
    }

    void hint(String string) {
        this.promptLabel.setText(string);
        this.hintUntil = System.currentTimeMillis() + 1800L;
    }

    void banner(String string) {
        this.bannerText = string;
        this.bannerCaster = "";
        this.bannerLife = 1.0;
        this.repaintBannerBand();
    }

    private void repaintBannerBand() {
        int n = this.playZoneCenter()[1];
        this.repaint(0, n - 270, this.getWidth(), 390);
    }

    private void paintBanner(Graphics2D graphics2D) {
        if (this.suppressBanner || this.bannerLife <= 0.0 || this.bannerText.isEmpty()) {
            return;
        }
        int[] nArray = this.playZoneCenter();
        int n = nArray[0];
        int n2 = nArray[1];
        double d = 1.0 - this.bannerLife;
        double d2 = Math.min(1.0, d / 0.22);
        double d3 = Ease.out(d2);
        int n3 = (int)(255.0 * Math.min(1.0, d2 * 1.4) * Math.min(1.0, this.bannerLife * 1.6));
        if (n3 <= 0) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        Font font = Theme.bold(this.bannerCaster.isEmpty() ? 40 : 52);
        graphics2D2.setFont(font);
        FontMetrics fontMetrics = graphics2D2.getFontMetrics();
        int n4 = fontMetrics.stringWidth(this.bannerText);
        double d4 = 0.86 + 0.14 * d3;
        graphics2D2.translate((double)n, (double)(n2 - 10) - 70.0 * (1.0 - d3));
        graphics2D2.scale(d4, d4);
        if (!this.bannerCaster.isEmpty()) {
            Graphics2D graphics2D3 = (Graphics2D)graphics2D2.create();
            graphics2D3.setComposite(AlphaComposite.getInstance(3, (float)n3 / 255.0f * 0.82f));
            BattlePortraitArt.paintGhost(graphics2D3, this.bannerCaster, this.bannerHero, -n4 / 2 - 224, -146, 204);
            graphics2D3.dispose();
            Theme.text(graphics2D2, this.bannerCaster, -n4 / 2, -fontMetrics.getAscent() - 24, Theme.plain(18), Theme.alpha(Theme.TEXT_DIM, n3));
        }
        graphics2D2.setFont(font);
        graphics2D2.setColor(new Color(0, 0, 0, (int)((double)n3 * 0.5)));
        graphics2D2.fillRoundRect(-n4 / 2 - 28, -fontMetrics.getAscent() - 8, n4 + 56, fontMetrics.getHeight() + 16, 18, 18);
        graphics2D2.setColor(new Color(255, 255, 255, n3));
        graphics2D2.drawString(this.bannerText, -n4 / 2, 0);
        graphics2D2.dispose();
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        HitFeedback.translate(this, graphics2D);
        Theme.aa(graphics2D);
        if (this.shakeAmp > 0.25) {
            double d = (double)System.nanoTime() * 1.0E-6;
            graphics2D.translate(Math.sin(d * 0.85) * this.shakeAmp, Math.cos(d * 1.35) * this.shakeAmp * 0.65);
        }
        PixelBattleArt.paint(this, graphics2D);
        super.paintChildren(graphics2D);
        this.paintFocusedCard(graphics2D);
        if (!this.suppressFx && !this.fx.isEmpty()) {
            this.fx.paint(graphics2D);
        }
        this.paintBanner(graphics2D);
        HitFeedback.paint(this, graphics2D);
        graphics2D.dispose();
    }

    private void paintFocusedCard(Graphics2D graphics2D) {
        CardView cardView = this.hand.hoveredCard();
        if (cardView != null) {
            this.focusCard = cardView;
        }
        if (this.focusCard == null || !this.hand.views().contains(this.focusCard) || this.focusCard.inTransit()) {
            this.focusCard = null;
            return;
        }
        double d = this.focusCard.focusAmount();
        if (d < 0.01) {
            this.focusCard = null;
            return;
        }
        Rectangle rectangle = this.rectInPanel(this.focusCard);
        int n = (int)Math.round(148.0 * (1.0 + 0.32 * d));
        int n2 = (int)Math.round(200.0 * (1.0 + 0.32 * d));
        int n3 = Math.max(8, Math.min(this.getWidth() - n - 8, rectangle.x + (148 - n) / 2));
        int n4 = Math.max(8, rectangle.y + 244 - 12 - (int)(30.0 * d) - n2);
        // Keep both the health readout and the slot counter visible at the minimum window size.
        for(JComponent hud : new JComponent[]{heroCard,slots}) {
            Rectangle area=rectInPanel(hud);
            if (area.x<n3+n && area.x+area.width>n3 && area.y+area.height>n4)
                n4=Math.max(n4,area.y+area.height+2);
        }
        n4=Math.min(n4,rectInPanel(promptPanel).y-n2-4);
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setComposite(AlphaComposite.getInstance(3, (float)d));
        Theme.glow(graphics2D2, n3, n4, n, n2, 8, Theme.alpha(Theme.GOLD, 140), 12);
        this.focusCard.paintCard(graphics2D2, n3, n4, n, n2);
        graphics2D2.dispose();
    }

    void suppressFxForTest(boolean bl) {
        this.suppressFx = bl;
    }

    void tick(double d) {
        d = HitFeedback.tick(this, d);
        this.animMs += d * 33.0;
        // Intent is stable while waiting for input. Refresh on mode changes and during resolution.
        if (this.mode==Mode.IDLE && ticks%4==0) this.refreshIntent();
        this.refreshPreview();
        if (this.hero != null) {
            if (this.lastHeroHp >= 0 && this.hero.hp < this.lastHeroHp) {
                this.spawnIncomingHitFx(this.lastHeroHp - this.hero.hp);
            }
            this.lastHeroHp = this.hero.hp;
        }
        if (this.hero != null) {
            this.hero.syncPassiveState();
            for (PassiveProc passiveProc : this.hero.drainPassiveProcs()) {
                Rectangle rectangle = this.skillPanel.passiveRowRect(passiveProc.skill);
                if (rectangle.width > 0) {
                    rectangle = SwingUtilities.convertRectangle(this.skillPanel, rectangle, this);
                }
                this.fx.addPassive(new PassivePulseFx(passiveProc, this.rectInPanel(this.heroCard), rectangle, this.hero.name, this.getWidth()));
            }
        }
        boolean bl = this.enemyCard.tick(d);
        boolean bl2 = this.heroCard.tick(d);
        boolean bl3 = bl || bl2;
        boolean bl4 = this.fx.tick(d);
        boolean bl5 = this.hand.tickFx(d);
        this.animating = this.fx.hasBlockingFx() || bl5;
        boolean bl6 = bl3 = bl3 || bl4 || bl5;
        if (this.bannerLife > 0.0) {
            this.bannerLife = Math.max(0.0, this.bannerLife - 0.022 * d);
            this.repaintBannerBand();
            bl3 = true;
        }
        if (this.hintUntil > 0L && System.currentTimeMillis() > this.hintUntil) {
            this.hintUntil = 0L;
            previewed=null;
            this.promptLabel.setText(basePrompt);
            bl3 = true;
        }
        if (this.battle != null && this.hero != null && (this.mode == Mode.IDLE || this.mode == Mode.PLAY)) {
            this.slots.setHero(this.hero);
            this.equips.setHero(this.hero);
        }
        if (this.shakeAtMs > 0.0 && this.animMs >= this.shakeAtMs) {
            this.shakeAmp = Math.max(this.shakeAmp, this.pendingShake);
            this.pendingShake = 0.0;
            this.shakeAtMs = 0.0;
            bl3 = true;
        }
        if (this.shakeAmp > 0.25) {
            this.shakeAmp *= Math.pow(0.8, d);
            if (this.shakeAmp < 0.3) {
                this.shakeAmp = 0.0;
            }
            bl3 = true;
        }
        if (bl3) {
            this.repaint();
        }
        ++this.ticks;
    }

    long ticksForTest() {
        return this.ticks;
    }

    private void showHelp() {
        String string = this.helpText();
        if (string == null) {
            return;
        }
        JOptionPane.showMessageDialog(this, string, "规则速查", 1);
    }

    String helpText() {
        if (this.hero == null) {
            return null;
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("角色特性：").append(this.hero.passiveText()).append('\n');
        if (this.hero.hasActiveSkill()) {
            stringBuilder.append("主动技能【").append(this.hero.skillName()).append("】：").append(this.hero.skillHint()).append('\n');
        }
        stringBuilder.append("槽位上限：攻击 ").append(hero.effectiveAttackCap()).append("，功能 ").append(hero.effectiveFunctionCap()).append("。额外消耗与免槽效果见卡牌提示。\n");
        stringBuilder.append("回合结束通常保留至多 ").append(PlayAdvice.keep(hero)).append(" 张手牌。").append(PlayAdvice.endHint(hero)).append("。\n");
        stringBuilder.append("右键查看卡牌，数字 1–9 出牌或选择弃牌，Enter 确认，Esc 取消技能选牌。\n");
        stringBuilder.append("D 查看牌库，Q / W / R / T 使用对应药水，E 结束回合。\n");
        stringBuilder.append(RuleGuide.statuses()).append('\n');
        stringBuilder.append("装备：武器、盔甲各1格；不占出牌槽，替换时销毁原装备，下场战斗清零。临时生成或复制的牌仅本场有效。");
        return stringBuilder.toString();
    }

    static enum Mode {
        IDLE,
        PLAY,
        DISCARD,
        NUMBER,
        CHOICE;

    }

    static interface Controller {
        public void onPlayCard(int var1);

        public void onEndTurn();

        public void onUseSkill();

        public void onUsePotion(int var1);
    }
}

