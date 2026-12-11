package ui;

import config.Format;
import model.Anggota;
import model.Antrean;
import model.Buku;
import service.AntreanService;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Antrean milik anggota yang sedang login, beserta pendaftaran antrean baru. */
public class PanelAntreanSaya extends PanelHalaman {
    private static final String PETUNJUK = "Pilih buku berstatus Dipinjam dari katalog";

    private final Anggota anggota;
    private final AntreanService layanan = new AntreanService();
    private final JComboBox<String> pilihan = Tema.combo(PETUNJUK);
    private List<Buku> kandidat = new ArrayList<>();
    private final TabelData<Antrean> tabel = new TabelData<>(
            new String[]{"Judul Buku", "Urut", "Status", "Batas Ambil", "Aksi"},
            new double[]{4, 0.8, 1.6, 1.6, 1.4},
            q -> new Object[]{q.getJudulBuku(), q.getNomorUrut(), q.getStatusAntrean(),
                    Format.tanggal(q.getBatasAmbil(), "Tidak ada"), q.isAktif() ? "Batalkan" : "Tidak ada"});

    public PanelAntreanSaya(Anggota anggota) {
        super("Antrean Saya");
        this.anggota = anggota;
        tabel.setAksi("Aksi", this::batalkan);
        tabel.setPesanKosong("Anda belum memiliki antrean.");
        pilihan.setPreferredSize(new java.awt.Dimension(560, 40));
        JButton daftar = Tema.tombolUtama("Daftar Antrean");
        daftar.setPreferredSize(new java.awt.Dimension(190, 40));
        daftar.addActionListener(e -> daftar());

        JPanel baris = Tema.putih(new FlowLayout(FlowLayout.LEFT, 0, 0));
        baris.add(pilihan);
        baris.add(javax.swing.Box.createHorizontalStrut(18));
        baris.add(daftar);
        JPanel kotak = Tema.kotak("Daftar Antrean Baru", baris);

        JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        p.add(kotak, BorderLayout.SOUTH);
        add(p, BorderLayout.CENTER);
    }

    @Override
    public void onTampil() {
        try {
            layanan.prosesSemua();
            muat();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void muat() {
        tabel.setData(layanan.byAnggota(anggota.getIdAnggota()));
        kandidat = layanan.bukuUntukAntrean(anggota.getIdAnggota());
        List<String> isi = new ArrayList<>();
        isi.add(PETUNJUK);
        for (Buku b : kandidat) {
            isi.add("ID " + b.getIdBuku() + "  " + b.getJudul());
        }
        pilihan.setModel(new DefaultComboBoxModel<>(isi.toArray(new String[0])));
    }

    private void batalkan(Antrean q, String aksi) {
        try {
            if ("Batalkan".equals(aksi) && Pesan.konfirmasi(this, "Batalkan antrean \"" + q.getJudulBuku() + "\"?",
                    "Batalkan antrean")) {
                layanan.batalkan(q.getIdAntrean(), anggota.getIdAnggota());
                muat();
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void daftar() {
        int i = pilihan.getSelectedIndex();
        if (i <= 0) {
            Pesan.peringatan(this, "Pilih buku yang akan diantre.");
            return;
        }
        try {
            Buku b = kandidat.get(i - 1);
            Antrean q = layanan.daftar(anggota.getIdAnggota(), b.getIdBuku());
            Pesan.info(this, "Anda terdaftar pada antrean \"" + b.getJudul() + "\" dengan nomor urut " + q.getNomorUrut() + ".");
            muat();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
            muat();
        }
    }
}
