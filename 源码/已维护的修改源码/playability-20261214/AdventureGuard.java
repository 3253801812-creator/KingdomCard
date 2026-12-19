package cardgame;

import java.awt.*;
import javax.swing.*;
import java.nio.file.*;
import java.io.IOException;

final class AdventureGuard {
    // Only called for a new run, before HeroSelectPanel releases the start latch.
    static boolean confirm(Component parent, HeroKind kind) {
        SaveGame save=SaveGame.load();
        Window owner=SwingUtilities.getWindowAncestor(parent);
        JDialog d=new JDialog(owner,"开始新冒险",Dialog.ModalityType.DOCUMENT_MODAL);
        CardDetails.escape(d);
        JPanel root=new JPanel(new BorderLayout(0,18));
        root.setBackground(Theme.BG_BOTTOM);
        root.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        root.add(CardDetails.text("以"+kind.cn+"开始新冒险？",23,Theme.TEXT),BorderLayout.NORTH);
        JPanel body=new JPanel(new GridLayout(0,1,0,7)); body.setOpaque(false);
        body.add(CardDetails.text(save==null?"发现无法读取的旧存档。":"当前进度  ·  "+save.kind.cn+"  ·  "+(save.node>=0?"节点 "+Math.min(12,save.node+1)+"/12":"第 "+save.stage+" 关")+"  ·  生命 "+save.hp+" / "+save.maxHp,16,Theme.GOLD));
        body.add(CardDetails.text("新冒险将覆盖当前进度。旧存档会先备份到同一目录。",15,Theme.TEXT_DIM));
        body.add(CardDetails.text("仅保留最近一次开新局前的备份。",14,Theme.TEXT_DIM));
        root.add(body,BorderLayout.CENTER);
        boolean[] ok={false};
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));buttons.setOpaque(false);
        FancyButton cancel=new FancyButton("返回选角  Esc",FancyButton.Kind.GHOST);
        FancyButton go=new FancyButton("备份并启程",FancyButton.Kind.PRIMARY);
        cancel.setPreferredSize(new Dimension(148,43));go.setPreferredSize(new Dimension(155,43));
        cancel.onClick(d::dispose);
        go.onClick(()->{
            try {
                backup(SaveGame.file().toPath());
                ok[0]=true;d.dispose();
            } catch(IOException | SecurityException failed) {
                JOptionPane.showMessageDialog(d,"旧存档备份失败，已保留当前进度。请检查目录写入权限或磁盘空间。","无法开始新冒险",JOptionPane.WARNING_MESSAGE);
            }
        });
        buttons.add(cancel);buttons.add(go);root.add(buttons,BorderLayout.SOUTH);
        d.setContentPane(root);d.pack();d.setLocationRelativeTo(owner);d.setVisible(true);
        return ok[0];
    }
    static void backup(Path file) throws IOException {
        Path p=file.toAbsolutePath();
        Path target=p.resolveSibling(p.getFileName()+".previous");
        Path pending=Files.createTempFile(p.getParent(),"run-backup-",".tmp");
        try {
            Files.copy(p,pending,StandardCopyOption.REPLACE_EXISTING);
            if (Files.size(pending)==0 || Files.mismatch(p,pending)!=-1) throw new IOException("Invalid backup");
            try {
                Files.move(pending,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(pending,target,StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(pending); }
    }
}
