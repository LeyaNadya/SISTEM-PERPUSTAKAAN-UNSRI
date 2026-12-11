package ui;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

/**
 * Materi 9 (Static dan Final):
 * Konstanta warna palet biru lembut sesuai halaman Login UNSRI (#8B8BFF),
 * font Times New Roman / Spirax, serta komponen bersama.
 */
public final class Tema {
    // 4 Warna Utama dari Color Palette (tetap tersedia untuk Dashboard Awal & aksen)
    public static final Color PALET_PEACH  = new Color(0xFFCB82); // #FFCB82
    public static final Color PALET_PINK   = new Color(0xFD5699); // #FD5699
    public static final Color PALET_PASTEL = new Color(0xFFD2E4); // #FFD2E4
    public static final Color PALET_UNGU   = new Color(0x8B8BFF); // #8B8BFF

    // Pemetaan Warna Sistem: Nuansa Biru Lembut sesuai Login Perpus UNSRI (nyaman di mata)
    public static final Color LATAR          = new Color(0xF2F3FF);
    public static final Color SIDEBAR        = new Color(0xD8D8FF);
    public static final Color MENU_AKTIF     = PALET_UNGU;
    public static final Color MENU_SOROT     = new Color(0xC2C2FF);
    public static final Color GARIS          = PALET_UNGU;
    public static final Color GARIS_LEMBUT   = new Color(0xC5C5F5);
    public static final Color TEKS           = new Color(0x1E2238);
    public static final Color TEKS_REDUP     = new Color(0x4A5073);
    public static final Color TEKS_HINT      = new Color(0x7A80A3);
    public static final Color UTAMA          = PALET_UNGU;
    public static final Color AKSEN          = PALET_PINK;
    public static final Color SOROT_HANGAT   = PALET_PEACH;
    public static final Color HEADER_TABEL   = new Color(0xDFDFFF);
    public static final Color SELEKSI        = new Color(0xE8E8FF);
    public static final Color NONAKTIF_LATAR = new Color(0xE4E5F2);
    public static final Color NONAKTIF_TEKS  = new Color(0x7A80A3);
    public static final Color BLOK           = new Color(0xE4E4FF);

    // Font sesuai panduan: Times New Roman untuk antarmuka & Spirax untuk judul dekoratif
    public static final Font FONT       = new Font("Times New Roman", Font.PLAIN, 14);
    public static final Font FONT_TEBAL = FONT.deriveFont(Font.BOLD);
    public static final Font FONT_KECIL = FONT.deriveFont(12f);
    public static final Font FONT_MENU  = FONT.deriveFont(15f);
    public static final Font FONT_SUB   = FONT.deriveFont(Font.BOLD, 16f);
    public static final Font FONT_JUDUL = FONT.deriveFont(Font.BOLD, 26f);
    public static final Font FONT_ANGKA = FONT.deriveFont(Font.BOLD, 30f);
    public static final Font FONT_DEKOR = new Font("Spirax", Font.BOLD, 28);

    private Tema() {
    }

    /** Memasang tampilan ke seluruh aplikasi. Dipanggil sekali sebelum jendela dibuat. */
    public static void pasang() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // tampilan bawaan tetap dipakai
        }
        UIManager.put("ButtonUI", TemaButtonUI.class.getName());
        UIManager.put(TemaButtonUI.class.getName(), TemaButtonUI.class);
        UIManager.put("ComboBoxUI", KotakComboUI.class.getName());
        UIManager.put(KotakComboUI.class.getName(), KotakComboUI.class);
        UIManager.put("ScrollBarUI", TemaScrollBarUI.class.getName());
        UIManager.put(TemaScrollBarUI.class.getName(), TemaScrollBarUI.class);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("Panel.background", LATAR);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT);
        UIManager.put("OptionPane.border", BorderFactory.createEmptyBorder(24, 24, 16, 24));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(12, 0, 0, 0));
        UIManager.put("OptionPane.minimumSize", new Dimension(360, 100));
        UIManager.put("Label.font", FONT);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", SELEKSI);
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("TextField.selectionBackground", SELEKSI);
        UIManager.put("TextField.selectionForeground", TEKS);
        UIManager.put("PasswordField.selectionBackground", SELEKSI);
        UIManager.put("PasswordField.selectionForeground", TEKS);
        UIManager.put("TextArea.selectionBackground", SELEKSI);
        UIManager.put("TextArea.selectionForeground", TEKS);
        UIManager.put("TextField.caretForeground", PALET_UNGU);
        UIManager.put("List.selectionBackground", SELEKSI);
        UIManager.put("List.selectionForeground", TEKS);
        UIManager.put("List.font", FONT);
    }

    public static Border kosong(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }

    public static Border garis() {
        return BorderFactory.createLineBorder(GARIS);
    }

    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT);
        l.setForeground(TEKS);
        return l;
    }

    public static JLabel labelIsian(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT);
        l.setForeground(TEKS_REDUP);
        return l;
    }

    public static JLabel judulHalaman(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_JUDUL);
        l.setForeground(TEKS);
        return l;
    }

    public static JLabel subjudul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_SUB);
        l.setForeground(TEKS);
        return l;
    }

    public static JButton tombol(String teks) {
        JButton b = new JButton(teks);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton tombolUtama(String teks) {
        JButton b = tombol(teks);
        b.putClientProperty("primer", Boolean.TRUE);
        return b;
    }

    public static Komponen.KolomTeks kolom(String petunjuk) {
        return new Komponen.KolomTeks(petunjuk);
    }

    public static Komponen.KolomSandi kolomSandi(String petunjuk) {
        return new Komponen.KolomSandi(petunjuk);
    }

    public static JComboBox<String> combo(String... isi) {
        JComboBox<String> c = new JComboBox<>(isi);
        c.setPreferredSize(new Dimension(200, 38));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel,
                                                          boolean fokus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, sel, fokus);
                l.setBorder(kosong(7, 10, 7, 10));
                l.setFont(FONT);
                return l;
            }
        });
        return c;
    }

    public static JPanel kotak(String judul, Component isi) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(garis(), kosong(18, 22, 18, 22)));
        if (judul != null) {
            p.add(subjudul(judul), BorderLayout.NORTH);
        }
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    public static JPanel putih(java.awt.LayoutManager tata) {
        JPanel p = new JPanel(tata);
        p.setBackground(Color.WHITE);
        return p;
    }

    public static JPanel transparan(java.awt.LayoutManager tata) {
        JPanel p = new JPanel(tata);
        p.setOpaque(false);
        return p;
    }

    public static JScrollPane gulir(Component c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(garis());
        s.getViewport().setBackground(Color.WHITE);
        s.getVerticalScrollBar().setUnitIncrement(18);
        return s;
    }

    public static JPanel barisCari(Component[] kiri, JButton kanan) {
        JPanel p = transparan(new BorderLayout());
        JPanel k = transparan(null);
        k.setLayout(new javax.swing.BoxLayout(k, javax.swing.BoxLayout.X_AXIS));
        for (int i = 0; i < kiri.length; i++) {
            if (i > 0) {
                k.add(javax.swing.Box.createHorizontalStrut(12));
            }
            k.add(kiri[i]);
        }
        p.add(k, BorderLayout.WEST);
        if (kanan != null) {
            p.add(kanan, BorderLayout.EAST);
        }
        return p;
    }

    public static Insets ruang(int v, int h) {
        return new Insets(v, h, v, h);
    }

    /** Memperkecil gambar dengan BICUBIC agar hasil tajam dan tidak pecah/blur. */
    public static javax.swing.ImageIcon skalaHalus(java.net.URL url, int w, int h) {
        if (url == null) {
            return null;
        }
        java.awt.Image src = new javax.swing.ImageIcon(url).getImage();
        java.awt.image.BufferedImage dst = new java.awt.image.BufferedImage(
                w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = dst.createGraphics();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING,
                java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(src, 0, 0, w, h, null);
        g2.dispose();
        return new javax.swing.ImageIcon(dst);
    }

    /** Footer bersama di bagian bawah setiap halaman. */
    public static JPanel buatFooter() {
        JPanel footer = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 8));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, GARIS_LEMBUT));
        JLabel teks = new JLabel(
                "sylafianslibrary@gmail.com  |  UPT Perpustakaan Universitas Sriwijaya Kampus Palembang  |  copyrights \u00A9 2026 Sylafians Library");
        teks.setFont(FONT_KECIL.deriveFont(Font.BOLD));
        teks.setForeground(TEKS_REDUP);
        footer.add(teks);
        return footer;
    }
}
