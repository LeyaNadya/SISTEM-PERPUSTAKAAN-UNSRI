package ui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;

/** Kotak pilihan datar: persegi, satu garis tepi, dan panah sederhana. */
public class KotakComboUI extends BasicComboBoxUI {

    public static ComponentUI createUI(JComponent c) {
        return new KotakComboUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        comboBox.setBorder(new LineBorder(Tema.GARIS));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(Tema.TEKS);
        comboBox.setFont(Tema.FONT);
    }

    @Override
    protected JButton createArrowButton() {
        JButton b = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(isEnabled() ? Color.WHITE : Tema.NONAKTIF_LATAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.GARIS_LEMBUT);
                g2.drawLine(0, 4, 0, getHeight() - 5);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? Tema.TEKS : Tema.NONAKTIF_TEKS);
                int x = getWidth() / 2;
                int y = getHeight() / 2;
                g2.drawLine(x - 4, y - 2, x, y + 2);
                g2.drawLine(x, y + 2, x + 4, y - 2);
                g2.dispose();
            }
        };
        b.setBorder(null);
        b.setFocusable(false);
        b.setPreferredSize(new Dimension(30, 0));
        return b;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        g.setColor(comboBox.isEnabled() ? Color.WHITE : Tema.NONAKTIF_LATAR);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup p = (BasicComboPopup) super.createPopup();
        p.setBorder(new LineBorder(Tema.GARIS));
        return p;
    }
}
