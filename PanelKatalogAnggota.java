package ui;

import model.Anggota;
import model.Antrean;
import model.Buku;
import service.AntreanService;
import service.BukuService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Katalog untuk Anggota dalam bentuk feed kartu berproporsi seimbang.
 * Menampilkan sampul resolusi tinggi, sinopsis berbahasa Indonesia, jumlah buku tersedia,
 * indikator warna "Habis / Tidak Tersedia" jika stok 0, serta tombol Daftar Antrean.
 */
public class PanelKatalogAnggota extends PanelHalaman {
    private static final int PER_HALAMAN = 6;
    private static final int LEBAR_SAMPUL = 112;
    private static final int TINGGI_SAMPUL = 160;
    private static final Color HABIS_LATAR = new Color(0xFFE4E6);
    private static final Color HABIS_TEKS = new Color(0xBE123C);

    private final Anggota anggota;
    private final BukuService bukuSvc = new BukuService();
    private final AntreanService antreanSvc = new AntreanService();
    private final Komponen.KolomTeks cari = Tema.kolom("Cari judul, penulis, kategori");
    private final JComboBox<String> kategori = Tema.combo("Semua kategori");
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JLabel info = Tema.label(" ");
    private final JButton sebelumnya = Tema.tombol("Sebelumnya");
    private final JButton berikutnya = Tema.tombol("Berikutnya");
    private int halaman;
    private boolean memuatKategori;

    public PanelKatalogAnggota(Anggota anggota, AnggotaFrame induk) {
        super("Katalog & Pencarian Buku");
        this.anggota = anggota;
        JButton btnCari = Tema.tombol("Cari");
        btnCari.addActionListener(e -> {
            halaman = 0;
            muat();
        });
        cari.addActionListener(e -> {
            halaman = 0;
            muat();
        });
        kategori.addActionListener(e -> {
            if (!memuatKategori) {
                halaman = 0;
                muat();
            }
        });
        sebelumnya.addActionListener(e -> {
            halaman--;
            muat();
        });
        berikutnya.addActionListener(e -> {
            halaman++;
            muat();
        });
        grid.setOpaque(false);
        JPanel pembungkus = Tema.transparan(new BorderLayout());
        pembungkus.add(grid, BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(pembungkus);
        gulir.setBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.getVerticalScrollBar().setUnitIncrement(20);

        JPanel halamanBar = Tema.transparan(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        halamanBar.add(info);
        halamanBar.add(sebelumnya);
        halamanBar.add(berikutnya);

        JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, btnCari, kategori}, null), BorderLayout.NORTH);
        p.add(gulir, BorderLayout.CENTER);
        p.add(halamanBar, BorderLayout.SOUTH);
        add(p, BorderLayout.CENTER);
    }

    @Override
    public void onTampil() {
        memuatKategori = true;
        Object dipilih = kategori.getSelectedItem();
        List<String> isi = new ArrayList<>();
        isi.add("Semua kategori");
        isi.addAll(bukuSvc.kategori());
        kategori.setModel(new DefaultComboBoxModel<>(isi.toArray(new String[0])));
        kategori.setSelectedItem(dipilih);
        memuatKategori = false;
        muat();
    }

    /** Mengelompokkan eksemplar dengan judul dan penulis yang sama menjadi satu entri. */
    public static List<List<Buku>> kelompokkanBuku(List<Buku> semua) {
        Map<String, List<Buku>> peta = new LinkedHashMap<>();
        for (Buku b : semua) {
            String kunci = (b.getJudul() + "||" + b.getPenulis()).toLowerCase().trim();
            peta.computeIfAbsent(kunci, k -> new ArrayList<>()).add(b);
        }
        return new ArrayList<>(peta.values());
    }

    private void muat() {
        try {
            String k = kategori.getSelectedIndex() <= 0 ? null : (String) kategori.getSelectedItem();
            List<Buku> semua = bukuSvc.cari(cari.getText(), null, k);
            List<List<Buku>> unik = kelompokkanBuku(semua);

            int total = unik.size();
            int halamanMaks = Math.max(0, (total - 1) / PER_HALAMAN);
            halaman = Math.max(0, Math.min(halaman, halamanMaks));
            int awal = halaman * PER_HALAMAN;
            int akhir = Math.min(total, awal + PER_HALAMAN);

            grid.removeAll();
            for (int i = awal; i < akhir; i++) {
                grid.add(kartu(unik.get(i)));
            }
            int jumlahDitampil = akhir - awal;
            for (int i = jumlahDitampil % 3; i != 0 && i < 3; i++) {
                grid.add(Tema.transparan(null));
            }
            info.setText(total == 0 ? "Tidak ada buku yang cocok"
                    : "Menampilkan " + total + " judul | Halaman " + (halaman + 1) + " dari " + (halamanMaks + 1));
            sebelumnya.setEnabled(halaman > 0);
            berikutnya.setEnabled(halaman < halamanMaks);
            grid.revalidate();
            grid.repaint();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private static String aman(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private JPanel kartu(List<Buku> eksemplar) {
        Buku contoh = eksemplar.get(0);
        int totalEksemplar = eksemplar.size();
        int tersedia = 0;
        int totalAntrean = 0;
        Buku bukuDipinjam = null;
        for (Buku item : eksemplar) {
            if (item.isTersedia()) {
                tersedia++;
            } else if (item.isDipinjam() && bukuDipinjam == null) {
                bukuDipinjam = item;
            }
            totalAntrean += item.getJumlahAntrean();
        }
        final int jumlahTersedia = tersedia;
        final Buku targetAntrean = bukuDipinjam != null ? bukuDipinjam : contoh;

        JPanel k = new JPanel();
        k.setLayout(new BoxLayout(k, BoxLayout.Y_AXIS));
        k.setBackground(Color.WHITE);
        k.setBorder(BorderFactory.createCompoundBorder(Tema.garis(), Tema.kosong(14, 14, 14, 14)));

        JPanel wadahSampul = new JPanel(new BorderLayout());
        wadahSampul.setBackground(Tema.LATAR);
        wadahSampul.setBorder(BorderFactory.createLineBorder(Tema.GARIS_LEMBUT));
        wadahSampul.setPreferredSize(new Dimension(10, TINGGI_SAMPUL + 14));
        wadahSampul.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_SAMPUL + 14));
        wadahSampul.setAlignmentX(LEFT_ALIGNMENT);

        ImageIcon ikonSampul = KatalogInfo.sampul(contoh.getJudul(), LEBAR_SAMPUL, TINGGI_SAMPUL);
        JLabel lblSampul = new JLabel(ikonSampul, JLabel.CENTER);
        if (ikonSampul == null) {
            lblSampul.setText("ID " + contoh.getIdBuku() + " \u00B7 " + contoh.getKategori());
            lblSampul.setFont(Tema.FONT_KECIL);
            lblSampul.setForeground(Tema.TEKS_REDUP);
        }
        wadahSampul.add(lblSampul, BorderLayout.CENTER);
        k.add(wadahSampul);
        k.add(Box.createVerticalStrut(10));

        JLabel judul = new JLabel("<html><body style='width:220px'><b>" + aman(contoh.getJudul()) + "</b></body></html>");
        judul.setFont(Tema.FONT_MENU);
        judul.setVerticalAlignment(JLabel.TOP);
        judul.setPreferredSize(new Dimension(10, 40));
        judul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        judul.setAlignmentX(LEFT_ALIGNMENT);
        k.add(judul);
        k.add(Box.createVerticalStrut(4));

        JLabel penulis = Tema.label(contoh.getPenulis() + " \u00B7 " + contoh.getKategori());
        penulis.setFont(Tema.FONT_KECIL);
        penulis.setForeground(Tema.TEKS_REDUP);
        penulis.setAlignmentX(LEFT_ALIGNMENT);
        k.add(penulis);
        k.add(Box.createVerticalStrut(8));

        String teksJumlah = (jumlahTersedia > 0
                ? "Tersedia: " + jumlahTersedia + " dari " + totalEksemplar + " buku"
                : "Habis / Tidak Tersedia (0 dari " + totalEksemplar + " buku)")
                + (totalAntrean > 0 ? "  \u00B7  Antrean: " + totalAntrean : "");
        JLabel ketJumlah = new JLabel(teksJumlah);
        ketJumlah.setFont(Tema.FONT_KECIL.deriveFont(java.awt.Font.BOLD));
        ketJumlah.setOpaque(true);
        ketJumlah.setBackground(jumlahTersedia > 0 ? Tema.SELEKSI : HABIS_LATAR);
        ketJumlah.setForeground(jumlahTersedia > 0 ? Tema.TEKS : HABIS_TEKS);
        ketJumlah.setBorder(Tema.kosong(5, 8, 5, 8));
        ketJumlah.setAlignmentX(LEFT_ALIGNMENT);
        k.add(ketJumlah);
        k.add(Box.createVerticalStrut(10));

        JPanel barisTombol = Tema.transparan(new GridLayout(1, 2, 8, 0));
        barisTombol.setPreferredSize(new Dimension(10, 36));
        barisTombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        barisTombol.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnSinopsis = Tema.tombol("Sinopsis");
        btnSinopsis.addActionListener(e -> KatalogInfo.tampilkanSinopsis(this, contoh, jumlahTersedia, totalEksemplar));

        JButton antre = Tema.tombolUtama("Daftar Antrean");
        antre.setToolTipText(jumlahTersedia == 0 ? "Daftar antrean buku ini" : "Antrean hanya untuk buku yang Habis / Tidak Tersedia");
        antre.addActionListener(e -> {
            if (jumlahTersedia > 0) {
                Pesan.info(this, "Buku \"" + contoh.getJudul() + "\" masih tersedia ("
                        + jumlahTersedia + " buku). Silakan langsung pinjam melalui Petugas Sirkulasi.");
            } else {
                daftar(targetAntrean);
            }
        });

        barisTombol.add(btnSinopsis);
        barisTombol.add(antre);
        k.add(barisTombol);
        return k;
    }

    private void daftar(Buku b) {
        try {
            Antrean q = antreanSvc.daftar(anggota.getIdAnggota(), b.getIdBuku());
            Pesan.info(this, "Anda terdaftar pada antrean \"" + b.getJudul() + "\" dengan nomor urut " + q.getNomorUrut() + ".");
            muat();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
            muat();
        }
    }
}
