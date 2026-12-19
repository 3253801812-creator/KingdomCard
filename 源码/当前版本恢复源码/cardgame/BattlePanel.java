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
    private final FancyButton menuBtn = new FancyButton("\u83dc\u5355", FancyButton.Kind.GHOST);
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
    private final FancyButton endTurnBtn = new FancyButton("\u7ed3\u675f\u56de\u5408", FancyButton.Kind.PRIMARY);
    private final FancyButton confirmBtn = new FancyButton("\u786e\u8ba4", FancyButton.Kind.PRIMARY);
    private final FancyButton cancelSkillBtn = new FancyButton("\u53d6\u6d88\u6280\u80fd", FancyButton.Kind.GHOST);
    private boolean skillPending;
    private boolean skillCancelRequested;
    private boolean quickSkillDiscard;
    private boolean quickChoice;
    private final FancyButton autoBtn = new FancyButton("\u81ea\u52a8\u9009\u62e9", FancyButton.Kind.GHOST);
    private final FancyButton minusBtn = new FancyButton("\u2212", FancyButton.Kind.GHOST);
    private final FancyButton plusBtn = new FancyButton("+", FancyButton.Kind.GHOST);
    private final PileButton drawPileBtn = new PileButton("\u62bd\u724c\u5806", Theme.PLAYER, "\u70b9\u51fb\u67e5\u770b\u8fd8\u53ef\u4ee5\u62bd\u5230\u7684\u724c");
    private final PileButton discardPileBtn = new PileButton("\u5f03\u724c\u5806", Theme.ENEMY, "\u70b9\u51fb\u67e5\u770b\u672c\u573a\u6218\u6597\u4e2d\u5df2\u7ecf\u5f03\u6389\u7684\u724c");
    private final PileButton deckBtn = new PileButton("\u724c\u5e93", Theme.GOLD, "\u70b9\u51fb\u67e5\u770b\u672c\u5c40\u5b8c\u6574\u724c\u7ec4");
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
    private long hintUntil;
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
        FancyButton fancyButton = new FancyButton("\u89d2\u8272\u7279\u6027", FancyButton.Kind.GHOST);
        fancyButton.onClick(this::showHelp);
        FancyButton fancyButton2 = new FancyButton("\u9057\u7269", FancyButton.Kind.GHOST);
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
            jComponent = new FancyButton("\u7a7a", FancyButton.Kind.GHOST);
            jComponent.setPreferredSize(new Dimension(118, 36));
            jComponent.setFont(Theme.plain(12));
            ((FancyButton)jComponent).setEnabled(false);
            ((FancyButton)jComponent).onClick(() -> {
                if (this.controller != null) {
                    this.controller.onUsePotion(n2);
                }
            });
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
                n3 = 476;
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
        this.drawPileBtn.onClick(this::openPiles);
        this.discardPileBtn.onClick(this::openPiles);
        this.deckBtn.onClick(this::openPiles);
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
        this.endTurnBtn.onClick(() -> {
            if (this.mode == Mode.PLAY) {
                this.setMode(Mode.IDLE, "\u7ed3\u7b97\u4e2d\u2026");
                if (this.controller != null) {
                    this.controller.onEndTurn();
                }
            }
        });
        this.skillPanel.setListener(() -> {
            if (this.skillPending) {
                this.cancelSkillSelection();
                return;
            }
            if (this.mode == Mode.PLAY && this.hero != null && this.hero.canUseSkill() && this.hero.skillBlockedReason() == null && this.controller != null) {
                if (robotDebug) {
                    System.out.println("      [skill] \u9762\u677f\u88ab\u70b9\u51fb \u2192 onUseSkill");
                }
                this.skillPending = true;
                this.skillCancelRequested = false;
                this.skillPanel.setSelectingSkill(true);
                this.setMode(Mode.IDLE, "\u9009\u62e9\u6280\u80fd\u6750\u6599\u2026\u518d\u6b21\u70b9\u51fb\u6280\u80fd\u53ef\u53d6\u6d88");
                this.controller.onUseSkill();
            } else if (robotDebug) {
                System.out.println("      [skill] \u9762\u677f\u88ab\u70b9\u51fb\u4f46\u88ab\u62e6\u4e0b\uff1amode=" + String.valueOf((Object)this.mode) + " canUse=" + (this.hero != null && this.hero.canUseSkill()) + " blocked=" + (this.hero == null ? "-" : this.hero.skillBlockedReason()));
            }
        });
        this.endTurnBtn.setPreferredSize(new Dimension(178, 50));
        this.confirmBtn.onClick(this::confirmPrompt);
        this.cancelSkillBtn.onClick(this::cancelSkillSelection);
        this.autoBtn.onClick(() -> {
            if (this.mode == Mode.DISCARD && this.discardDone != null) {
                List<Integer> list = this.discardSameRarity ? HighPriest.sealPair(this.hero) : (this.discardDistinct ? AiBrain.pickWorstDistinct(this.hero, this.needCount) : AiBrain.pickWorst(this.hero, this.needCount));
                Consumer<List<Integer>> consumer = this.discardDone;
                this.setMode(Mode.IDLE, "\uff08\u81ea\u52a8\u9009\u62e9\uff09");
                consumer.accept(list);
            }
        });
        this.minusBtn.onClick(() -> {
            this.numberValue = Math.max(this.numberMin, this.numberValue - 1);
            this.numberLabel.setText(this.numberValue + " \u5f20");
        });
        this.plusBtn.onClick(() -> {
            this.numberValue = Math.min(this.numberMax, this.numberValue + 1);
            this.numberLabel.setText(this.numberValue + " \u5f20");
        });
        this.setMode(Mode.IDLE, "\u51c6\u5907\u4e2d\u2026");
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
            System.out.println("      [robot] \u5361\u5728\u6a21\u5f0f " + String.valueOf((Object)this.mode) + " hero.canUseSkill=" + (this.hero != null && this.hero.canUseSkill()) + " activeUsable=" + this.skillPanel.activeUsable() + " \u624b\u724c=" + (this.hero == null ? -1 : this.hero.hand.size()));
        }
        return false;
    }

    boolean robotUseSkill() {
        Rectangle rectangle = this.skillPanel.activeRowRect();
        if (robotDebug) {
            System.out.println("      [skill] \u673a\u5668\u4eba\u70b9\u6280\u80fd\u9762\u677f\uff1arect=" + String.valueOf(rectangle) + " activeUsable=" + this.skillPanel.activeUsable());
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
        this.enemyCard.setSubtitle((String)(enemy.skill == null ? "" : "\u4e13\u5c5e\uff1a" + enemy.skill.name));
        this.refreshIntent();
        this.lastHeroHp = hero.hp;
        this.heroCard.setSubtitle(hero.skillNamesText());
        this.slots.setHero(hero);
        this.equips.setHero(hero);
        this.skillPanel.setHero(hero);
        if (n2 == 12) {
            this.stageLabel.setText("\u7b2c 1 \u5c42 \u00b7 \u8282\u70b9 " + n + " / " + n2 + "   " + enemy.name);
        } else {
            this.stageLabel.setText("\u7b2c " + n + " / " + n2 + " \u5173   " + enemy.name);
        }
        this.turnLabel.setText("\u6218\u6597\u5f00\u59cb \u00b7 \u4f60\u7684\u751f\u547d " + hero.hp + "/" + hero.maxHp);
        this.refreshHand(false);
        this.refreshPotions();
        this.logPanel.clear();
        this.banner("\u6218\u6597\u5f00\u59cb");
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
        if (cardView == null) {
            this.enemyCard.setPreview("", null);
            this.heroCard.setPreview("", null);
            return;
        }
        Card card = cardView.card();
        boolean bl = card.targetsFoe();
        ActorPanel actorPanel = bl ? this.enemyCard : this.heroCard;
        ActorPanel actorPanel2 = bl ? this.heroCard : this.enemyCard;
        actorPanel2.setPreview("", null);
        actorPanel.setPreview(this.previewText(card), this.previewColor(card));
    }

    private Color previewColor(Card card) {
        if (!this.hero.canPlay(card)) {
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
            stringBuilder.append("\uff0c");
        }
    }

    private String previewText(Card card) {
        int n;
        int n2;
        Hero hero = this.hero;
        Enemy enemy = this.enemy;
        if (MythicRules.text(card.id) != null || "082".equals(card.id) || card.equip != EquipKind.NONE || !card.spawnId.isEmpty() || card.regen > 0 || card.skipDraw || card.endDiscard > 0 || card.rampStep > 0 || card.hits > 1 || card.dmgIfFoeUnblocked > 0 || card.dmgIfNoAttackInHand > 0 || card.nextHitBecomesHeal || card.tripleFoeDebuffs || card.slotBoostThisTurn || card.swapPiles || card.lockPlayThisTurn || card.skipDiscardThisTurn || card.special == Special.SLOT_STRIKE || card.stripBlock > 0) {
            Object object = card.faceText();
            if (hero.nextAttackPotionBonus > 0 && card.type == CardType.ATTACK && (card.damage > 0 || card.special == Special.SLOT_STRIKE || "082".equals(card.id))) {
                object = (String)object + "\uff1b\u84c4\u529b\uff1a\u9996\u6bb5\u57fa\u7840\u4f24\u5bb3+" + hero.nextAttackPotionBonus;
            }
            if (card.special == Special.SLOT_STRIKE) {
                object = "\u5f53\u524d\u57fa\u7840\u4f24\u5bb3\uff1a" + 3 * Math.max(1, hero.effectiveAttackCap() - hero.playedAttacks) + "\u70b9";
            }
            if ("051".equals(card.id)) {
                object = "\u5f53\u524d\u751f\u547d\u5dee\u4f24\u5bb3\uff1a" + Math.min(25, Math.abs(hero.hp - enemy.hp));
            }
            if ("053".equals(card.id)) {
                object = "\u6d88\u8017" + Math.max(0, hero.effectiveAttackCap() - hero.playedAttacks) + "\u4e2a\u653b\u51fb\u69fd\uff0c\u57fa\u7840\u4f24\u5bb3" + 9 * Math.max(0, hero.effectiveAttackCap() - hero.playedAttacks);
            }
            if ("054".equals(card.id)) {
                Object object2 = object = hero.sevenUsed ? "\u5df2\u4f7f\u7528\u8fc7\u4e03\u661f\u5251\u6cd5\uff1a1\u653b\u51fb\u69fd\uff0c" + card.damage + "\u70b9\u4f24\u5bb3" : "\u672c\u573a\u9996\u6b21\u4e03\u661f\u5251\u6cd5\uff1a2\u653b\u51fb\u69fd\uff0c" + card.damage + "\u70b9\u4f24\u5bb3\u30017\u5c42\u4e2d\u6bd2\u30017\u5c42\u865a\u5f31";
            }
            if (!hero.canPlay(card)) {
                object = ("052".equals(card.id) && hero.equipWeapon == null ? "\u9700\u8981\u88c5\u5907\u6b66\u5668" : "\u5f53\u524d\u65e0\u6cd5\u4f7f\u7528") + " | " + (String)object;
            }
            return (String)object + " \u00b7 " + ("053".equals(card.id) ? "\u6d88\u8017\u5168\u90e8\u5269\u4f59\u653b\u51fb\u69fd" : (card.slotFree || hero.freePlayThisTurn || card.type == CardType.ATTACK && hero.hasEquipEffect(EquipEffect.HERMES_FEATHER) ? "\u4e0d\u5360\u69fd" : (card.type == CardType.ATTACK ? "\u5360\u653b\u51fb\u69fd" : "\u5360\u529f\u80fd\u69fd")));
        }
        if (PublicExpansion.text(card) != null || card.nextUseDamageBonus > 0) {
            return card.faceText() + (hero.canPlay(card) ? "" : " \u5f53\u524d\u65e0\u6cd5\u4f7f\u7528\uff08\u69fd\u4f4d\u4e0d\u8db3\u6216\u4e0d\u80fd\u884c\u52a8\uff09\u3002");
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (!hero.canPlay(card)) {
            stringBuilder.append("\u7f3a\u69fd | ");
        }
        if (card.damage > 0) {
            n2 = card.damage;
            if ("051".equals(card.id)) {
                n2 = Math.min(25, Math.abs(hero.hp - enemy.hp));
            }
            if ("053".equals(card.id)) {
                n2 = 9 * Math.max(0, hero.effectiveAttackCap() - hero.playedAttacks);
            }
            if (card.special == Special.CRUSH) {
                n2 = card.damage * hero.hand.size();
            }
            if (card.type == CardType.ATTACK) {
                n2 += hero.nextAttackPotionBonus + card.nextUseDamageBonus;
            }
            if (hero.doubleNextAttack) {
                n2 *= 2;
            }
            double d = hero.damagePower(n2, card.type == CardType.ATTACK);
            Hit hit = card.type == CardType.ATTACK ? enemy.previewAttack(d) : enemy.previewEffectDamage(d);
            stringBuilder.append("\u2694 \u9884\u8ba1 -").append(hit.dealt);
            if (hit.blocked > 0) {
                stringBuilder.append("\uff08\u6321 ").append(hit.blocked).append("\uff09");
            }
            stringBuilder.append("\uff08").append(enemy.hp).append("\u2192").append(Math.max(0, enemy.hp - hit.dealt)).append("\uff09");
            if (card.special == Special.CRUSH) {
                stringBuilder.append("\u00d7").append(hero.hand.size()).append("\u624b\u724c");
            }
        }
        if (card.poison > 0) {
            n2 = card.poison;
            int n3 = enemy.statusOf(StatusType.POISON);
            n = Math.min(enemy.statusLimit(StatusType.POISON), n3 + n2);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("\u2620 \u4e2d\u6bd2 ").append(n3).append("\u2192").append(n);
            if (n >= enemy.statusLimit()) {
                stringBuilder.append("\uff08\u6ee1\uff09");
            }
        }
        if (card.weaken > 0) {
            n2 = card.weaken;
            int n4 = enemy.statusOf(StatusType.WEAKEN);
            n = Math.min(enemy.statusLimit(StatusType.WEAKEN), n4 + n2);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("\u25bc \u865a\u5f31 ").append(n4).append("\u2192").append(n);
            if (n >= enemy.statusLimit(StatusType.WEAKEN)) {
                stringBuilder.append("\uff08\u6ee1\uff09");
            }
        }
        if (card.draw > 0) {
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("\uff0b \u62bd ").append(card.draw).append("\uff08\u624b\u724c ").append(hero.hand.size()).append("\u2192").append(hero.hand.size() + card.draw).append("\uff09");
        }
        if (card.block > 0) {
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("\u25c6 \u683c\u6321 ").append(hero.blockPoints).append("\u2192").append(hero.blockPoints + card.block);
        }
        if (card.heal > 0 && !card.cleanse) {
            n2 = card.heal;
            int n5 = Math.min(hero.maxHp, hero.hp + n2);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("\u271a \u56de\u590d ").append(n5 - hero.hp).append("\uff08").append(hero.hp).append("\u2192").append(n5).append("\uff09");
        }
        if (card.cleanse) {
            n2 = this.negativeTypeCount(hero);
            int n6 = card.heal + 2 * n2;
            n = Math.min(hero.maxHp, hero.hp + n6);
            BattlePanel.sepPreview(stringBuilder);
            stringBuilder.append("\u271a \u6e05 ").append(n2).append(" \u79cd\uff0c\u56de ").append(n - hero.hp);
        }
        switch (card.special) {
            case FEINT: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("\u4e0b\u4e00\u5f20\u4f24\u5bb3\u724c\u4f24\u5bb3\u00d72");
                break;
            }
            case DISASTER: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("\u53cc\u65b9\u6240\u6709\u8d1f\u9762\u72b6\u6001\u5c42\u6570\u00d72");
                break;
            }
            case MAGNET: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append((String)(hero.lastPlayed == null ? "\u78c1\u94c1\uff1a\u65e0\u4e0a\u4e00\u5f20\u724c" : (hero.lastPlayed.special == Special.MAGNET || hero.lastPlayed.destroysOnUse() ? "\u78c1\u94c1\uff1a\u4e0d\u80fd\u590d\u5236\u78c1\u94c1\u6216\u7528\u540e\u9500\u6bc1\u7684\u724c" : "\u83b7\u5f97\u4e0a\u4e00\u5f20\u300c" + hero.lastPlayed.name + "\u300d\u7684\u4e34\u65f6\u590d\u5236\uff08\u4ec5\u672c\u573a\uff09")));
                break;
            }
            case BLOCK_ALL: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("\u5b8c\u5168\u683c\u6321 1 \u6b21");
                break;
            }
            case HEAL_FULL: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("\u56de\u6ee1\u8840\uff08+").append(hero.maxHp - hero.hp).append("\uff09");
                break;
            }
            case DEATHWARD: {
                BattlePanel.sepPreview(stringBuilder);
                stringBuilder.append("\u6b7b\u4ea1\u65f6\u7559 10 \u8840");
                break;
            }
        }
        if (stringBuilder.length() == 0) {
            stringBuilder.append("\u65e0\u989d\u5916\u6548\u679c");
        }
        stringBuilder.append(" \u00b7 ").append((String)(card.type == CardType.EQUIPMENT ? "\u4e0d\u5360\u51fa\u724c\u69fd\u4f4d \u00b7 \u88c5\u5907\u5230" + card.equip.cn + "\u683c" : (card.slotFree ? "\u4e0d\u5360\u69fd" : (card.type == CardType.ATTACK ? "\u5360\u653b\u51fb\u69fd" : "\u5360\u529f\u80fd\u69fd"))));
        return stringBuilder.toString();
    }

    void setTurnText(String string) {
        this.turnLabel.setText(string);
    }

    String turnText(Hero hero) {
        if (hero.starterDeckMode()) {
            return "\u4f60\u7684\u56de\u5408 \u00b7 \u624b\u724c " + hero.hand.size() + " \u5f20 \u00b7 \u51fa\u724c " + hero.playedTotal + " \u5f20\uff08\u56de\u5408\u7ed3\u675f\u5f03\u6574\u624b\u724c\uff09";
        }
        return "\u4f60\u7684\u56de\u5408 \u00b7 \u624b\u724c " + hero.hand.size() + " \u5f20 \u00b7 \u51fa\u724c " + hero.playedTotal + " \u5f20\uff08\u56de\u5408\u7ed3\u675f\u9700\u5f03 " + Math.max(0, hero.hand.size() - hero.handLimit()) + " \u5f20\uff09";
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
        this.menuBtn.setEnabled(mode == Mode.PLAY || mode == Mode.DISCARD || mode == Mode.NUMBER || mode == Mode.CHOICE);
        if (robotDebug) {
            System.out.println("      [mode] -> " + String.valueOf((Object)mode) + " : " + string);
        }
        this.promptLabel.setText(string);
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
        this.refreshPiles();
        this.refreshPotions();
        this.repaint();
    }

    void enterPlayMode() {
        this.refreshHand(true);
        this.setMode(Mode.PLAY, "");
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

    private void openPiles() {
        if (this.hero != null && this.hero.starterDeckMode()) {
            CardDialog.showPiles(this, this.hero);
        }
    }

    int potionButtonCountForTest() {
        return this.potionBtns.size();
    }

    void setGold(int n) {
        this.goldLabel.setText("\u91d1\u5e01 " + n);
        this.goldLabel.setVisible(true);
    }

    void setGoldVisible(boolean bl) {
        this.goldLabel.setVisible(bl);
    }

    private void installHotkeys() {
        this.bindKey(27, "battle-menu", this::openBattleMenu);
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
                    CardDialog.showPiles(BattlePanel.this, BattlePanel.this.hero);
                }
            }
        });
    }

    private void bindKey(int n, String string, final Runnable runnable) {
        this.getInputMap(2).put(KeyStroke.getKeyStroke(n, 0), string);
        this.getActionMap().put(string, new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                runnable.run();
            }
        });
    }

    private void hotkeyCard(int n) {
        if (this.mode != Mode.PLAY) {
            return;
        }
        List<CardView> list = this.hand.views();
        if (n >= 0 && n < list.size()) {
            this.onCardClicked(list.get(n));
        }
    }

    private void hotkeyEndTurn() {
        if (this.mode == Mode.PLAY && this.controller != null) {
            this.controller.onEndTurn();
        }
    }

    private void hotkeyPotion(int n) {
        if (this.mode == Mode.PLAY && this.controller != null) {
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
                fancyButton.setLabel("\u7a7a");
                fancyButton.setToolTipText("\u7a7a\u836f\u6c34\u69fd");
                fancyButton.setEnabled(false);
                continue;
            }
            fancyButton.setImage(PotionArt.image(potion, 30));
            fancyButton.setLabel(potion.name);
            fancyButton.setToolTipText(potion.desc);
            fancyButton.setEnabled(this.mode == Mode.PLAY);
        }
    }

    private void showRelics() {
        if (this.hero == null || this.hero.relics().isEmpty()) {
            JOptionPane.showMessageDialog(this, "\u672c\u5c40\u8fd8\u6ca1\u6709\u83b7\u5f97\u9057\u7269\u3002", "\u9057\u7269", 1);
            return;
        }
        RelicDialog.showOwned(this, this.hero.relics());
    }

    void enterWaitingMode(String string) {
        this.setMode(Mode.IDLE, string + " \u884c\u52a8\u4e2d\u2026");
        this.refreshHand(false);
    }

    void enterDiscardMode(int n, String string, boolean bl, Consumer<List<Integer>> consumer) {
        boolean bl2;
        boolean bl3 = bl2 = string != null && (string.startsWith("\u3010\u795e\u5370\u3011") || string.startsWith("\u3010\u8d22\u4ee4\u3011") || string.startsWith("\u3010\u7a81\u56f4\u3011") || string.startsWith("\u3010\u5de7\u53d8\u3011"));
        if (bl2 && this.skillCancelRequested) {
            this.skillCancelRequested = false;
            this.skillPending = false;
            this.skillPanel.setSelectingSkill(false);
            consumer.accept(new ArrayList());
            return;
        }
        this.skillPending = bl2;
        this.quickSkillDiscard = bl2 && n == 1 && string.startsWith("\u3010\u5de7\u53d8\u3011");
        this.skillPanel.setSelectingSkill(bl2);
        this.cancelSkillBtn.setLabel(this.quickSkillDiscard ? "\u4e0d\u53d1\u52a8\uff08\u9636\u6bb5\u7167\u5e38\uff09" : "\u53d6\u6d88\u6280\u80fd");
        this.needCount = n;
        this.discardDone = consumer;
        this.discardDistinct = bl;
        this.discardSameRarity = string != null && string.startsWith("\u3010\u795e\u5370\u3011");
        this.pickOrder.clear();
        this.hand.clearSelection();
        this.refreshHand(false);
        this.discardStyleNext = true;
        this.setMode(Mode.DISCARD, "\u3010" + string + "\u3011\u8bf7\u70b9\u9009 " + n + (this.discardSameRarity ? " \u5f20\u724c\u9500\u6bc1\uff08\u7a00\u6709\u5ea6\u76f8\u540c\uff09" : " \u5f20\u724c\u5f03\u7f6e") + (bl ? "\uff08\u724c\u540d\u4e0d\u53ef\u91cd\u590d\uff09" : "") + "\uff08\u5df2\u9009 0/" + n + "\uff09");
    }

    void enterDiscardMode(int n, String string, Consumer<List<Integer>> consumer) {
        this.enterDiscardMode(n, string, false, consumer);
    }

    void enterNumberMode(int n, int n2, String string, Consumer<Integer> consumer) {
        this.numberDone = consumer;
        this.numberMin = n;
        this.numberMax = n2;
        this.numberValue = Math.max(n, Math.min(n2, this.hero != null && this.hero.hand.size() <= 3 ? n2 : 2));
        this.numberLabel.setText(this.numberValue + " \u5f20");
        this.setMode(Mode.NUMBER, "\u3010" + string + "\u3011\u9009\u62e9\u6570\u91cf\uff1a");
    }

    void enterChoiceMode(String[] stringArray, int n, String string, Consumer<List<Integer>> consumer) {
        int n2;
        this.quickChoice = string != null && string.startsWith("\u3010\u5de7\u53d8\u3011") && n == 1;
        this.choiceRequired = string != null && string.startsWith("\u3010\u5de7\u53d8\u3011\u6e05\u9664");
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
            n2 = this.optionBtns.size();
            FancyButton fancyButton = new FancyButton(stringArray[n2], FancyButton.Kind.GHOST);
            fancyButton.onClick(new Runnable(){

                @Override
                public void run() {
                    BattlePanel.this.toggleOption(n2);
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
        this.setMode(Mode.CHOICE, "\u3010" + string + "\u3011\u5df2\u9009 0/" + n);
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
                this.hint("\u6700\u591a\u53ea\u80fd\u9009 " + this.choiceMax + " \u9879");
                return;
            }
            this.choicePicked.add(n);
        }
        for (int i = 0; i < this.optionBtns.size(); ++i) {
            boolean bl;
            this.optionBtns.get(i).setKind((bl = this.choicePicked.contains(i)) ? FancyButton.Kind.GOLD : FancyButton.Kind.GHOST);
        }
        this.promptLabel.setText("\u5df2\u9009 " + this.choicePicked.size() + "/" + this.choiceMax + "\uff08\u518d\u6b21\u70b9\u51fb\u53ef\u53d6\u6d88\uff09");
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
        this.setMode(Mode.IDLE, "\u5df2\u53d6\u6d88\u6280\u80fd");
        consumer.accept(new ArrayList());
    }

    private void confirmPrompt() {
        if (this.mode == Mode.DISCARD && this.discardDone != null) {
            List<Integer> list = this.selectedIndices();
            if (list.size() != this.needCount) {
                this.hint("\u8fd8\u9700\u8981\u9009 " + (this.needCount - list.size()) + " \u5f20");
                return;
            }
            Consumer<List<Integer>> consumer = this.discardDone;
            this.discardDone = null;
            this.skillPending = false;
            this.skillPanel.setSelectingSkill(false);
            this.setMode(Mode.IDLE, "\u5904\u7406\u4e2d\u2026");
            consumer.accept(list);
        } else if (this.mode == Mode.NUMBER && this.numberDone != null) {
            Consumer<Integer> consumer = this.numberDone;
            this.numberDone = null;
            this.setMode(Mode.IDLE, "\u5904\u7406\u4e2d\u2026");
            consumer.accept(this.numberValue);
        } else if (this.mode == Mode.CHOICE && this.choiceDone != null) {
            if (this.choicePicked.isEmpty() && this.choiceRequired) {
                this.hint("\u8bf7\u9009\u62e9\u8981\u6e05\u9664\u7684\u8d1f\u9762\u72b6\u6001");
                return;
            }
            Consumer<List<Integer>> consumer = this.choiceDone;
            this.choiceDone = null;
            ArrayList<Integer> arrayList = new ArrayList<Integer>(this.choicePicked);
            this.setMode(Mode.IDLE, "\u5904\u7406\u4e2d\u2026");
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
                this.hint("\u69fd\u4f4d\u4e0d\u8db3\uff0c\u672c\u56de\u5408\u4e0d\u80fd\u518d\u6253\u8fd9\u5f20\u724c");
                return;
            }
            this.setMode(Mode.IDLE, "\u51fa\u724c\u4e2d\u2026");
            if (this.controller != null) {
                this.controller.onPlayCard(n);
            }
        } else if (this.mode == Mode.DISCARD) {
            Object object;
            if (!cardView.isSelected() && this.discardSameRarity) {
                object = CardLibrary.rarity(cardView.card());
                if (HighPriest.higherCards(object, CardPoolCatalog.forHero(this.hero)).isEmpty()) {
                    this.hint("\u5f53\u524d\u6ca1\u6709\u6bd4\u8fd9\u5f20\u724c\u7a00\u6709\u5ea6\u66f4\u9ad8\u7684\u724c");
                    return;
                }
                for (CardView cardView2 : this.hand.views()) {
                    if (!cardView2.isSelected() || CardLibrary.rarity(cardView2.card()) == object) continue;
                    this.hint("\u3010\u795e\u5370\u3011\u8bf7\u9009\u62e9\u4e24\u5f20\u7a00\u6709\u5ea6\u76f8\u540c\u7684\u724c");
                    return;
                }
            }
            if (!cardView.isSelected() && this.discardDistinct && this.pickedSameName(cardView)) {
                this.hint("\u3010\u796d\u7940\u3011\u8981\u5f03\u724c\u540d\u4e92\u4e0d\u76f8\u540c\u7684\u724c\uff1a\u300c" + cardView.card().name + "\u300d\u5df2\u7ecf\u9009\u8fc7\u4e86");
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
            object = this.selectedIndices();
            this.promptLabel.setText("\u8bf7\u70b9\u9009 " + this.needCount + (this.discardSameRarity ? " \u5f20\u724c\u9500\u6bc1\uff08\u7a00\u6709\u5ea6\u76f8\u540c\uff09" : " \u5f20\u724c\u5f03\u7f6e") + (this.discardDistinct ? "\uff08\u724c\u540d\u4e0d\u53ef\u91cd\u590d\uff09" : "") + "\uff08\u5df2\u9009 " + object.size() + "/" + this.needCount + "\uff09");
            if (this.quickSkillDiscard && object.size() == this.needCount) {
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

    /*
     * WARNING - void declaration
     */
    void refreshHand(boolean bl) {
        Collection<Object> collection;
        if (this.hero == null) {
            return;
        }
        this.hand.setEmptyText("\uff08\u624b\u724c\u4e3a\u7a7a \u00b7 \u4e0b\u56de\u5408\u62bd " + this.hero.normalTurnDrawCount() + " \u5f20\uff09");
        List<CardMotion> list = this.hero.drainCardMotions();
        ArrayList<CardView> arrayList = new ArrayList<CardView>(this.hand.views());
        List<CardView> list2 = this.hand.setCards(new ArrayList<Card>(this.hero.hand), bl, this.hero, list);
        this.hand.doLayout();
        boolean bl2 = this.discardStyleNext;
        if (!list2.isEmpty() && this.battle != null && !this.battle.isFinished()) {
            collection = new ArrayList();
            for (CardMotion object : list) {
                if (object.kind == CardMotion.Kind.DRAW) continue;
                collection.add(object);
            }
            for (CardView cardView : list2) {
                void var9_13;
                this.fx.cancelTransfer(cardView);
                Object var9_14 = null;
                for (CardMotion cardMotion : collection) {
                    if (cardMotion.card != cardView.card()) continue;
                    CardMotion cardMotion2 = cardMotion;
                    break;
                }
                if (var9_13 != null) {
                    collection.remove(var9_13);
                }
                boolean bl3 = var9_13 == null ? bl2 : var9_13.kind == CardMotion.Kind.DISCARD;
                this.spawnLeaveAnim(Collections.singletonList(cardView), bl3, var9_13 == null && bl2 && this.discardSameRarity);
            }
        }
        collection = Collections.newSetFromMap(new IdentityHashMap());
        int n = 0;
        block3: for (CardMotion cardMotion : list) {
            if (cardMotion.kind != CardMotion.Kind.DRAW) continue;
            for (CardView cardView : this.hand.views()) {
                if (cardView.card() != cardMotion.card || arrayList.contains(cardView) || !collection.add(cardView)) continue;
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
                    this.fx.add(new DiscardFx(CardSprite.make(card, cardView.badgeText(), 0.45f), f, f2, 420.0, "\u9500\u6bc1"));
                    continue;
                }
                point = new Point(rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 2);
                this.fx.add(new PileTransferFx(cardView, false, () -> point, () -> this.pileCenter(this.discardPileBtn), Math.min(i, 4) * 12));
                continue;
            }
            HitFeedback.arm(this, cardView.card(), bl);
            boolean bl3 = ((Card)((Object)point)).targetsFoe();
            ActorPanel actorPanel = bl3 ? this.enemyCard : this.heroCard;
            Rectangle rectangle2 = this.rectInPanel(actorPanel);
            int[] nArray = this.playZoneCenter();
            float f3 = (float)nArray[0] - 74.0f;
            float f4 = (float)nArray[1] - 122.0f;
            this.fx.add(new FlyCardFx(CardSprite.make((Card)((Object)point), null, 0.0f), f, f2, f3, f4, 260.0, 96.0, bl3 ? 14.0 : -14.0, 0.62));
            if (rectangle2.width <= 0) continue;
            this.fx.add(new ImpactFx(rectangle2.x, rectangle2.y, rectangle2.width, rectangle2.height, Theme.typeColor(((Card)((Object)point)).type), 190.0, 300.0, bl3));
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
        this.refreshIntent();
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
            if (this.mode == Mode.PLAY) {
                this.promptLabel.setText("");
            }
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
        JOptionPane.showMessageDialog(this, string, "\u89c4\u5219\u901f\u67e5", 1);
    }

    String helpText() {
        if (this.hero == null) {
            return null;
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("\u89d2\u8272\u7279\u6027\uff1a").append(this.hero.passiveText()).append('\n');
        if (this.hero.hasActiveSkill()) {
            stringBuilder.append("\u4e3b\u52a8\u6280\u80fd\u3010").append(this.hero.skillName()).append("\u3011\uff1a").append(this.hero.skillHint()).append('\n');
        }
        stringBuilder.append("\u6bcf\u56de\u5408\u4e0a\u9650\uff1a\u653b\u51fb ").append(this.hero.effectiveAttackCap()).append(" \u5f20\uff0c\u529f\u80fd ").append(this.hero.effectiveFunctionCap()).append(" \u5f20\uff08\u4e0a\u4e2d\u6bd2/\u865a\u5f31\u7684\u724c\u4e5f\u7b97\u529f\u80fd\u724c\uff09\n");
        stringBuilder.append("\u56de\u5408\u7ed3\u675f\u5f03\u724c\uff1a\u624b\u724c\u8d85\u8fc7 ").append(this.hero.starterDeckMode() ? Math.min(Settings.endTurnKeep, this.hero.handLimit()) : this.hero.handLimit()).append(" \u5f20\u624d\u9700\u8981\u5f03\uff0c\u5f03\u5230 ").append(this.hero.starterDeckMode() ? Math.min(Settings.endTurnKeep, this.hero.handLimit()) : this.hero.handLimit()).append(" \u5f20\u4e3a\u6b62").append("\uff08\u6ca1\u6709\"\u51fa\u724c\u8d8a\u591a\u8d8a\u8981\u591a\u5f03\"\u7684\u89c4\u5219\u4e86\uff09\n");
        stringBuilder.append(RuleGuide.statuses()).append('\n');
        stringBuilder.append("\u88c5\u5907\uff1a\u6b66\u5668\u3001\u76d4\u7532\u54041\u683c\uff1b\u4e0d\u5360\u51fa\u724c\u69fd\uff0c\u66ff\u6362\u65f6\u9500\u6bc1\u539f\u88c5\u5907\uff0c\u4e0b\u573a\u6218\u6597\u6e05\u96f6\u3002\u4e34\u65f6\u751f\u6210\u6216\u590d\u5236\u7684\u724c\u4ec5\u672c\u573a\u6709\u6548\u3002");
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

