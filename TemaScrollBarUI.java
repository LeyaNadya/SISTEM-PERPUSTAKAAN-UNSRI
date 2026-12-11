package ui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;

/** Bilah gulir datar dengan warna palet lembut. */
public class TemaScrollBarUI extends BasicScrollBarUI {

    public static ComponentUI createUI(JComponent c) {
        return new TemaScrollBarUI();
    }

    private static JButton kosong() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return kosong();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return kosong();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        g.setColor(Tema.PALET_PASTEL);
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        g.setColor(isDragging ? Tema.PALET_PINK : Tema.PALET_UNGU);
        g.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
    }
}
