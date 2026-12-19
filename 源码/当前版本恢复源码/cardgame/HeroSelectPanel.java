/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.FancyButton;
import cardgame.Hero;
import cardgame.HeroDetailsPanel;
import cardgame.HeroKind;
import cardgame.SaveGame;
import cardgame.SceneArt;
import cardgame.SelectionStage;
import cardgame.Settings;
import cardgame.Sound;
import cardgame.SoundButton;
import cardgame.Theme;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

final class HeroSelectPanel
extends JPanel {
    static final int ENTRANCE_MS = 4000;
    private final HeroKind[] kinds = HeroKind.values();
    private final Hero[] previews = new Hero[this.kinds.length];
    private final SelectionStage stage = new SelectionStage();
    private final HeroDetailsPanel details = new HeroDetailsPanel();
    private final JPanel footer = new JPanel(new FlowLayout(1, 12, 6));
    private final FancyButton previous = new FancyButton("\u2190", FancyButton.Kind.GHOST);
    private final FancyButton next = new FancyButton("\u2192", FancyButton.Kind.GHOST);
    private final FancyButton confirm = new FancyButton("\u9009\u5b9a\u89d2\u8272 \u00b7 \u542f\u7a0b", FancyButton.Kind.GOLD);
    private final FancyButton continueBtn = new FancyButton("\u7ee7\u7eed\u6e38\u620f", FancyButton.Kind.GOLD);
    private final FancyButton titleBtn = new FancyButton("\u8fd4\u56de\u4e3b\u83dc\u5355", FancyButton.Kind.GHOST);
    private final FancyButton rulesBtn = new FancyButton("\u89c4\u5219\u901f\u67e5", FancyButton.Kind.GHOST);
    private final SoundButton soundBtn = new SoundButton();
    private volatile CountDownLatch latch = new CountDownLatch(1);
    private volatile HeroKind chosen;
    private volatile boolean loadChosen;
    private int index;
    private Timer finishTimer;
    private Runnable onShowRules;
    private Runnable onGoTitle;

    HeroSelectPanel() {
        this.setOpaque(false);
        this.setLayout(null);
        for (int i = 0; i < this.kinds.length; ++i) {
            this.previews[i] = this.kinds[i].create(new Random(1L));
        }
        this.add(this.details);
        this.add(this.previous);
        this.add(this.next);
        this.add(this.confirm);
        this.previous.setClickSound(false);
        this.next.setClickSound(false);
        this.confirm.setClickSound(false);
        this.previous.setToolTipText("\u4e0a\u4e00\u4e2a\u89d2\u8272\uff08\u2190 / A\uff09");
        this.next.setToolTipText("\u4e0b\u4e00\u4e2a\u89d2\u8272\uff08\u2192 / D\uff09");
        this.confirm.setToolTipText("\u786e\u8ba4\u5f53\u524d\u89d2\u8272\uff08Enter\uff09");
        this.previous.onClick(() -> this.browse(-1));
        this.next.onClick(() -> this.browse(1));
        this.confirm.onClick(this::confirmChoice);
        this.footer.setOpaque(false);
        this.footer.add(this.continueBtn);
        this.footer.add(this.titleBtn);
        this.footer.add(this.rulesBtn);
        this.footer.add(this.soundBtn.component());
        this.add(this.footer);
        this.continueBtn.onClick(this::requestContinue);
        this.titleBtn.onClick(() -> {
            if (!this.committed() && this.onGoTitle != null) {
                this.onGoTitle.run();
            }
        });
        this.rulesBtn.onClick(() -> {
            if (!this.committed() && this.onShowRules != null) {
                this.onShowRules.run();
            }
        });
        this.bind(37, "previous", () -> this.browse(-1));
        this.bind(65, "previousA", () -> this.browse(-1));
        this.bind(39, "next", () -> this.browse(1));
        this.bind(68, "nextD", () -> this.browse(1));
        this.bind(10, "confirm", this::confirmChoice);
        this.updatePreview(false);
        this.refreshContinue();
    }

    private void bind(int n, String string, final Runnable runnable) {
        this.getInputMap(2).put(KeyStroke.getKeyStroke(n, 0), string);
        this.getActionMap().put(string, new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                if (HeroSelectPanel.this.isShowing()) {
                    runnable.run();
                }
            }
        });
    }

    private boolean committed() {
        return this.chosen != null || this.loadChosen;
    }

    void browse(int n) {
        if (this.committed()) {
            return;
        }
        this.index = Math.floorMod(this.index + n, this.kinds.length);
        this.updatePreview(true);
        Sound.heroBrowse();
    }

    private void updatePreview(boolean bl) {
        this.stage.select(this.kinds[this.index], bl);
        this.details.setHero(this.kinds[this.index], this.previews[this.index]);
        this.repaint();
    }

    private void confirmChoice() {
        if (this.committed()) {
            return;
        }
        this.chosen = this.kinds[this.index];
        this.setControlsEnabled(false);
        this.stage.confirm();
        Sound.heroConfirm();
        CountDownLatch countDownLatch = this.latch;
        int n = Settings.pickDelayMs < 100 ? Settings.pickDelayMs : 4000;
        this.finishTimer = new Timer(Math.max(0, n), actionEvent -> {
            this.stage.finish();
            this.repaint();
            countDownLatch.countDown();
        });
        this.finishTimer.setRepeats(false);
        this.finishTimer.start();
        this.repaint();
    }

    private void setControlsEnabled(boolean bl) {
        this.previous.setEnabled(bl);
        this.next.setEnabled(bl);
        this.confirm.setEnabled(bl);
        this.continueBtn.setEnabled(bl);
        this.titleBtn.setEnabled(bl);
        this.rulesBtn.setEnabled(bl);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        SceneArt.paint(graphics2D, "selection-stage", this.getWidth(), this.getHeight());
        this.stage.paint(graphics2D, this.getWidth(), this.getHeight());
        Theme.text(graphics2D, "\u9009\u62e9\u4f60\u7684\u89d2\u8272", 36, 49, Theme.bold(29), Theme.TEXT);
        Theme.text(graphics2D, "\u5de6\u53f3\u5207\u6362 \u00b7 Enter \u786e\u8ba4\u542f\u7a0b", 38, 77, Theme.plain(14), Theme.TEXT_DIM);
        Rectangle rectangle = this.stage.portraitBounds(this.getWidth(), this.getHeight());
        int n = rectangle.x + rectangle.width / 2;
        int n2 = rectangle.y + rectangle.height;
        Theme.textCenterShadow(graphics2D, this.kinds[this.index].cn, n, n2 + 34, Theme.bold(25), Theme.TEXT);
        for (int i = 0; i < this.kinds.length; ++i) {
            int n3 = n - (this.kinds.length - 1) * 13 / 2 + i * 13;
            graphics2D.setColor(i == this.index ? Theme.GOLD : Theme.alpha(Theme.TEXT, 95));
            graphics2D.fillPolygon(new int[]{n3, n3 + 3, n3, n3 - 3}, new int[]{n2 + 43, n2 + 46, n2 + 49, n2 + 46}, 4);
        }
        graphics2D.dispose();
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        double d = this.stage.fade();
        if (d <= 0.0) {
            return;
        }
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        graphics2D.setColor(new Color(5, 8, 14, (int)(255.0 * d)));
        graphics2D.fillRect(0, 0, this.getWidth(), this.getHeight());
        graphics2D.dispose();
    }

    @Override
    public void doLayout() {
        int n = this.getWidth();
        int n2 = this.getHeight();
        this.footer.setBounds(0, n2 - 56, n, 50);
        this.details.setBounds((int)((double)n * 0.65), 106, Math.max(250, (int)((double)n * 0.35) - 30), n2 - 184);
        Rectangle rectangle = this.stage.portraitBounds(n, n2);
        int n3 = rectangle.x + rectangle.width / 2;
        int n4 = rectangle.y + rectangle.height;
        int n5 = Math.min(240, (int)((double)n * 0.22));
        this.previous.setBounds(n3 - n5, rectangle.y + rectangle.height / 2 - 25, 60, 54);
        this.next.setBounds(n3 + n5 - 60, rectangle.y + rectangle.height / 2 - 25, 60, 54);
        this.confirm.setBounds(n3 - 112, n4 + 58, 224, 44);
    }

    boolean tickFx(double d) {
        if (!this.isShowing() && !this.stage.moving()) {
            return false;
        }
        this.stage.tick(d);
        this.repaint();
        return true;
    }

    void refreshContinue() {
        SaveGame saveGame = SaveGame.load();
        this.continueBtn.setVisible(saveGame != null);
        if (saveGame != null) {
            this.continueBtn.setLabel(saveGame.summary());
            this.continueBtn.fitPreferredSize();
        }
        this.soundBtn.refresh();
        this.footer.revalidate();
        this.footer.repaint();
    }

    void reset() {
        if (this.finishTimer != null) {
            this.finishTimer.stop();
            this.finishTimer = null;
        }
        this.chosen = null;
        this.loadChosen = false;
        this.latch = new CountDownLatch(1);
        this.stage.reset();
        this.setControlsEnabled(true);
        this.updatePreview(false);
        this.refreshContinue();
    }

    Start awaitStart() {
        try {
            this.latch.await();
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
        return this.loadChosen ? new Start(null, true) : new Start(this.chosen, false);
    }

    HeroKind awaitChoice() {
        return this.awaitStart().kind;
    }

    void requestContinue() {
        if (this.committed()) {
            return;
        }
        this.loadChosen = true;
        this.setControlsEnabled(false);
        this.latch.countDown();
    }

    boolean robotStep() {
        return this.robotStep(0);
    }

    boolean robotStep(int n) {
        if (this.committed() || n < 0 || n >= this.kinds.length) {
            return false;
        }
        if (this.index != n) {
            this.index = n;
            this.updatePreview(false);
        }
        BattlePanel.click(this.confirm);
        return true;
    }

    boolean robotContinue() {
        if (this.committed() || !this.continueBtn.isVisible()) {
            return false;
        }
        BattlePanel.click(this.continueBtn);
        return true;
    }

    boolean robotGoTitle() {
        if (this.committed() || !this.titleBtn.isVisible() || !this.titleBtn.isEnabled()) {
            return false;
        }
        BattlePanel.click(this.titleBtn);
        return true;
    }

    void setOnShowRules(Runnable runnable) {
        this.onShowRules = runnable;
    }

    void setOnGoTitle(Runnable runnable) {
        this.onGoTitle = runnable;
    }

    FancyButton continueButton() {
        return this.continueBtn;
    }

    FancyButton titleButton() {
        return this.titleBtn;
    }

    FancyButton rulesButton() {
        return this.rulesBtn;
    }

    FancyButton soundButton() {
        return this.soundBtn.component();
    }

    FancyButton previousButton() {
        return this.previous;
    }

    FancyButton nextButton() {
        return this.next;
    }

    FancyButton confirmButton() {
        return this.confirm;
    }

    HeroKind selectedKind() {
        return this.kinds[this.index];
    }

    int heroCount() {
        return this.kinds.length;
    }

    HeroDetailsPanel detailsForTest() {
        return this.details;
    }

    SelectionStage stageForTest() {
        return this.stage;
    }

    boolean readyForTest() {
        return this.latch.getCount() == 0L;
    }

    static Color heroAccent(HeroKind heroKind) {
        switch (heroKind) {
            case MAGNATE: {
                return Theme.GOLD;
            }
            case KNIGHT: {
                return Theme.BLOCK;
            }
            case BEGGAR: {
                return Theme.POISON;
            }
            case HIGH_PRIEST: {
                return Theme.WEAKEN;
            }
        }
        return Theme.PLAYER;
    }

    static final class Start {
        final HeroKind kind;
        final boolean load;

        Start(HeroKind heroKind, boolean bl) {
            this.kind = heroKind;
            this.load = bl;
        }
    }
}

