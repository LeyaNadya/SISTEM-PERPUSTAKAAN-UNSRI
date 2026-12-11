package ui;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/** Tombol datar dengan palet warna sistem (#8B8BFF untuk utama, #FFD2E4/#FD5699 untuk sekunder). */
public class TemaButtonUI extends BasicButtonUI {

    public static ComponentUI createUI(JComponent c) {
        return new TemaButtonUI();
    }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setFocusPainted(false);
        b.setFont(Tema.FONT_TEBAL);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
    }

    private static boolean primer(AbstractButton b) {
        return Boolean.TRUE.equals(b.getClientProperty("primer"));
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        boolean aktif = b.isEnabled();
        boolean tekan = b.getModel().isPressed();
        boolean sorot = b.getModel().isRollover();
        Color latar;
        Color garis;
        if (!aktif) {
            latar = Tema.NONAKTIF_LATAR;
            garis = Tema.GARIS_LEMBUT;
        } else if (primer(b)) {
            latar = tekan ? new Color(0x6D6DE6) : sorot ? Tema.PALET_PINK : Tema.UTAMA;
            garis = latar;
        } else {
            latar = tekan ? Tema.PALET_PEACH : sorot ? Tema.PALET_PASTEL : Color.WHITE;
            garis = Tema.PALET_UNGU;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(latar);
        g2.fillRect(0, 0, c.getWidth(), c.getHeight());
        g2.setColor(garis);
        g2.drawRect(0, 0, c.getWidth() - 1, c.getHeight() - 1);
        if (b.hasFocus() && aktif) {
            g2.setColor(primer(b) ? Color.WHITE : Tema.PALET_PINK);
            g2.drawRect(3, 3, c.getWidth() - 7, c.getHeight() - 7);
        }
        g2.dispose();
        super.paint(g, c);
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle teks, String isi) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(b.getFont());
        g2.setColor(!b.isEnabled() ? Tema.NONAKTIF_TEKS : primer(b) ? Color.WHITE : Tema.TEKS);
        g2.drawString(isi, teks.x, teks.y + g2.getFontMetrics().getAscent());
        g2.dispose();
    }

    @Override
    protected void paintFocus(Graphics g, AbstractButton b, Rectangle view, Rectangle text, Rectangle icon) {
        // fokus digambar pada paint()
    }
}
