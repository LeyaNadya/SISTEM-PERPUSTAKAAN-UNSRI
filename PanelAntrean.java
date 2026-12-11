package ui;

import config.Format;
import model.Antrean;
import service.AntreanService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import java.awt.BorderLayout;
import java.awt.Component;

/** Kelola antrean buku oleh Petugas. */
public class PanelAntrean extends PanelHalaman {
    private final AntreanService layanan = new AntreanService();
    private final Komponen.KolomTeks cari = Tema.kolom("Cari anggota atau judul buku");
    private final JComboBox<String> status = Tema.combo("Semua status", Antrean.MENUNGGU, Antrean.SIAP_DIAMBIL,
            Antrean.SELESAI, Antrean.DIBATALKAN, Antrean.KEDALUWARSA);
    private final TabelData<Antrean> tabel = new TabelData<>(
            new String[]{"Urut", "Anggota", "Judul Buku", "Status", "Batas Ambil", "Aksi"},
            new double[]{0.6, 2.2, 3.2, 1.4, 1.5, 1.6},
            q -> new Object[]{q.getNomorUrut(), q.getNamaAnggota(), q.getJudulBuku(), q.getStatusAntrean(),
                    Format.tanggal(q.getBatasAmbil(), "Tidak ada"), aksi(q)});

    public PanelAntrean() {
        super("Kelola Antrean Buku");
        JButton btnCari = Tema.tombol("Cari");
        btnCari.addActionListener(e -> muat());
        cari.addActionListener(e -> muat());
        status.addActionListener(e -> muat());
        tabel.setAksi("Aksi", this::aksiKlik);
        tabel.setPesanKosong("Tidak ada antrean.");
        javax.swing.JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, status, btnCari}, null), BorderLayout.NORTH);
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
    }

    private static String aksi(Antrean q) {
        switch (q.getStatusAntrean()) {
            case Antrean.SIAP_DIAMBIL:
                return "Proses|Hapus";
            case Antrean.MENUNGGU:
                return "Hapus";
            case Antrean.KEDALUWARSA:
                return "Proses";
            default:
                return "Tidak ada";
        }
    }

    /** Antrean yang melewati batas ambil diproses otomatis setiap layar dibuka. */
    @Override
    public void onTampil() {
        try {
            layanan.prosesSemua();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
        muat();
    }

    private void muat() {
        try {
            String s = status.getSelectedIndex() == 0 ? null : (String) status.getSelectedItem();
            tabel.setData(layanan.cari(cari.getText(), s));
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void aksiKlik(Antrean q, String nama) {
        try {
            if ("Proses".equals(nama)) {
                Pesan.info(this, layanan.prosesBuku(q.getIdBuku()));
            } else if ("Hapus".equals(nama)) {
                if (!Pesan.konfirmasi(this, "Batalkan antrean " + q.getNamaAnggota() + " untuk \"" + q.getJudulBuku()
                        + "\"?", "Batalkan antrean")) {
                    return;
                }
                layanan.batalkan(q.getIdAntrean(), 0);
            }
            muat();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }
}
