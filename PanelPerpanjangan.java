package ui;

import config.Format;
import config.Waktu;
import model.Peminjaman;
import model.Perpanjangan;
import model.ParameterSistem;
import model.Pengguna;
import service.PeminjamanService;
import service.PerpanjanganService;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

/** Proses perpanjangan masa pinjam beserta validasi dan riwayatnya. */
public class PanelPerpanjangan extends PanelHalaman {
    private final Pengguna petugas;
    private final PerpanjanganService layanan = new PerpanjanganService();
    private final PeminjamanService peminjamanSvc = new PeminjamanService();
    private final Komponen.KolomTeks cari = Tema.kolom("Nomor identitas anggota atau ID pinjam");
    private final Komponen.PanelInfo detail = new Komponen.PanelInfo();
    private final Komponen.PanelCek cek = new Komponen.PanelCek();
    private final JButton proses = Tema.tombolUtama("Proses Perpanjangan");
    private final TabelData<Perpanjangan> riwayat = new TabelData<>(
            new String[]{"Tgl Perpanjang", "Jatuh Tempo Baru", "Petugas"}, new double[]{1.3, 1.5, 1.2},
            x -> new Object[]{Format.tanggal(x.getTanggalPerpanjangan()), Format.tanggal(x.getJatuhTempoBaru()),
                    x.getNamaPetugas()});
    private Peminjaman saatIni;

    public PanelPerpanjangan(Pengguna petugas) {
        super("Proses Perpanjangan");
        this.petugas = petugas;
        JButton btnCari = Tema.tombol("Cari");
        btnCari.addActionListener(e -> cari());
        cari.addActionListener(e -> cari());
        proses.setPreferredSize(new java.awt.Dimension(10, 46));
        proses.addActionListener(e -> proses());
        riwayat.setPesanKosong("Belum ada perpanjangan.");

        JPanel kiri = Tema.putih(new BorderLayout(0, 12));
        kiri.add(detail, BorderLayout.CENTER);
        kiri.add(proses, BorderLayout.SOUTH);

        JPanel kanan = Tema.putih(new BorderLayout(0, 12));
        cek.setPreferredSize(new java.awt.Dimension(10, 130));
        kanan.add(cek, BorderLayout.NORTH);
        kanan.add(riwayat.bungkus(), BorderLayout.CENTER);

        JPanel kolom = Tema.transparan(new GridLayout(1, 2, 18, 0));
        kolom.add(Tema.kotak("Detail Peminjaman", kiri));
        kolom.add(Tema.kotak("Validasi dan Riwayat", kanan));
        JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, btnCari}, null), BorderLayout.NORTH);
        p.add(kolom, BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
        atur();
    }

    @Override
    public void onTampil() {
        peminjamanSvc.perbaruiStatusTerlambat();
    }

    private void cari() {
        try {
            saatIni = pilihPeminjaman(peminjamanSvc.cariAktif(cari.getText()));
        } catch (RuntimeException e) {
            saatIni = null;
            Pesan.tangani(this, e);
        }
        atur();
    }

    private void atur() {
        if (saatIni == null) {
            detail.set("Anggota:", "Buku:", "Tanggal pinjam:", "Jatuh tempo saat ini:", "Jatuh tempo baru:");
            cek.kosongkan();
            riwayat.setData(java.util.List.of());
            proses.setEnabled(false);
            return;
        }
        ParameterSistem prm = layanan.parameterAktif();
        detail.set("Anggota: " + saatIni.getNamaAnggota(), "Buku: " + saatIni.getJudulBuku(),
                "Tanggal pinjam: " + Format.tanggal(saatIni.getTanggalPinjam()),
                "Jatuh tempo saat ini: " + Format.tanggal(saatIni.getTanggalJatuhTempo()),
                "Jatuh tempo baru: " + Format.tanggal(saatIni.hitungJatuhTempoBaru(prm)));
        var hasil = layanan.periksa(saatIni, prm, Waktu.hariIni());
        cek.tampilkan(hasil);
        riwayat.setData(layanan.riwayat(saatIni.getIdPinjam()));
        proses.setEnabled(hasil.semuaLolos());
    }

    private void proses() {
        if (saatIni == null) {
            return;
        }
        try {
            Perpanjangan x = layanan.prosesPerpanjangan(saatIni.getIdPinjam(), petugas.getIdUser());
            Pesan.info(this, "Perpanjangan tersimpan.\nJatuh tempo baru " + Format.tanggal(x.getJatuhTempoBaru()) + ".");
            saatIni = peminjamanSvc.cariById(saatIni.getIdPinjam());
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
        atur();
    }
}
