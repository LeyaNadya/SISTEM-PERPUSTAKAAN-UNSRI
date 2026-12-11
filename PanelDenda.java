package ui;

import config.Format;
import model.Denda;
import model.Pengguna;
import service.DendaService;

import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.Component;

/** Pembayaran denda: mencari denda dan mencatat pelunasan tunai. */
public class PanelDenda extends PanelHalaman {
    private final Pengguna petugas;
    private final DendaService layanan = new DendaService();
    private final Komponen.KolomTeks cari = Tema.kolom("Nomor identitas anggota atau ID pinjam");
    private final Komponen.PanelInfo ringkasan = new Komponen.PanelInfo();
    private final TabelData<Denda> tabel = new TabelData<>(
            new String[]{"ID Denda", "ID Pinjam", "Hari", "Tarif", "Total", "Status", "Aksi"},
            new double[]{1, 1, 0.7, 1.1, 1.2, 1.4, 1.6},
            d -> new Object[]{Format.kodeDenda(d.getIdDenda()), Format.kodePinjam(d.getIdPinjam()),
                    d.getJumlahHariTerlambat(), Format.rupiah(d.getTarifHarian()), Format.rupiah(d.getTotalDenda()),
                    d.getStatusBayar(), d.isLunas() ? "Selesai" : "Catat Lunas"});

    public PanelDenda(Pengguna petugas) {
        super("Pembayaran Denda");
        this.petugas = petugas;
        JButton btnCari = Tema.tombol("Cari");
        btnCari.addActionListener(e -> muat());
        cari.addActionListener(e -> muat());
        tabel.setAksi("Aksi", this::aksi);
        tabel.setPesanKosong("Cari denda dengan nomor identitas anggota atau ID pinjam.");
        ringkasan.set("Anggota:", "Total denda Belum Lunas:");
        javax.swing.JPanel isi = Tema.transparan(new BorderLayout(0, 18));
        javax.swing.JPanel kotak = Tema.kotak("Ringkasan", ringkasan);
        kotak.setPreferredSize(new java.awt.Dimension(10, 170));
        isi.add(Tema.barisCari(new Component[]{cari, btnCari}, null), BorderLayout.NORTH);
        isi.add(tabel.bungkus(), BorderLayout.CENTER);
        isi.add(kotak, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
    }

    private void muat() {
        try {
            DendaService.HasilCari h = layanan.cari(cari.getText());
            tabel.setData(h.daftar);
            if (h.namaAnggota == null) {
                tabel.setPesanKosong("Tidak ada denda yang cocok.");
                ringkasan.set("Anggota:", "Total denda Belum Lunas:");
            } else {
                ringkasan.set("Anggota: " + h.namaAnggota, "Total denda Belum Lunas: " + Format.rupiah(h.totalBelumLunas));
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void aksi(Denda d, String nama) {
        if (!"Catat Lunas".equals(nama)) {
            return;
        }
        try {
            if (Pesan.konfirmasi(this, "Catat pelunasan denda " + Format.kodeDenda(d.getIdDenda()) + " sebesar "
                    + Format.rupiah(d.getTotalDenda()) + "?", "Catat lunas")) {
                layanan.catatLunas(d.getIdDenda(), petugas.getIdUser());
                muat();
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }
}
