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
                if ((SkillPanel.this.selectingSkill || SkillPanel.this.mode == BattlePanel.Mode.PLAY && SkillPanel.this.activeUsable) && SkillPanel.this.rowAt(mouseEvent.getY()) == SkillPanel.this.activeRow && SkillPanel.this.listener != null) {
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
        Theme.text(graphics2D, (String)(this.hero == null ? "\u6280\u80fd" : "\u6280\u80fd \u00b7 " + this.hero.name), n3, n4 - 8, Theme.bold(15), Theme.GOLD);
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
            int n7 = n6 + 20 + 17;
            for (int j = 0; j < list2.size(); ++j) {
                Theme.text(graphics2D, list2.get(j), rectangle.x + 12, n7 + j * 17, Theme.plain(12), Theme.TEXT_DIM);
            }
            if (!skillInfo.active) continue;
            Object object = this.selectingSkill ? "\u518d\u6b21\u70b9\u51fb\u6b64\u6280\u80fd\u53d6\u6d88\u91ca\u653e" : (skillInfo.auto ? "\u9636\u6bb5\u5f00\u59cb\u524d\u9009\u62e9\u53d1\u52a8" : (string != null ? string : (bl ? this.hero.skillUsesText() + " \u00b7 \u70b9\u8fd9\u91cc\u53d1\u52a8" : this.hero.skillUsesText())));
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
        int n3 = n - 10 - 14 - 24;
        int n4 = 34;
        List<SkillInfo> list = this.hero.skills();
        for (int i = 0; i < list.size(); ++i) {
            int n5;
            int n6;
            SkillInfo skillInfo = list.get(i);
            if (skillInfo.active) {
                this.activeRow = i;
            }
            if (n4 + (n6 = 28 + (n5 = this.wrappedLines(graphics2D2, skillInfo, n3 - 18).size()) * 17 + (skillInfo.active ? 18 : 6)) > n2 - 12) break;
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
            string = "\u5f03 1 \u5f20\u724c\uff0c\u8df3\u8fc7\u5f53\u524d\u9636\u6bb5\u3002\n\u6478\u724c\uff1a\u53d6\u56de\u5f03\u724c\u5806 2 \u5f20\n\u51fa\u724c\uff1a\u6e05\u4e00\u79cd\u8d1f\u9762\uff0c\u56de\u590d 8 \u8840\n\u5f03\u724c\uff1a\u67e5\u770b\u724c\u5806\u9876 2 \u5f20\uff0c\u53ef\u5f03\u6389\n\u6bcf\u56de\u5408 2 \u6b21\uff1b\u8840\u91cf\u4f4e\u4e8e 40% \u65f6 3 \u6b21";
        }
        List<String> list = Theme.wrap(graphics2D, string, Theme.plain(12), n);
        int n2 = 5;
        if (list.size() > n2) {
            list = new ArrayList<String>(list.subList(0, n2));
            list.set(n2 - 1, list.get(n2 - 1) + "\u2026");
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

