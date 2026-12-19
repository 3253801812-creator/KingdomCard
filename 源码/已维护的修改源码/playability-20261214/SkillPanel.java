/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.BattlePanel;
import cardgame.Bellwether;
import cardgame.Hero;
import cardgame.PanelFrame;
import cardgame.SkillInfo;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

final class SkillPanel
extends JPanel {
    private static final int PAD = 10;
    private static final int ROW_PAD_X = 14;
    private static final int NAME_H = 20;
    private static final int LINE_H = 17;
    private static final int GAP = 7;
    private Hero hero;
    private Runnable listener;
    private final List<Rectangle> rowRects = new ArrayList<Rectangle>();
    private int activeRow = -1;
    private boolean activeUsable;
    private boolean selectingSkill;
    private int hoverRow = -1;
    private BattlePanel.Mode mode = BattlePanel.Mode.IDLE;

    SkillPanel() {
        this.setOpaque(false);
        this.setLayout(null);
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseClicked(MouseEvent mouseEvent) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(mouseEvent) && (SkillPanel.this.selectingSkill || SkillPanel.this.mode == BattlePanel.Mode.PLAY && SkillPanel.this.activeUsable) && SkillPanel.this.rowAt(mouseEvent.getY()) == SkillPanel.this.activeRow && SkillPanel.this.listener != null) {
                    SkillPanel.this.listener.run();
                }
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                SkillPanel.this.setHover(-1);
            }
        });
        this.addMouseMotionListener(new MouseAdapter(){

            @Override
            public void mouseMoved(MouseEvent mouseEvent) {
                int n = SkillPanel.this.rowAt(mouseEvent.getY());
                SkillPanel.this.setHover(SkillPanel.this.activeUsable && n == SkillPanel.this.activeRow ? n : -1);
            }
        });
    }

    void setMode(BattlePanel.Mode mode) {
        this.mode = mode;
        this.refresh();
    }

    void setSelectingSkill(boolean bl) {
        this.selectingSkill = bl;
        this.refresh();
    }

    void setListener(Runnable runnable) {
        this.listener = runnable;
    }

    void setHero(Hero hero) {
        this.hero = hero;
        this.rowRects.clear();
        this.hoverRow = -1;
        this.refresh();
    }

    void refresh() {
        this.recomputeUsable();
        this.repaint();
    }

    private void recomputeUsable() {
        this.activeUsable = this.selectingSkill || this.hero != null && this.hero.canUseSkill() && this.hero.skillBlockedReason() == null && this.mode == BattlePanel.Mode.PLAY;
    }

    boolean activeUsable() {
        return this.activeUsable;
    }

    int rowCountForTest() {
        this.ensureRows();
        return this.rowRects.size();
    }

    Rectangle passiveRowRect(String string) {
        this.ensureRows();
        if (this.hero != null) {
            List<SkillInfo> list = this.hero.skills();
            for (int i = 0; i < list.size() && i < this.rowRects.size(); ++i) {
                if (list.get((int)i).active || !list.get((int)i).name.equals(string)) continue;
                return new Rectangle(this.rowRects.get(i));
            }
        }
        return new Rectangle();
    }

    Rectangle activeRowRect() {
        this.ensureRows();
        if (this.activeRow < 0 || this.activeRow >= this.rowRects.size()) {
            return new Rectangle();
        }
        return this.rowRects.get(this.activeRow);
    }

    private void ensureRows() {
        if (this.rowRects.isEmpty() && this.getWidth() > 0 && this.getHeight() > 0) {
            this.layoutRows(this.getWidth(), this.getHeight(), null);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        if (n < 80 || n2 < 60) {
            this.rowRects.clear();
            this.activeRow = -1;
            graphics2D.dispose();
            return;
        }
        this.layoutRows(n, n2, graphics2D);
        this.recomputeUsable();
        Theme.roundFill(graphics2D, 10, 4, n - 20, n2 - 8, 14, Theme.alpha(Theme.PANEL, 208));
        Theme.roundOutline(graphics2D, 10, 4, n - 20, n2 - 8, 14, Theme.BORDER_SOFT, 1.0f);
        PanelFrame.paint(graphics2D, 10, 4, n - 20, n2 - 8, Theme.WEAKEN, PanelFrame.Style.RUNE);
        int n3 = 24;
        int n4 = 28;
        Theme.text(graphics2D, (String)(this.hero == null ? "技能" : "技能 · " + this.hero.name), n3, n4 - 8, Theme.bold(15), Theme.GOLD);
        if (this.hero == null) {
            graphics2D.dispose();
            return;
        }
        String string = this.hero.skillBlockedReason();
        List<SkillInfo> list = this.hero.skills();
        for (int i = 0; i < this.rowRects.size() && i < list.size(); ++i) {
            int n5;
            boolean bl;
            SkillInfo skillInfo = list.get(i);
            Rectangle rectangle = this.rowRects.get(i);
            boolean bl2 = bl = skillInfo.active && this.activeUsable;
            if (skillInfo.active) {
                n5 = this.hoverRow == i && bl ? 1 : 0;
                Theme.roundFill(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 10, n5 != 0 ? Theme.alpha(Theme.GOLD, 46) : Theme.alpha(Theme.GOLD, 16));
                Theme.roundOutline(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 10, bl ? Theme.alpha(Theme.GOLD, 210) : Theme.alpha(Theme.BORDER, 150), bl ? 1.6f : 1.0f);
            } else {
                Theme.roundFill(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 10, Theme.alpha(Theme.PANEL_HI, 150));
                Theme.roundOutline(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, 10, Theme.alpha(Theme.BORDER_SOFT, 170), 1.0f);
            }
            n5 = 46;
            int n6 = rectangle.y + 7;
            Theme.roundFill(graphics2D, rectangle.x + 9, n6, n5, 17, 8, skillInfo.active ? Theme.alpha(Theme.GOLD, bl ? 200 : 90) : Theme.alpha(Theme.TYPE_FUNCTION, 150));
            FontMetrics fontMetrics = graphics2D.getFontMetrics(Theme.plain(11));
            Theme.textCenter(graphics2D, skillInfo.tag(), rectangle.x + 9 + n5 / 2, n6 + fontMetrics.getAscent() / 2 + 5, Theme.plain(11), skillInfo.active && bl ? Theme.BG_TOP : Theme.TEXT);
            Color color = skillInfo.active ? (bl ? Theme.GOLD : Theme.TEXT_FAINT) : Theme.TEXT;
            Theme.text(graphics2D, skillInfo.name, rectangle.x + 9 + n5 + 10, n6 + 13, Theme.bold(15), color);
            List<String> list2 = this.wrappedLines(graphics2D, skillInfo, rectangle.width - 24);
            int n7 = n6 + 20 + 14;
            for (int j = 0; j < list2.size(); ++j) {
                Theme.text(graphics2D, list2.get(j), rectangle.x + 12, n7 + j * 17, Theme.plain(12), Theme.TEXT_DIM);
            }
            if (!skillInfo.active) continue;
            Object object = this.selectingSkill ? "再次点击或按 Esc 取消" : (skillInfo.auto ? "阶段开始前选择发动" : (string != null ? string : (bl ? this.hero.skillUsesText() + " · 点这里发动" : this.hero.skillUsesText())));
            Theme.textRight(graphics2D, Theme.ellipsize(graphics2D, (String)object, Theme.plain(11), rectangle.width - 24), rectangle.x + rectangle.width - 10, rectangle.y + rectangle.height - 9, Theme.plain(11), bl ? Theme.GOLD : Theme.TEXT_FAINT);
        }
        graphics2D.dispose();
    }

    private void layoutRows(int n, int n2, Graphics2D graphics2D) {
        this.rowRects.clear();
        this.activeRow = -1;
        if (this.hero == null || n < 80 || n2 < 60) {
            return;
        }
        Graphics2D graphics2D2 = graphics2D;
        BufferedImage bufferedImage = null;
        if (graphics2D2 == null) {
            bufferedImage = new BufferedImage(1, 1, 1);
            graphics2D2 = bufferedImage.createGraphics();
        }
        int n3 = n - 32 - 24;
        int n4 = 34;
        List<SkillInfo> list = this.hero.skills();
        for (int i = 0; i < list.size(); ++i) {
            int n5;
            int n6;
            SkillInfo skillInfo = list.get(i);
            
            if (n4 + (n6 = 32 + (n5 = this.wrappedLines(graphics2D2, skillInfo, n3).size()) * 17 + (skillInfo.active ? 24 : 6)) > n2 - 12) break;
            if (skillInfo.active) this.activeRow=i;
            this.rowRects.add(new Rectangle(16, n4, n - 32, n6));
            n4 += n6 + 7;
        }
        if (bufferedImage != null) {
            graphics2D2.dispose();
        }
    }

    private List<String> wrappedLines(Graphics2D graphics2D, SkillInfo skillInfo, int n) {
        String string = skillInfo.desc;
        if (this.hero instanceof Bellwether && skillInfo.active) {
            string = "弃 1 张牌跳过当前阶段，每回合限 2 次。\n跳过摸牌：从弃牌堆取回 2 张\n跳过出牌：清一种负面，回复 8 血\n跳过弃牌：查看牌堆顶 2 张，可弃掉";
        }
        List<String> list = Theme.wrap(graphics2D, string, Theme.plain(12), n);
        int n2 = 5;
        if (list.size() > n2) {
            list = new ArrayList<String>(list.subList(0, n2));
            list.set(n2 - 1, list.get(n2 - 1) + "…");
        }
        return list;
    }

    private void setHover(int n) {
        if (this.hoverRow == n) {
            return;
        }
        this.hoverRow = n;
        this.setCursor(Cursor.getPredefinedCursor(n >= 0 ? 12 : 0));
        this.repaint();
    }

    private int rowAt(int n) {
        this.ensureRows();
        for (int i = 0; i < this.rowRects.size(); ++i) {
            Rectangle rectangle = this.rowRects.get(i);
            if (n < rectangle.y || n >= rectangle.y + rectangle.height) continue;
            return i;
        }
        return -1;
    }
}
