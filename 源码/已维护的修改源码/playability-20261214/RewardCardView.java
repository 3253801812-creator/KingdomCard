/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.CardFace;
import cardgame.CardLibrary;
import cardgame.Sound;
import cardgame.Theme;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;

final class RewardCardView
extends JComponent {
    private final Card card;
    private boolean hover;

    RewardCardView(Card card, final Runnable runnable) {
        this.card = card;
        this.setOpaque(false);
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.setToolTipText("<html><body style='width:300px'>" + card.fullText() + "</body></html>");
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent mouseEvent) {
                RewardCardView.this.hover = true;
                RewardCardView.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent mouseEvent) {
                RewardCardView.this.hover = false;
                RewardCardView.this.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (javax.swing.SwingUtilities.isRightMouseButton(mouseEvent) && RewardCardView.this.contains(mouseEvent.getPoint())) {
                    CardDetails.show(RewardCardView.this,card,"");
                    return;
                }
                if (RewardCardView.this.isEnabled() && mouseEvent.getButton() == 1 && RewardCardView.this.contains(mouseEvent.getPoint())) {
                    Sound.uiStone();
                    runnable.run();
                }
            }
        });
    }

    Card card() {
        return this.card;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Theme.aa(graphics2D);
        int n = this.hover ? 9 : 15;
        int n2 = this.getWidth() - n * 2;
        int n3 = this.getHeight() - 30;
        if (this.hover) {
            Theme.glow(graphics2D, n, 12, n2, n3, 5, Theme.rarityColor(CardLibrary.rarity(this.card)), 9);
        }
        CardFace.paint(graphics2D, this.card, n, this.hover ? 6 : 14, n2, n3);
        graphics2D.dispose();
    }
}

