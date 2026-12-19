package cardgame;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** A read-only inspection window. A modal owner prevents hotkeys reaching the game. */
final class CardDetails {
    static void escape(JDialog d) {
        d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        d.getRootPane().registerKeyboardAction(e->d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
    static JLabel text(String s, int size, Color color) {
        JLabel label=new JLabel(s);
        label.setFont(Theme.bold(size));label.setForeground(color);
        return label;
    }
    static void show(CardView v) {
        show(v,v.card(),v.context);
    }
    static void show(JComponent v,Card c,String context) {
        Window owner=SwingUtilities.getWindowAncestor(v);
        if (owner==null || !v.isShowing()) return;

        JDialog d=new JDialog(owner,"卡牌详情",Dialog.ModalityType.DOCUMENT_MODAL);
        escape(d);
        JPanel root=new JPanel(new BorderLayout(26,0));
        root.setBackground(Theme.BG_BOTTOM);
        root.setBorder(new EmptyBorder(24,24,24,24));
        JComponent face=new JComponent(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                Theme.aa(g2);CardFace.paint(g2,c,0,0,236,320);g2.dispose();
            }
        };
        face.setPreferredSize(new Dimension(240,324));
        root.add(face,BorderLayout.WEST);
        JPanel info=new JPanel(new BorderLayout(0,10)); info.setOpaque(false);
        JPanel header=new JPanel(new GridLayout(0,1,0,1));header.setOpaque(false);
        header.add(text(c.name,25,Theme.TEXT));
        header.add(text(CardLibrary.rarity(c).cn+"  ·  "+c.type.cn+
            (c.battleTemporary?"  ·  本场临时":"")+(c.destroysOnUse()?"  ·  用后销毁":""),15,Theme.GOLD));
        info.add(header,BorderLayout.NORTH);
        JTextArea body=new JTextArea(c.effectText()+(context.isBlank()?"":"\n\n"+context));
        body.setHighlighter(null);body.setFocusable(false);body.setLineWrap(true);body.setWrapStyleWord(false);body.setEditable(false);
        body.setBackground(Theme.BG_BOTTOM);body.setForeground(Theme.TEXT);body.setFont(Theme.plain(17));
        body.setCaretPosition(0);
        JScrollPane scroll=new JScrollPane(body);scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(365,180)); info.add(scroll,BorderLayout.CENTER);
        FancyButton done=new FancyButton("返回   Esc",FancyButton.Kind.GHOST);
        done.setPreferredSize(new Dimension(132,40));done.onClick(d::dispose);
        JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));foot.setOpaque(false);foot.add(done);
        info.add(foot,BorderLayout.SOUTH);root.add(info,BorderLayout.CENTER);
        d.setContentPane(root);d.pack();d.setLocationRelativeTo(owner);d.setVisible(true);
    }
}
