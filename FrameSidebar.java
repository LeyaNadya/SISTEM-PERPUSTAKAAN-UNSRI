package ui;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Jendela utama dengan menu samping, CardLayout untuk berpindah layar, dan footer bersama. */
public abstract class FrameSidebar extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Map<String, Supplier<PanelHalaman>> pabrik;
    private final Map<String, PanelHalaman> dibuat = new HashMap<>();
    private final Map<String, Komponen.ItemMenu> tombol = new LinkedHashMap<>();

    protected FrameSidebar(String judulPeran, Map<String, Supplier<PanelHalaman>> menu) {
        super("Perpustakaan UNSRI - " + judulPeran);
        this.pabrik = menu;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(Tema.SIDEBAR);
        samping.setPreferredSize(new Dimension(250, 0));
        samping.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel peran = new JLabel(judulPeran);
        peran.setFont(Tema.FONT_SUB.deriveFont(20f));
        peran.setBorder(Tema.kosong(28, 26, 18, 10));
        peran.setAlignmentX(LEFT_ALIGNMENT);
        atas.add(peran);
        for (String nama : menu.keySet()) {
            Komponen.ItemMenu m = new Komponen.ItemMenu(nama, true);
            m.setAlignmentX(LEFT_ALIGNMENT);
            m.addActionListener(e -> buka(nama));
            tombol.put(nama, m);
            atas.add(m);
        }
        samping.add(atas, BorderLayout.NORTH);

        JButton keluar = Tema.tombolUtama("Keluar");
        keluar.setPreferredSize(new Dimension(10, 46));
        keluar.addActionListener(e -> keluar());
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(Tema.kosong(0, 26, 26, 26));
        bawah.add(keluar);
        samping.add(bawah, BorderLayout.SOUTH);

        isi.setBackground(Tema.LATAR);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.add(isi, BorderLayout.CENTER);
        kanan.add(Tema.buatFooter(), BorderLayout.SOUTH);

        add(samping, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        Dimension layar = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1360, layar.width), Math.min(840, layar.height - 50));
        setMinimumSize(new Dimension(Math.min(1100, layar.width), Math.min(720, layar.height - 50)));
        java.net.URL u = FrameSidebar.class.getResource("/logo.png");
        if (u != null) {
            setIconImage(new javax.swing.ImageIcon(u).getImage());
        }
    }

    /** Menampilkan layar bernama tertentu dan memuat ulang datanya. */
    public void buka(String nama) {
        PanelHalaman p = dibuat.get(nama);
        if (p == null) {
            p = pabrik.get(nama).get();
            dibuat.put(nama, p);
            isi.add(p, nama);
        }
        kartu.show(isi, nama);
        tombol.forEach((k, v) -> v.setAktif(k.equals(nama)));
        try {
            p.onTampil();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    protected void keluar() {
        dispose();
        LoginFrame login = new LoginFrame();
        login.setVisible(true);
    }

    protected void bukaAwal() {
        buka(pabrik.keySet().iterator().next());
    }
}
