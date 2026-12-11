package ui;

import model.Buku;
import service.BukuService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Katalog dan pencarian buku untuk Admin dan Petugas.
 * Judul buku yang sama digabung menjadi satu baris dengan keterangan jumlah buku tersedia.
 */
public class PanelKatalog extends PanelHalaman {
    private static class RingkasanBuku {
        final Buku contoh;
        final int tersedia;
        final int total;
        final int totalAntrean;

        RingkasanBuku(List<Buku> grup) {
            this.contoh = grup.get(0);
            this.total = grup.size();
            int t = 0;
            int q = 0;
            for (Buku b : grup) {
                if (b.isTersedia()) {
                    t++;
                }
                q += b.getJumlahAntrean();
            }
            this.tersedia = t;
            this.totalAntrean = q;
        }
    }

    private final BukuService layanan = new BukuService();
    private final Komponen.KolomTeks cari = Tema.kolom("Cari judul, penulis, atau ID buku");
    private JComboBox<String> kategori = Tema.combo("Semua kategori");
    private final javax.swing.JPanel baris = Tema.transparan(new BorderLayout());
    private final TabelData<RingkasanBuku> tabel = new TabelData<>(
            new String[]{"Judul", "Penulis", "Kategori", "Tersedia", "Status", "Antrean", "Aksi"},
            new double[]{2.8, 1.9, 1.3, 1.2, 1.5, 0.8, 1.0},
            r -> new Object[]{
                    r.contoh.getJudul(),
                    r.contoh.getPenulis(),
                    r.contoh.getKategori(),
                    r.tersedia + " / " + r.total + " buku",
                    r.tersedia > 0 ? "Tersedia" : "Habis / Tidak Tersedia",
                    r.totalAntrean,
                    "Sinopsis"
            });

    public PanelKatalog() {
        super("Katalog & Pencarian Buku");
        tabel.setAksi("Aksi", (r, nama) -> {
            if ("Sinopsis".equals(nama)) {
                KatalogInfo.tampilkanSinopsis(this, r.contoh, r.tersedia, r.total);
            }
        });
        tabel.setPesanKosong("Tidak ada buku yang cocok.");
        javax.swing.JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(baris, BorderLayout.NORTH);
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
        cari.addActionListener(e -> muat());
        susunBaris();
    }

    private void susunBaris() {
        JButton btnCari = Tema.tombol("Cari");
        btnCari.addActionListener(e -> muat());
        kategori.addActionListener(e -> muat());
        baris.removeAll();
        baris.add(Tema.barisCari(new Component[]{cari, kategori, btnCari}, null), BorderLayout.CENTER);
        baris.revalidate();
    }

    @Override
    public void onTampil() {
        Object dipilih = kategori.getSelectedItem();
        List<String> isi = new ArrayList<>();
        isi.add("Semua kategori");
        isi.addAll(layanan.kategori());
        kategori = Tema.combo(isi.toArray(new String[0]));
        kategori.setSelectedItem(dipilih);
        susunBaris();
        muat();
    }

    private void muat() {
        try {
            String k = kategori.getSelectedIndex() <= 0 ? null : (String) kategori.getSelectedItem();
            List<List<Buku>> grup = PanelKatalogAnggota.kelompokkanBuku(layanan.cari(cari.getText(), null, k));
            List<RingkasanBuku> ringkasan = new ArrayList<>();
            for (List<Buku> g : grup) {
                ringkasan.add(new RingkasanBuku(g));
            }
            tabel.setData(ringkasan);
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }
}
