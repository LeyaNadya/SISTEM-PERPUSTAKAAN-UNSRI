package ui;

import service.HasilValidasi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Komponen kecil bergaya datar yang dipakai berulang oleh panel. */
public final class Komponen {
    private Komponen() {
    }

    private static Border tepi(boolean fokus) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fokus ? Tema.TEKS : Tema.GARIS),
                Tema.kosong(8, 10, 8, 10));
    }

    private static void gambarPetunjuk(Graphics g, javax.swing.text.JTextComponent c, String petunjuk) {
        if (petunjuk == null || petunjuk.isEmpty() || !c.getText().isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Tema.TEKS_HINT);
        g2.setFont(c.getFont());
        java.awt.Insets in = c.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(petunjuk, in.left, in.top + fm.getAscent());
        g2.dispose();
    }

    private static void pasangFokus(javax.swing.text.JTextComponent c) {
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                c.setBorder(tepi(true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                c.setBorder(tepi(false));
            }
        });
    }

    /** Isian satu baris dengan teks petunjuk abu-abu saat kosong. */
    public static class KolomTeks extends JTextField {
        private final String petunjuk;

        public KolomTeks(String petunjuk) {
            this.petunjuk = petunjuk;
            setFont(Tema.FONT);
            setForeground(Tema.TEKS);
            setBackground(Color.WHITE);
            setBorder(tepi(false));
            setPreferredSize(new Dimension(300, 38));
            pasangFokus(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            gambarPetunjuk(g, this, petunjuk);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, 38);
        }
    }

    public static class KolomSandi extends JPasswordField {
        private final String petunjuk;

        public KolomSandi(String petunjuk) {
            this.petunjuk = petunjuk;
            setFont(Tema.FONT);
            setForeground(Tema.TEKS);
            setBackground(Color.WHITE);
            setBorder(tepi(false));
            setPreferredSize(new Dimension(300, 38));
            pasangFokus(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            gambarPetunjuk(g, this, petunjuk);
        }
    }

    public static class AreaTeks extends JTextArea {
        private final String petunjuk;

        public AreaTeks(String petunjuk, int baris) {
            super(baris, 20);
            this.petunjuk = petunjuk;
            setFont(Tema.FONT);
            setForeground(Tema.TEKS);
            setBorder(tepi(false));
            setLineWrap(true);
            setWrapStyleWord(true);
            pasangFokus(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            gambarPetunjuk(g, this, petunjuk);
        }
    }

    /** Tab datar: tab terpilih berlatar putih, tab lain berlatar abu-abu. */
    public static class TombolTab extends JButton {
        private boolean terpilih;

        public TombolTab(String teks) {
            super(teks);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(Tema.FONT);
            setPreferredSize(new Dimension(teks.length() * 8 + 48, 42));
        }

        public void setTerpilih(boolean t) {
            terpilih = t;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(terpilih ? Color.WHITE : Tema.HEADER_TABEL);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Tema.GARIS);
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setFont(terpilih ? Tema.FONT_TEBAL : Tema.FONT);
            g2.setColor(Tema.TEKS);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Butir menu pada menu samping atau menu atas. */
    public static class ItemMenu extends JButton {
        private boolean aktif;
        private boolean sorot;
        private final boolean rata;

        /** rata bernilai true untuk menu samping (teks rata kiri, latar penuh). */
        public ItemMenu(String teks, boolean rata) {
            super(teks);
            this.rata = rata;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(Tema.FONT_MENU);
            setFocusable(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sorot = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sorot = false;
                    repaint();
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            if (rata) {
                setPreferredSize(new Dimension(10, 46));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            } else {
                setPreferredSize(new Dimension(getFontMetrics(Tema.FONT_TEBAL.deriveFont(14f)).stringWidth(teks) + 56, 60));
            }
        }

        public void setAktif(boolean a) {
            aktif = a;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (aktif && rata) {
                g2.setColor(Tema.MENU_AKTIF);
                g2.fillRect(0, 0, getWidth(), getHeight());
            } else if (sorot && !aktif) {
                g2.setColor(Tema.MENU_SOROT);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            if (aktif && !rata) {
                g2.setColor(Tema.TEKS);
                g2.fillRect(14, getHeight() - 4, getWidth() - 28, 3);
            }
            g2.setFont(aktif ? Tema.FONT_MENU.deriveFont(java.awt.Font.BOLD) : Tema.FONT_MENU);
            g2.setColor((aktif && rata) ? Color.WHITE : Tema.TEKS);
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            int x = rata ? 26 : (getWidth() - fm.stringWidth(getText())) / 2;
            g2.drawString(getText(), x, y);
            if (hasFocus()) {
                g2.setColor(Tema.GARIS);
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            }
            g2.dispose();
        }
    }

    /** Daftar pemeriksaan aturan: teks di kiri, "Lolos" atau "Gagal" di kanan. */
    public static class PanelCek extends JPanel {
        public PanelCek() {
            super(new GridBagLayout());
            setBackground(Color.WHITE);
        }

        public void kosongkan() {
            removeAll();
            revalidate();
            repaint();
        }

        public void tampilkan(HasilValidasi h) {
            removeAll();
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = 0;
            c.insets = new java.awt.Insets(0, 0, 14, 0);
            c.anchor = GridBagConstraints.WEST;
            for (HasilValidasi.Cek cek : h.getDaftar()) {
                c.gridx = 0;
                c.weightx = 1;
                c.fill = GridBagConstraints.HORIZONTAL;
                JLabel l = Tema.label(cek.getTeks());
                if (!cek.isLolos()) {
                    l.setFont(Tema.FONT_TEBAL);
                }
                add(l, c);
                c.gridx = 1;
                c.weightx = 0;
                c.fill = GridBagConstraints.NONE;
                c.insets = new java.awt.Insets(0, 16, 14, 0);
                JLabel s = new JLabel(cek.isLolos() ? "Lolos" : "Gagal");
                s.setFont(cek.isLolos() ? Tema.FONT : Tema.FONT_TEBAL);
                s.setForeground(cek.isLolos() ? Tema.TEKS_HINT : Tema.TEKS);
                add(s, c);
                c.insets = new java.awt.Insets(0, 0, 14, 0);
                c.gridy++;
            }
            c.gridx = 0;
            c.gridwidth = 2;
            c.weighty = 1;
            c.fill = GridBagConstraints.VERTICAL;
            add(Box.createVerticalGlue(), c);
            revalidate();
            repaint();
        }
    }

    /** Daftar baris teks "nama: nilai" yang dapat diganti isinya. */
    public static class PanelInfo extends JPanel {
        public PanelInfo() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Color.WHITE);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        public void set(String... baris) {
            removeAll();
            for (String b : baris) {
                JLabel l = Tema.label(b);
                l.setAlignmentX(LEFT_ALIGNMENT);
                l.setBorder(Tema.kosong(0, 0, 14, 0));
                add(l);
            }
            revalidate();
            repaint();
        }

        public void setTebal(int indeks) {
            if (indeks >= 0 && indeks < getComponentCount() && getComponent(indeks) instanceof JLabel) {
                getComponent(indeks).setFont(Tema.FONT_TEBAL);
            }
        }
    }
}
