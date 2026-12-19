/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Potion;
import cardgame.PotionArt;
import cardgame.Relic;
import cardgame.RelicArt;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;
import javax.swing.JComponent;

final class RewardRow
extends JComponent {
    private final Kind kind;
    private String title = "";
    private String detail = "";
    private Potion potion;
    private List<Relic> relicChoices = Collections.emptyList();
    private boolean hover;
    private Runnable action;

    RewardRow(Kind kind) {
        this.kind = kind;
        this.setOpaque(false);
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent mouseEvent) {
                RewardRow.this.hover = true;
                RewardRow.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                RewardRow.this.hover = false;
                RewardRow.this.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (RewardRow.this.isEnabled() && mouseEvent.getButton() == 1 && RewardRow.this.contains(mouseEvent.getPoint()) && RewardRow.this.action != null) {
                    Sound.uiStone();
                    RewardRow.this.action.run();
                }
            }
        });
    }

    void present(String string, String string2, Potion potion, boolean bl, Runnable runnable) {
        this.title = string;
        this.detail = string2;
        this.potion = potion;
        this.action = runnable;
        this.setEnabled(bl);
        this.setToolTipText(string + "\uff1a" + string2);
        this.setCursor(Cursor.getPredefinedCursor(bl ? 12 : 0));
        this.repaint();
    }

    Kind kind() {
        return this.kind;
    }

    void setRelicChoices(List<Relic> list) {
        this.relicChoices = list == null ? Collections.emptyList() : list;
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        boolean bl = this.isEnabled();
        Color color = bl ? new Color(this.hover ? 3570302 : 2447198) : new Color(2437432);
        Theme.roundVGradient(graphics2D, 2, 2, n - 5, n2 - 5, 16, Theme.mix(color, Color.WHITE, 0.12), Theme.mix(color, Color.BLACK, 0.2));
        Theme.roundOutline(graphics2D, 2, 2, n - 5, n2 - 5, 16, bl ? new Color(this.hover ? 13157532 : 5609626) : Theme.BORDER_SOFT, this.hover && bl ? 2.5f : 1.5f);
        this.paintIcon(graphics2D, 20, (n2 - 48) / 2);
        int n3 = 86;
        Theme.text(graphics2D, Theme.ellipsize(graphics2D, this.title, Theme.bold(23), n - n3 - 24), n3, n2 / 2 - 3, Theme.bold(23), bl ? Theme.TEXT : Theme.TEXT_FAINT);
        Theme.text(graphics2D, Theme.ellipsize(graphics2D, this.detail, Theme.plain(14), n - n3 - 24), n3, n2 / 2 + 22, Theme.plain(14), bl ? new Color(11981522) : Theme.TEXT_FAINT);
        graphics2D.dispose();
    }

    private void paintIcon(Graphics2D graphics2D, int n, int n2) {
        if (this.kind == Kind.POTION && PotionArt.image(this.potion, 52) != null) {
            graphics2D.drawImage((Image)PotionArt.image(this.potion, 52), n - 2, n2 - 2, null);
        } else if (this.kind == Kind.GOLD) {
            for (int i = 0; i < 3; ++i) {
                int n3 = n + 4 + i * 9;
                int n4 = n2 + 17 - i % 2 * 9;
                graphics2D.setColor(new Color(9263389));
                graphics2D.fillOval(n3 - 2, n4 - 2, 29, 23);
                graphics2D.setColor(Theme.GOLD);
                graphics2D.fillOval(n3, n4, 25, 19);
                graphics2D.setColor(new Color(11893027));
                graphics2D.drawOval(n3 + 4, n4 + 3, 17, 12);
            }
        } else if (this.kind == Kind.CARD) {
            Theme.roundFill(graphics2D, n + 2, n2 + 8, 31, 40, 4, new Color(7375764));
            Theme.roundFill(graphics2D, n + 14, n2 + 2, 31, 40, 4, new Color(13682085));
            Theme.roundFill(graphics2D, n + 18, n2 + 7, 23, 29, 2, new Color(3951958));
            Theme.textCenter(graphics2D, "\u25c6", n + 30, n2 + 29, Theme.bold(18), Theme.GOLD);
        } else if (this.kind == Kind.POTION) {
            Theme.roundFill(graphics2D, n + 10, n2 + 15, 29, 31, 10, Theme.WEAKEN);
            Theme.roundFill(graphics2D, n + 18, n2 + 3, 13, 18, 3, new Color(11257037));
            Theme.roundFill(graphics2D, n + 16, n2, 17, 9, 3, new Color(10385746));
        } else if (this.kind == Kind.RELIC && !this.relicChoices.isEmpty()) {
            for (int i = Math.min(2, this.relicChoices.size() - 1); i >= 0; --i) {
                BufferedImage bufferedImage = RelicArt.image(this.relicChoices.get(i), 40);
                if (bufferedImage == null) continue;
                graphics2D.drawImage((Image)bufferedImage, n + i * 6, n2 + 5 - i * 3, null);
            }
        } else {
            Theme.textCenter(graphics2D, "\u2726", n + 25, n2 + 34, Theme.bold(40), Theme.GOLD);
        }
    }

    static enum Kind {
        GOLD,
        CARD,
        POTION,
        RELIC;

    }
}

