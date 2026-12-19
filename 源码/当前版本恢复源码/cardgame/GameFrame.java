/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Actor;
import cardgame.AiBrain;
import cardgame.AnimPump;
import cardgame.BackgroundPanel;
import cardgame.Battle;
import cardgame.BattleMenuDialog;
import cardgame.BattleMusic;
import cardgame.BattlePanel;
import cardgame.BattleRewardPanel;
import cardgame.BattleRewards;
import cardgame.Bellwether;
import cardgame.Card;
import cardgame.CardBook;
import cardgame.CardDialog;
import cardgame.CardPoolCatalog;
import cardgame.EndPanel;
import cardgame.Enemies;
import cardgame.Enemy;
import cardgame.GameAction;
import cardgame.Hero;
import cardgame.HeroKind;
import cardgame.HeroSelectPanel;
import cardgame.HighPriest;
import cardgame.Log;
import cardgame.MainMenuPanel;
import cardgame.MapUi;
import cardgame.MusicDialog;
import cardgame.MusicPlayer;
import cardgame.NightBackground;
import cardgame.NodeChoicePanel;
import cardgame.PlayerInterface;
import cardgame.Potion;
import cardgame.PotionLibrary;
import cardgame.Relic;
import cardgame.RelicLibrary;
import cardgame.RulesPanel;
import cardgame.RunMap;
import cardgame.RunStats;
import cardgame.SaveGame;
import cardgame.ScreenFade;
import cardgame.Settings;
import cardgame.SettingsPanel;
import cardgame.Sound;
import cardgame.StarterBlessingPanel;
import cardgame.TitlePanel;
import cardgame.Upgrade;
import cardgame.UpgradePanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GameFrame
extends JFrame {
    private static final String SCREEN_TITLE = "title";
    private static final String SCREEN_MENU = "menu";
    private static final String SCREEN_SETTINGS = "settings";
    private static final String SCREEN_NODE = "node";
    private static final String SCREEN_REWARD = "reward";
    private static final String SCREEN_BLESSING = "blessing";
    private static final String SCREEN_HERO = "hero";
    private static final String SCREEN_BATTLE = "battle";
    private static final String SCREEN_UPGRADE = "upgrade";
    private static final String SCREEN_END = "end";
    private static final String SCREEN_RULES = "rules";
    private final CardLayout cards = new CardLayout();
    private final BackgroundPanel root = new BackgroundPanel(this.cards);
    private final ScreenFade screenFade = new ScreenFade();
    private final MusicPlayer music = new MusicPlayer();
    private final BattleMusic battleMusic = new BattleMusic();
    private final TitlePanel titlePanel = new TitlePanel();
    private final MainMenuPanel mainMenuPanel = new MainMenuPanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();
    private final NodeChoicePanel nodeChoicePanel = new NodeChoicePanel();
    private final BattleRewardPanel battleRewardPanel = new BattleRewardPanel();
    private final StarterBlessingPanel starterBlessingPanel = new StarterBlessingPanel();
    private final HeroSelectPanel heroSelect = new HeroSelectPanel();
    private final BattlePanel battlePanel = new BattlePanel();
    private final UpgradePanel upgradePanel = new UpgradePanel();
    private final EndPanel endPanel = new EndPanel();
    private final RulesPanel rulesPanel = new RulesPanel();
    private final Random rnd;
    private final long seed;
    private final BlockingQueue<GameAction> actions = new LinkedBlockingQueue<GameAction>();
    private volatile Thread engineThread;
    private volatile boolean running = true;
    private volatile boolean returningHome;
    private volatile String screen = "title";
    private String displayedScreen = "title";
    private volatile boolean titleStarted = false;
    private volatile int uiPaceMs = 55;
    private volatile boolean endWon = false;
    private volatile SaveGame latest;
    private volatile HeroKind runKind;
    private volatile RunMap activeRunMap;
    private String heroName = "";
    private final PlayerInterface playerBridge = new PlayerInterface(){

        @Override
        public void playTurn(Battle battle, final Hero hero) {
            GameFrame.this.actions.clear();
            GameFrame.this.enterPlay(hero);
            while (true) {
                GameAction gameAction;
                if ((gameAction = GameFrame.this.takeAction()) == null) {
                    return;
                }
                if (gameAction.type == GameAction.Type.END_TURN) break;
                if (gameAction.type == GameAction.Type.USE_SKILL) {
                    if (battle.useActiveSkill(hero)) {
                        GameFrame.onEdt(new Runnable(){

                            @Override
                            public void run() {
                                GameFrame.this.battlePanel.skillAnim(hero.skillName(), hero.name);
                            }
                        });
                    }
                } else if (gameAction.type == GameAction.Type.USE_POTION) {
                    battle.usePotion(hero, gameAction.index);
                } else {
                    battle.playCard(hero, gameAction.index);
                }
                if (battle.isFinished()) break;
                GameFrame.this.enterPlay(hero);
                GameFrame.this.battlePanel.awaitAnim();
            }
        }

        @Override
        public void drawPhaseDone(Battle battle, Hero hero) {
            GameFrame.onEdtAndWait(new Runnable(){

                @Override
                public void run() {
                    GameFrame.this.battlePanel.syncAfterDraw();
                }
            });
            GameFrame.this.battlePanel.awaitAnim();
        }

        @Override
        public void cardsDiscarded(Battle battle, Hero hero) {
            GameFrame.onEdtAndWait(() -> GameFrame.this.battlePanel.refreshHand(false));
            GameFrame.this.battlePanel.awaitAnim();
        }

        @Override
        public List<Integer> chooseQiaobianDiscard(Battle battle, Bellwether bellwether, int n) {
            return this.pickCards(bellwether, 1, "\u3010\u5de7\u53d8\u3011\u70b9\u4e00\u5f20\u624b\u724c\u7acb\u5373\u5f03\u7f6e\uff0c\u8df3\u8fc7" + Bellwether.phaseName(n) + "\u9636\u6bb5\uff1b" + Bellwether.rewardText(n) + "\u3002\u4e5f\u53ef\u70b9\u6280\u80fd\u53d6\u6d88", false);
        }

        @Override
        public List<Integer> chooseCards(Battle battle, Actor actor, int n, String string) {
            return this.pickCards(actor, n, string, false);
        }

        @Override
        public List<Integer> chooseDistinctCards(Battle battle, Actor actor, int n, String string) {
            return this.pickCards(actor, n, string, true);
        }

        private List<Integer> pickCards(Actor actor, final int n, final String string, final boolean bl) {
            final AtomicReference<List<Integer>> atomicReference = new AtomicReference<List<Integer>>();
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            GameFrame.onEdt(new Runnable(){

                @Override
                public void run() {
                    GameFrame.this.battlePanel.enterDiscardMode(n, string, bl, new Consumer<List<Integer>>(){

                        @Override
                        public void accept(List<Integer> list) {
                            atomicReference.set(list);
                            countDownLatch.countDown();
                        }
                    });
                }
            });
            GameFrame.await(countDownLatch);
            if (atomicReference.get() == null) {
                atomicReference.set(string != null && string.startsWith("\u3010\u795e\u5370\u3011") ? HighPriest.sealPair(actor) : (bl ? AiBrain.pickWorstDistinct(actor, n) : AiBrain.pickWorst(actor, n)));
            }
            return (List)atomicReference.get();
        }

        @Override
        public int chooseNumber(Battle battle, Hero hero, final int n, final int n2, final String string) {
            final int[] nArray = new int[1];
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            GameFrame.onEdt(new Runnable(){

                @Override
                public void run() {
                    GameFrame.this.battlePanel.enterNumberMode(n, n2, string, new Consumer<Integer>(){

                        @Override
                        public void accept(Integer n) {
                            nArray[0] = n;
                            countDownLatch.countDown();
                        }
                    });
                }
            });
            GameFrame.await(countDownLatch);
            return nArray[0] == 0 ? n : nArray[0];
        }

        @Override
        public List<Integer> chooseOptions(Battle battle, Hero hero, final String[] stringArray, final int n, final String string) {
            final AtomicReference atomicReference = new AtomicReference();
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            GameFrame.onEdt(new Runnable(){

                @Override
                public void run() {
                    GameFrame.this.battlePanel.enterChoiceMode(stringArray, n, string, new Consumer<List<Integer>>(){

                        @Override
                        public void accept(List<Integer> list) {
                            atomicReference.set(list);
                            countDownLatch.countDown();
                        }
                    });
                }
            });
            GameFrame.await(countDownLatch);
            if (atomicReference.get() == null) {
                atomicReference.set(new ArrayList());
            }
            return (List)atomicReference.get();
        }
    };
    private AnimPump pump;

    boolean endPanelWon() {
        return this.endWon;
    }

    void setUiPaceMs(int n) {
        this.uiPaceMs = n;
    }

    void setAnimWaitMs(int n) {
        this.battlePanel.setAnimWaitMs(n);
    }

    String currentScreen() {
        return this.screen;
    }

    HeroSelectPanel heroSelectPanel() {
        return this.heroSelect;
    }

    TitlePanel titlePanelRef() {
        return this.titlePanel;
    }

    void robotStartTitle() {
        this.titlePanel.robotStart();
    }

    MainMenuPanel mainMenuPanelRef() {
        return this.mainMenuPanel;
    }

    void robotStartMenu() {
        GameFrame.onEdtAndWait(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.mainMenuPanel.robotSinglePlayer();
            }
        });
    }

    BattlePanel battlePanelRef() {
        return this.battlePanel;
    }

    StarterBlessingPanel starterBlessingPanelRef() {
        return this.starterBlessingPanel;
    }

    NodeChoicePanel nodeChoicePanelRef() {
        return this.nodeChoicePanel;
    }

    UpgradePanel upgradePanelRef() {
        return this.upgradePanel;
    }

    private void sleep(int n) {
        if (n <= 0 || !this.running) {
            return;
        }
        try {
            Thread.sleep(n);
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private void handleBanner(String string) {
        if (string.startsWith("----")) {
            if (string.contains("\u56de\u5408\u5f00\u59cb")) {
                this.banner(string.contains(this.heroName + " \u56de\u5408\u5f00\u59cb") ? "\u4f60\u7684\u56de\u5408" : "\u654c\u65b9\u56de\u5408");
            }
        } else if (string.startsWith(">>")) {
            this.banner(string.substring(2).trim());
        } else if (string.contains("\u9886\u5934\u7f8a\u3010\u5de7\u53d8\u3011\u5f03\u7f6e")) {
            this.battlePanel.skillAnim("\u5de7\u53d8", "\u9886\u5934\u7f8a");
        } else if (string.trim().startsWith("\u2605") && !string.contains(this.heroName)) {
            this.battlePanel.enemySkillAnim(string);
        }
    }

    private void banner(String string) {
        if (string.endsWith("\u3002")) {
            string = string.substring(0, string.length() - 1);
        }
        this.battlePanel.banner(string);
    }

    GameFrame(long l) {
        super("\u6743\u91cd\u6876\u62bd\u724c\u5bf9\u6218 \u00b7 tv1.74");
        this.seed = l;
        this.rnd = new Random(l);
        this.setDefaultCloseOperation(3);
        this.root.add((Component)this.titlePanel, SCREEN_TITLE);
        this.root.add((Component)this.mainMenuPanel, SCREEN_MENU);
        this.root.add((Component)this.settingsPanel, SCREEN_SETTINGS);
        this.root.add((Component)this.nodeChoicePanel, SCREEN_NODE);
        this.root.add((Component)this.battleRewardPanel, SCREEN_REWARD);
        this.root.add((Component)this.starterBlessingPanel, SCREEN_BLESSING);
        this.root.add((Component)this.heroSelect, SCREEN_HERO);
        this.root.add((Component)this.battlePanel, SCREEN_BATTLE);
        this.root.add((Component)this.upgradePanel, SCREEN_UPGRADE);
        this.root.add((Component)this.endPanel, SCREEN_END);
        this.root.add((Component)this.rulesPanel, SCREEN_RULES);
        this.setContentPane(this.root);
        this.setGlassPane(this.screenFade);
        this.setPreferredSize(new Dimension(1300, 840));
        this.setMinimumSize(new Dimension(1160, 760));
        this.pack();
        this.setLocationRelativeTo(null);
        this.titlePanel.setOnStart(new Runnable(){

            @Override
            public void run() {
                if (GameFrame.SCREEN_TITLE.equals(GameFrame.this.screen)) {
                    GameFrame.this.titleStarted = true;
                }
            }
        });
        this.titlePanel.setOnCompendium(new Runnable(){

            @Override
            public void run() {
                CardDialog.showCompendium(GameFrame.this.titlePanel);
            }
        });
        this.mainMenuPanel.setOnContinue(new Runnable(){

            @Override
            public void run() {
                if (GameFrame.SCREEN_MENU.equals(GameFrame.this.screen)) {
                    GameFrame.this.showScreen(GameFrame.SCREEN_HERO);
                    GameFrame.this.heroSelect.requestContinue();
                }
            }
        });
        this.mainMenuPanel.setOnSinglePlayer(new Runnable(){

            @Override
            public void run() {
                if (GameFrame.SCREEN_MENU.equals(GameFrame.this.screen)) {
                    GameFrame.this.showScreen(GameFrame.SCREEN_HERO);
                }
            }
        });
        this.mainMenuPanel.setOnCompendium(new Runnable(){

            @Override
            public void run() {
                CardDialog.showCompendium(GameFrame.this.mainMenuPanel);
            }
        });
        this.mainMenuPanel.setOnMusic(() -> MusicDialog.show(this, this.music, () -> this.mainMenuPanel.refreshMusic(this.music)));
        this.mainMenuPanel.setOnSettings(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.showScreen(GameFrame.SCREEN_SETTINGS);
            }
        });
        this.settingsPanel.setOnBack(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.showScreen(GameFrame.SCREEN_MENU);
            }
        });
        this.mainMenuPanel.setOnExit(new Runnable(){

            @Override
            public void run() {
                System.exit(0);
            }
        });
        this.heroSelect.setOnShowRules(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.showScreen(GameFrame.SCREEN_RULES);
            }
        });
        this.rulesPanel.setOnBack(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.showScreen(GameFrame.SCREEN_HERO);
            }
        });
        this.heroSelect.setOnGoTitle(new Runnable(){

            @Override
            public void run() {
                if (GameFrame.SCREEN_HERO.equals(GameFrame.this.screen) || GameFrame.SCREEN_RULES.equals(GameFrame.this.screen)) {
                    GameFrame.this.showScreen(GameFrame.SCREEN_MENU);
                }
            }
        });
        this.battlePanel.setController(new BattlePanel.Controller(){

            @Override
            public void onPlayCard(int n) {
                GameFrame.this.actions.offer(GameAction.playCard(n));
            }

            @Override
            public void onEndTurn() {
                GameFrame.this.actions.offer(GameAction.endTurn());
            }

            @Override
            public void onUseSkill() {
                GameFrame.this.actions.offer(GameAction.useSkill());
            }

            @Override
            public void onUsePotion(int n) {
                GameFrame.this.actions.offer(GameAction.usePotion(n));
            }
        });
        this.battlePanel.setOnBattleMenu(() -> {
            if (SCREEN_BATTLE.equals(this.screen) && BattleMenuDialog.show(this.battlePanel, this.heroName, this.activeRunMap, this.music)) {
                this.returnToTitleFromBattle();
            }
        });
        this.endPanel.setRestart(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.restart();
            }
        });
        this.addWindowListener(new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent windowEvent) {
                GameFrame.this.music.close();
                SaveGame.write(GameFrame.this.latest);
            }
        });
        this.addWindowStateListener(windowEvent -> this.music.pause((windowEvent.getNewState() & 1) != 0));
        this.pump = new AnimPump(Settings.uiFps, new AnimPump.Frame(){

            @Override
            public void run(double d) {
                NightBackground.refreshVisible(GameFrame.this.root);
                if (GameFrame.SCREEN_BATTLE.equals(GameFrame.this.displayedScreen)) {
                    GameFrame.this.battlePanel.tick(d);
                }
                if (GameFrame.SCREEN_TITLE.equals(GameFrame.this.displayedScreen)) {
                    GameFrame.this.titlePanel.tickFx(d);
                }
                if (GameFrame.SCREEN_HERO.equals(GameFrame.this.displayedScreen)) {
                    GameFrame.this.heroSelect.tickFx(d);
                }
                if (GameFrame.SCREEN_UPGRADE.equals(GameFrame.this.displayedScreen)) {
                    GameFrame.this.upgradePanel.tickFx(d);
                }
                if (GameFrame.SCREEN_NODE.equals(GameFrame.this.displayedScreen)) {
                    GameFrame.this.nodeChoicePanel.tickFx(d);
                }
                if (GameFrame.SCREEN_BLESSING.equals(GameFrame.this.displayedScreen)) {
                    GameFrame.this.starterBlessingPanel.tickFx(d);
                }
            }
        });
        this.pump.start();
    }

    void returnToTitleFromBattle() {
        if (!SCREEN_BATTLE.equals(this.screen) || this.returningHome) {
            return;
        }
        this.returningHome = true;
        Thread thread = this.engineThread;
        SaveGame saveGame = this.latest;
        this.running = false;
        if (thread != null) {
            thread.interrupt();
        }
        Thread thread2 = new Thread(() -> {
            try {
                if (thread != null) {
                    thread.join();
                }
                if (saveGame != null) {
                    SaveGame.write(saveGame);
                }
                GameFrame.onEdtAndWait(() -> {
                    this.actions.clear();
                    this.heroSelect.reset();
                    this.heroSelect.refreshContinue();
                    this.mainMenuPanel.refreshContinue();
                    this.titleStarted = false;
                    this.screen = SCREEN_TITLE;
                    this.switchScreen(SCREEN_TITLE);
                    this.returningHome = false;
                    this.startNewRun();
                });
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
        }, "return-to-title");
        thread2.setDaemon(true);
        thread2.start();
    }

    @Override
    public void dispose() {
        this.music.close();
        if (this.pump != null) {
            this.pump.stop();
        }
        super.dispose();
    }

    void startNewRun() {
        this.running = true;
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.runGame();
            }
        }, "game-engine");
        thread.setDaemon(true);
        this.engineThread = thread;
        thread.start();
    }

    void restart() {
        final Thread thread = this.engineThread;
        this.running = false;
        Thread thread2 = new Thread(new Runnable(){

            @Override
            public void run() {
                if (thread != null) {
                    try {
                        thread.join(800L);
                    }
                    catch (InterruptedException interruptedException) {
                        // empty catch block
                    }
                }
                GameFrame.this.running = true;
                GameFrame.onEdtAndWait(new Runnable(){

                    @Override
                    public void run() {
                        GameFrame.this.heroSelect.reset();
                    }
                });
                GameFrame.this.runGame();
            }
        }, "game-engine-restart");
        thread2.setDaemon(true);
        this.engineThread = thread2;
        thread2.start();
    }

    private void waitWhileTitle() {
        while (this.running && !this.titleStarted) {
            this.sleep(40);
            if (this.running) continue;
            return;
        }
    }

    private void waitWhileMenu() {
        while (this.running && SCREEN_MENU.equals(this.screen)) {
            this.sleep(40);
            if (this.running) continue;
            return;
        }
    }

    private void runGame() {
        try {
            Object object;
            Object object2;
            Object object3;
            Object object4;
            Object object5;
            this.endWon = false;
            this.latest = null;
            this.waitWhileTitle();
            this.showScreen(SCREEN_MENU);
            this.waitWhileMenu();
            Hero[] heroArray = new Hero[1];
            ArrayList<String> arrayList = new ArrayList<String>();
            int n = 1;
            boolean bl = false;
            SaveGame[] saveGameArray = new SaveGame[1];
            while (heroArray[0] == null) {
                object5 = this.heroSelect.awaitStart();
                if (object5 == null) {
                    return;
                }
                if (((HeroSelectPanel.Start)object5).load) {
                    object4 = SaveGame.load();
                    if (object4 == null) {
                        this.hint("\u5b58\u6863\u6587\u4ef6\u8bfb\u4e0d\u51fa\u6765\uff08\u53ef\u80fd\u88ab\u6539\u574f\u4e86\uff09\uff0c\u5df2\u5ffd\u7565\u3002");
                        continue;
                    }
                    saveGameArray[0] = object4;
                    object3 = ((SaveGame)object4).toHero();
                    heroArray[0] = object3;
                    this.runKind = ((SaveGame)object4).kind;
                    this.heroName = ((Hero)object3).name;
                    n = ((SaveGame)object4).stage;
                    bl = true;
                    arrayList.addAll(((SaveGame)object4).upgrades);
                    Sound.setEnabled(((SaveGame)object4).sound);
                    GameFrame.onEdtAndWait(new Runnable(){

                        @Override
                        public void run() {
                            GameFrame.this.heroSelect.refreshContinue();
                            GameFrame.this.battlePanel.refreshSoundButton();
                        }
                    });
                    this.hint("\u5df2\u8bfb\u6863\uff1a" + ((SaveGame)object4).kind.cn + " \u00b7 \u7b2c " + Math.min(((SaveGame)object4).stage, Enemies.stageCount()) + " \u5173");
                    continue;
                }
                if (((HeroSelectPanel.Start)object5).kind == null) continue;
                object4 = ((HeroSelectPanel.Start)object5).kind.create(this.rnd);
                heroArray[0] = object4;
                this.runKind = ((HeroSelectPanel.Start)object5).kind;
                this.heroName = ((Hero)object4).name;
                n = 1;
                SaveGame.delete();
            }
            object5 = heroArray[0];
            if (!bl || saveGameArray[0] == null || saveGameArray[0].node < 0 || saveGameArray[0].runDeck.isEmpty()) {
                ((Hero)object5).enableStarterDeck();
            }
            object4 = SaveGame.remainingPool(arrayList, (Hero)object5);
            if (!bl) {
                this.dramatic(300);
                this.showScreen(SCREEN_BLESSING);
                object3 = this.starterBlessingPanel.awaitChoice(CardBook.starterBlessingChoices(new Random(), this.runKind));
                if (Thread.currentThread().isInterrupted() || !this.running || object3.size() != 2) {
                    return;
                }
                object2 = object3.iterator();
                while (object2.hasNext()) {
                    object = (Card)object2.next();
                    ((Actor)object5).addCardToMasterDeck((Card)object);
                }
            }
            this.activeRunMap = null;
            boolean bl2 = Settings.mapMode && (!bl || saveGameArray[0] != null && saveGameArray[0].node >= 0);
            object2 = new RunStats();
            if (bl2) {
                object = new RunMap(this.rnd, bl ? saveGameArray[0].seed : this.seed);
                this.activeRunMap = object;
                if (bl && saveGameArray[0] != null && saveGameArray[0].node >= 0) {
                    ((RunMap)object).restore(saveGameArray[0].node, saveGameArray[0].gold, saveGameArray[0].monsters, saveGameArray[0].pityFire, saveGameArray[0].pityShop, saveGameArray[0].pityEvent);
                    ((RunMap)object).restoreEnemies(saveGameArray[0].lastNormalEnemy, saveGameArray[0].lastEliteEnemy);
                    ((RunMap)object).restoreRoute(saveGameArray[0].route);
                }
                if (((RunMap)object).finished()) {
                    this.latest = null;
                    SaveGame.delete();
                    GameFrame.onEdtAndWait(new Runnable(){
                        final /* synthetic */ Hero val$hero;
                        final /* synthetic */ RunStats val$stats;
                        {
                            this.val$hero = hero;
                            this.val$stats = runStats;
                        }

                        @Override
                        public void run() {
                            GameFrame.this.endWon = true;
                            GameFrame.this.endPanel.show(true, 12, this.val$hero, 12, GameFrame.this.seed, this.val$stats);
                            GameFrame.this.screen = GameFrame.SCREEN_END;
                            GameFrame.this.switchScreen(GameFrame.SCREEN_END);
                        }
                    });
                    return;
                }
                this.saveMapNow((Hero)object5, arrayList, (RunMap)object);
                while (!((RunMap)object).finished()) {
                    RunMap.Choice choice;
                    int n2 = ((RunMap)object).nodeNumber();
                    List<RunMap.Choice> list = ((RunMap)object).choices();
                    if (list.size() == 1) {
                        choice = list.get(0);
                    } else {
                        this.showScreen(SCREEN_NODE);
                        choice = this.nodeChoicePanel.awaitChoice((RunMap)object, list);
                    }
                    this.saveMapNow((Hero)object5, arrayList, (RunMap)object);
                    boolean bl3 = choice.type == RunMap.NodeType.BOSS;
                    ((RunMap)object).enter(choice);
                    MapUi.EventBattle eventBattle = null;
                    if (!choice.type.isBattle()) {
                        eventBattle = MapUi.resolveNode(this, (Hero)object5, (RunMap)object, choice);
                    }
                    if (choice.type.isBattle() || eventBattle != null) {
                        boolean bl4 = eventBattle != null;
                        Enemy enemy = bl4 ? eventBattle.enemy : ((RunMap)object).enemyFor(choice);
                        boolean bl5 = this.runOneBattle((Hero)object5, enemy, n2, 12, (RunStats)object2, ((RunMap)object).gold());
                        if (!bl5) {
                            this.latest = null;
                            this.dramatic(1500);
                            final int n3 = n2;
                            GameFrame.onEdtAndWait(new Runnable(){
                                final /* synthetic */ Hero val$hero;
                                final /* synthetic */ RunStats val$stats;
                                {
                                    this.val$hero = hero;
                                    this.val$stats = runStats;
                                }

                                @Override
                                public void run() {
                                    GameFrame.this.endPanel.show(false, n3, this.val$hero, 12, GameFrame.this.seed, this.val$stats);
                                    GameFrame.this.screen = GameFrame.SCREEN_END;
                                    GameFrame.this.switchScreen(GameFrame.SCREEN_END);
                                }
                            });
                            return;
                        }
                        if (((Hero)object5).hasRelic(Relic.TRAVEL_FLASK)) {
                            ((Actor)object5).heal(2);
                        }
                        if (bl3) break;
                        List<Card> list2 = CardBook.rewardChoices(this.rnd, n2, !bl4 && (choice.strong || choice.type == RunMap.NodeType.ELITE), CardPoolCatalog.forHero((Hero)object5));
                        this.showScreen(SCREEN_REWARD);
                        Potion potion = PotionLibrary.battleDrop(this.seed, n2, choice.type == RunMap.NodeType.ELITE);
                        boolean bl6 = choice.type == RunMap.NodeType.ELITE;
                        int n4 = choice.gold + (((Hero)object5).hasRelic(Relic.CARAVAN_PURSE) ? 5 : 0) + (bl4 ? eventBattle.bonusGold : 0);
                        List<Relic> list3 = bl6 ? RelicLibrary.choices((Hero)object5, true, this.rnd, 3) : Collections.emptyList();
                        this.battleRewardPanel.awaitRewards(new BattleRewards((Hero)object5, (RunMap)object, n4, list2, potion, list3));
                        if (Thread.currentThread().isInterrupted()) {
                            throw new RunCancelled();
                        }
                    }
                    this.saveMapNow((Hero)object5, arrayList, (RunMap)object);
                }
                this.latest = null;
                SaveGame.delete();
                this.dramatic(700);
                GameFrame.onEdtAndWait(new Runnable(){
                    final /* synthetic */ Hero val$hero;
                    final /* synthetic */ RunStats val$stats;
                    {
                        this.val$hero = hero;
                        this.val$stats = runStats;
                    }

                    @Override
                    public void run() {
                        GameFrame.this.endWon = true;
                        GameFrame.this.endPanel.show(true, 12, this.val$hero, 12, GameFrame.this.seed, this.val$stats);
                        GameFrame.this.screen = GameFrame.SCREEN_END;
                        GameFrame.this.switchScreen(GameFrame.SCREEN_END);
                    }
                });
                return;
            }
            this.saveNow((Hero)object5, arrayList, n);
            for (int i = n; i <= Enemies.stageCount(); ++i) {
                Enemy enemy = Enemies.forStage(i, this.rnd);
                final Battle battle = new Battle((Hero)object5, enemy, this.rnd, this.playerBridge, new UiLog());
                battle.prepare();
                int n5 = i;
                Object object6 = object5;
                GameFrame.onEdtAndWait(new Runnable(){
                    final /* synthetic */ Hero val$h;
                    final /* synthetic */ Enemy val$enemy;
                    final /* synthetic */ int val$st;
                    {
                        this.val$h = hero;
                        this.val$enemy = enemy;
                        this.val$st = n;
                    }

                    @Override
                    public void run() {
                        GameFrame.this.battlePanel.attach(battle, this.val$h, this.val$enemy, this.val$st, Enemies.stageCount());
                        GameFrame.this.battleMusic.beginBattle(this.val$st == Enemies.stageCount());
                        GameFrame.this.screen = GameFrame.SCREEN_BATTLE;
                        GameFrame.this.switchScreen(GameFrame.SCREEN_BATTLE);
                    }
                });
                boolean bl7 = battle.run();
                ((RunStats)object2).addBattle(battle);
                if (!bl7) {
                    this.latest = null;
                    this.dramatic(1500);
                    final int n6 = i;
                    GameFrame.onEdtAndWait(new Runnable(){
                        final /* synthetic */ Hero val$hero;
                        final /* synthetic */ RunStats val$stats;
                        {
                            this.val$hero = hero;
                            this.val$stats = runStats;
                        }

                        @Override
                        public void run() {
                            GameFrame.this.endPanel.show(false, n6, this.val$hero, Enemies.stageCount(), GameFrame.this.seed, this.val$stats);
                            GameFrame.this.screen = GameFrame.SCREEN_END;
                            GameFrame.this.switchScreen(GameFrame.SCREEN_END);
                        }
                    });
                    return;
                }
                if (i < Enemies.stageCount()) {
                    ((Actor)object5).heal(Enemies.stageClearHeal(i));
                }
                this.dramatic(900);
                if (i % 2 == 0 && i < Enemies.stageCount()) {
                    this.showScreen(SCREEN_UPGRADE);
                    Upgrade upgrade = this.upgradePanel.awaitChoice((List<Upgrade>)object4, this.rnd);
                    if (upgrade != null) {
                        upgrade.apply((Hero)object5);
                        arrayList.add(upgrade.name);
                        object4 = SaveGame.remainingPool(arrayList, (Hero)object5);
                    }
                }
                if (i < Enemies.stageCount()) {
                    this.saveNow((Hero)object5, arrayList, i + 1);
                    continue;
                }
                this.latest = null;
                SaveGame.delete();
            }
            if (n > Enemies.stageCount()) {
                this.latest = null;
                SaveGame.delete();
            }
            this.dramatic(600);
            GameFrame.onEdtAndWait(new Runnable(){
                final /* synthetic */ Hero val$hero;
                final /* synthetic */ RunStats val$stats;
                {
                    this.val$hero = hero;
                    this.val$stats = runStats;
                }

                @Override
                public void run() {
                    GameFrame.this.endWon = true;
                    GameFrame.this.endPanel.show(true, Enemies.stageCount(), this.val$hero, Enemies.stageCount(), GameFrame.this.seed, this.val$stats);
                    GameFrame.this.screen = GameFrame.SCREEN_END;
                    GameFrame.this.switchScreen(GameFrame.SCREEN_END);
                }
            });
        }
        catch (RunCancelled runCancelled) {
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    private void saveNow(Hero hero, List<String> list, int n) {
        SaveGame saveGame;
        HeroKind heroKind = this.runKind == null ? GameFrame.heroKindOf(hero) : this.runKind;
        this.latest = saveGame = SaveGame.capture(this.seed, heroKind, hero, list, hero.deck, n);
        SaveGame.write(saveGame);
    }

    private boolean runOneBattle(final Hero hero, final Enemy enemy, final int n, final int n2, RunStats runStats, final int n3) {
        final Battle battle = new Battle(hero, enemy, this.rnd, this.playerBridge, new UiLog());
        battle.prepare();
        GameFrame.onEdtAndWait(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.battlePanel.attach(battle, hero, enemy, n, n2);
                GameFrame.this.battleMusic.beginBattle(n == n2);
                GameFrame.this.battlePanel.setGold(n3);
                GameFrame.this.screen = GameFrame.SCREEN_BATTLE;
                GameFrame.this.switchScreen(GameFrame.SCREEN_BATTLE);
            }
        });
        boolean bl = battle.run();
        runStats.addBattle(battle);
        return bl;
    }

    private void saveMapNow(Hero hero, List<String> list, RunMap runMap) {
        SaveGame saveGame;
        HeroKind heroKind = this.runKind == null ? GameFrame.heroKindOf(hero) : this.runKind;
        this.latest = saveGame = SaveGame.captureMap(runMap.encounterSeed(), heroKind, hero, list, hero.deck, Math.min(runMap.nodeNumber(), Enemies.stageCount()), runMap, hero.masterDeckView());
        SaveGame.write(saveGame);
    }

    private static HeroKind heroKindOf(Hero hero) {
        for (HeroKind heroKind : HeroKind.values()) {
            if (!heroKind.cn.equals(hero.name)) continue;
            return heroKind;
        }
        System.err.println("[\u8b66\u544a] \u627e\u4e0d\u5230\u89d2\u8272\u5bf9\u5e94\u7684 HeroKind\uff1a" + hero.name + "\uff0c\u6682\u7528 " + HeroKind.values()[0].cn);
        return HeroKind.values()[0];
    }

    private void hint(final String string) {
        GameFrame.onEdt(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.battlePanel.log().add(string);
                GameFrame.this.battlePanel.banner(string);
            }
        });
    }

    private void showScreen(final String string) {
        GameFrame.onEdtAndWait(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.screen = string;
                GameFrame.this.switchScreen(string);
                if (GameFrame.SCREEN_MENU.equals(string)) {
                    GameFrame.this.mainMenuPanel.refreshContinue();
                }
                if (GameFrame.SCREEN_SETTINGS.equals(string)) {
                    GameFrame.this.settingsPanel.refreshSound();
                }
            }
        });
    }

    private void switchScreen(String string) {
        this.music.select(this.battleMusic.forScreen(string, this.endWon));
        this.mainMenuPanel.refreshMusic(this.music);
        if (string.equals(this.displayedScreen)) {
            return;
        }
        if (Settings.screenFade && this.uiPaceMs > 0 && this.root.getWidth() > 0 && this.root.getHeight() > 0) {
            BufferedImage bufferedImage = new BufferedImage(this.root.getWidth(), this.root.getHeight(), 2);
            Graphics2D graphics2D = bufferedImage.createGraphics();
            this.root.paint(graphics2D);
            if (this.screenFade.active()) {
                this.screenFade.paint(graphics2D);
            }
            graphics2D.dispose();
            this.cards.show(this.root, string);
            this.screenFade.play(bufferedImage);
        } else {
            this.cards.show(this.root, string);
        }
        this.displayedScreen = string;
    }

    private void dramatic(int n) {
        if (this.uiPaceMs > 0) {
            this.sleep(n);
        }
    }

    private void enterPlay(final Hero hero) {
        GameFrame.onEdtAndWait(new Runnable(){

            @Override
            public void run() {
                GameFrame.this.battlePanel.setTurnText(GameFrame.this.battlePanel.turnText(hero));
                GameFrame.this.battlePanel.enterPlayMode();
            }
        });
    }

    private GameAction takeAction() {
        try {
            return this.actions.take();
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new RunCancelled();
        }
    }

    private static void onEdt(Runnable runnable) {
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            SwingUtilities.invokeLater(runnable);
        }
    }

    private static void onEdtAndWait(Runnable runnable) {
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(runnable);
        }
        catch (Exception exception) {
            runnable.run();
        }
    }

    private static void await(CountDownLatch countDownLatch) {
        try {
            while (!countDownLatch.await(200L, TimeUnit.MILLISECONDS)) {
            }
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new RunCancelled();
        }
    }

    public static boolean launch(final long l) {
        if (GraphicsEnvironment.isHeadless()) {
            return false;
        }
        SwingUtilities.invokeLater(new Runnable(){

            @Override
            public void run() {
                GameFrame gameFrame = new GameFrame(l);
                gameFrame.setVisible(true);
                gameFrame.music.start();
                gameFrame.startNewRun();
            }
        });
        return true;
    }

    private static final class RunCancelled
    extends RuntimeException {
        private RunCancelled() {
        }
    }

    private final class UiLog
    implements Log {
        private UiLog() {
        }

        @Override
        public void info(final String string) {
            if (SwingUtilities.isEventDispatchThread()) {
                this.append(string);
            } else {
                SwingUtilities.invokeLater(new Runnable(){

                    @Override
                    public void run() {
                        UiLog.this.append(string);
                    }
                });
                GameFrame.this.sleep(this.pace(string));
            }
        }

        private void append(String string) {
            GameFrame.this.battlePanel.log().add(string);
            GameFrame.this.handleBanner(string);
        }

        private int pace(String string) {
            if (string.trim().isEmpty()) {
                return 0;
            }
            return GameFrame.this.uiPaceMs;
        }
    }
}

