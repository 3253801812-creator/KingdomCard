package cardgame;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;

final class PileBrowser extends JPanel {
    private static final String[] NAMES={"抽牌堆","弃牌堆","牌库"};
    final List<List<Card>> piles;
    final FancyButton[] tabs=new FancyButton[3], filters=new FancyButton[4];
    final JTextField query=new JTextField(12);
    final JLabel count=CardDetails.text("",15,Theme.TEXT_DIM);
    final JPanel display=new JPanel(new BorderLayout());
    int page,filter;
    private static JPanel row() {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,3));p.setOpaque(false);return p;
    }
    private static FancyButton button(String name,int width,Runnable fn) {
        FancyButton b=new FancyButton(name,FancyButton.Kind.GHOST);
        b.setPreferredSize(new Dimension(width,37));b.onClick(fn);return b;
    }
    PileBrowser(Actor hero,int start,Runnable close) {
        super(new BorderLayout(0,8));setBackground(Theme.BG_BOTTOM);
        setBorder(BorderFactory.createEmptyBorder(12,14,14,14));
        piles=List.of(hero.drawPileView(),hero.discardPileView(),hero.masterDeckView());
        page=start;
        JPanel header=new JPanel(new BorderLayout());header.setOpaque(false);
        JPanel top=row(),tools=row();
        for(int i=0;i<tabs.length;i++) {
            int index=i;
            tabs[i]=button(NAMES[i]+"  "+piles.get(i).size(),146,()->{page=index;refresh();});
            top.add(tabs[i]);
        }
        top.add(Box.createHorizontalStrut(218));
        top.add(button("返回  Esc",132,close));
        header.add(top,BorderLayout.NORTH);
        for(int i=0;i<filters.length;i++){
            int index=i;
            filters[i]=button(i==0?"全部":CardType.values()[i-1].cn,84,()->{filter=index;refresh();});
            tools.add(filters[i]);
        }
        tools.add(CardDetails.text("  牌名 / 编号",15,Theme.TEXT_DIM));
        query.setBackground(Theme.PANEL);query.setForeground(Theme.TEXT);
        query.setCaretColor(Theme.GOLD);query.setFont(Theme.plain(16));
        query.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),BorderFactory.createEmptyBorder(5,9,5,9)));
        query.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){refresh();}
            public void removeUpdate(DocumentEvent e){refresh();}
            public void changedUpdate(DocumentEvent e){refresh();}
        });
        tools.add(query);tools.add(button("重置",76,()->{filter=0;query.setText("");refresh();}));
        tools.add(count);
        header.add(tools,BorderLayout.SOUTH);
        add(header,BorderLayout.NORTH);
        display.setPreferredSize(new Dimension(872,460));
        add(display,BorderLayout.CENTER);
        add(CardDetails.text("  右键查看卡牌详情     ·     筛选不会改变牌堆顺序",14,Theme.TEXT_DIM),BorderLayout.SOUTH);
        refresh();
    }
    List<Card> matches() {
        String q=query.getText().strip();
        return piles.get(page).stream()
            .filter(c->filter==0||c.type==CardType.values()[filter-1])
            .filter(c->c.name.contains(q)||c.id.contains(q)).toList();
    }
    private void refresh() {
        for(int i=0;i<tabs.length;i++)tabs[i].setKind(i==page?FancyButton.Kind.PRIMARY:FancyButton.Kind.GHOST);
        for(int i=0;i<filters.length;i++)filters[i].setKind(i==filter?FancyButton.Kind.GOLD:FancyButton.Kind.GHOST);
        List<Card> cards=matches();
        count.setText(cards.size()+" / "+piles.get(page).size());
        JScrollPane scroll=CardDialog.grid(cards);
        JPanel grid=(JPanel)scroll.getViewport().getView();
        JPanel wrap=new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BG_BOTTOM);
        if(cards.isEmpty()){
            JLabel msg=CardDetails.text(piles.get(page).isEmpty()?NAMES[page]+"为空":"没有匹配的卡牌，试试重置筛选",18,Theme.TEXT_DIM);
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            wrap.add(msg,BorderLayout.CENTER);
        }else wrap.add(grid,BorderLayout.NORTH);
        scroll.setViewportView(wrap);
        display.removeAll();display.add(scroll);display.revalidate();display.repaint();
    }
    static void show(Component parent,Actor hero,int start) {
        Window owner=SwingUtilities.getWindowAncestor(parent);
        JDialog d=new JDialog(owner,"查看牌堆",Dialog.ModalityType.DOCUMENT_MODAL);
        CardDetails.escape(d);
        d.setContentPane(new PileBrowser(hero,start,d::dispose));d.pack();
        d.setLocationRelativeTo(owner);d.setVisible(true);
    }
}
