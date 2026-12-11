package ui;

import model.Anggota;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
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

/** Jendela Anggota dengan menu atas: katalog, antrean saya, dan riwayat peminjaman. */
public class AnggotaFrame extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Map<String, Supplier<PanelHalaman>> pabrik = new LinkedHashMap<>();
    private final Map<String, PanelHalaman> dibuat = new HashMap<>();
    private final Map<String, Komponen.ItemMenu> tombol = new LinkedHashMap<>();

    public AnggotaFrame(Anggota anggota) {
        super("Perpustakaan UNSRI - " + anggota.getNamaLengkap());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        pabrik.put("Katalog & Pencarian", () -> new PanelKatalogAnggota(anggota, this));
        pabrik.put("Antrean Saya", () -> new PanelAntreanSaya(anggota));
        pabrik.put("Riwayat Peminjaman", () -> new PanelRiwayat(anggota));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.SIDEBAR);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS));
        JLabel nama = new JLabel("Perpustakaan UNSRI");
        nama.setFont(Tema.FONT_SUB.deriveFont(20f));
        nama.setBorder(Tema.kosong(0, 28, 0, 0));
        bar.add(nama, BorderLayout.WEST);
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.X_AXIS));
        for (String n : pabrik.keySet()) {
            Komponen.ItemMenu m = new Komponen.ItemMenu(n, false);
            m.addActionListener(e -> buka(n));
            tombol.put(n, m);
            menu.add(m);
        }
        Komponen.ItemMenu keluar = new Komponen.ItemMenu("Keluar", false);
        keluar.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        menu.add(keluar);
        menu.setBorder(Tema.kosong(0, 0, 0, 16));
        bar.add(menu, BorderLayout.EAST);
        bar.setPreferredSize(new Dimension(10, 62));

        isi.setBackground(Tema.LATAR);
        add(bar, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        Dimension layar = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1360, layar.width), Math.min(840, layar.height - 50));
        setMinimumSize(new Dimension(Math.min(1100, layar.width), Math.min(700, layar.height - 50)));
        java.net.URL u = AnggotaFrame.class.getResource("/logo.png");
        if (u != null) {
            setIconImage(new javax.swing.ImageIcon(u).getImage());
        }
        buka("Katalog & Pencarian");
    }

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
}
