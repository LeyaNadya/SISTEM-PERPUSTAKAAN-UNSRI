package ui;

import config.Format;
import config.Waktu;
import model.Anggota;
import model.AturanException;
import model.Buku;
import model.ParameterSistem;
import model.Peminjaman;
import model.Pengguna;
import service.AnggotaService;
import service.BukuService;
import service.HasilValidasi;
import service.PeminjamanService;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

/** Catat peminjaman dengan hasil validasi yang diperbarui saat anggota dan buku diisi. */
public class PanelPeminjaman extends PanelHalaman {
    private final Pengguna petugas;
    private final PeminjamanService layanan = new PeminjamanService();
    private final AnggotaService anggotaSvc = new AnggotaService();
    private final BukuService bukuSvc = new BukuService();

    private final Komponen.KolomTeks fAnggota = Tema.kolom("ID atau nomor identitas anggota");
    private final Komponen.KolomTeks fBuku = Tema.kolom("ID buku atau ISBN");
    private final Komponen.KolomTeks fTanggal = Tema.kolom(null);
    private final Komponen.KolomTeks fJatuhTempo = Tema.kolom(null);
    private final Komponen.PanelCek cek = new Komponen.PanelCek();
    private final Timer tunda = new Timer(300, e -> periksa());

    public PanelPeminjaman(Pengguna petugas) {
        super("Catat Peminjaman");
        this.petugas = petugas;
        tunda.setRepeats(false);
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                tunda.restart();
            }

            public void removeUpdate(DocumentEvent e) {
                tunda.restart();
            }

            public void changedUpdate(DocumentEvent e) {
                tunda.restart();
            }
        };
        fAnggota.getDocument().addDocumentListener(dl);
        fBuku.getDocument().addDocumentListener(dl);
        for (Komponen.KolomTeks f : new Komponen.KolomTeks[]{fTanggal, fJatuhTempo}) {
            f.setEditable(false);
            f.setBackground(new Color(0xF0F0F0));
        }

        JButton simpan = Tema.tombolUtama("Simpan Peminjaman");
        simpan.setPreferredSize(new java.awt.Dimension(10, 46));
        simpan.addActionListener(e -> simpan());

        JPanel form = Tema.putih(null);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(isianBerlabel("Anggota", fAnggota));
        form.add(javax.swing.Box.createVerticalStrut(10));
        form.add(isianBerlabel("Buku", fBuku));
        form.add(javax.swing.Box.createVerticalStrut(10));
        form.add(isianBerlabel("Tanggal pinjam", fTanggal));
        form.add(javax.swing.Box.createVerticalStrut(10));
        form.add(isianBerlabel("Jatuh tempo", fJatuhTempo));
        form.add(javax.swing.Box.createVerticalStrut(18));
        JPanel tombol = Tema.putih(new BorderLayout());
        tombol.add(simpan);
        tombol.setAlignmentX(LEFT_ALIGNMENT);
        tombol.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 46));
        form.add(tombol);
        form.add(javax.swing.Box.createVerticalGlue());

        JPanel kolom = Tema.transparan(new GridLayout(1, 2, 18, 0));
        kolom.add(Tema.kotak("Data Peminjaman", form));
        kolom.add(Tema.kotak("Hasil Validasi", cek));
        add(kolom, BorderLayout.CENTER);
    }

    @Override
    public void onTampil() {
        ParameterSistem p = layanan.parameterAktif();
        fTanggal.setText(Format.tanggal(Waktu.hariIni()));
        fJatuhTempo.setText(Format.tanggal(Waktu.hariIni().plusDays(p.getDurasiPinjamHari())));
        periksa();
    }

    private Buku cariBuku() {
        return bukuSvc.cariByKode(fBuku.getText());
    }

    private void periksa() {
        try {
            if (fAnggota.getText().isBlank() || fBuku.getText().isBlank()) {
                cek.kosongkan();
                return;
            }
            Anggota a = anggotaSvc.cariByKata(fAnggota.getText());
            HasilValidasi h = layanan.periksaPeminjaman(a, cariBuku());
            cek.tampilkan(h);
        } catch (RuntimeException e) {
            cek.kosongkan();
        }
    }

    private void simpan() {
        try {
            Anggota a = anggotaSvc.cariByKata(fAnggota.getText());
            Buku b = cariBuku();
            if (a == null) {
                throw new AturanException("Anggota tidak ditemukan.");
            }
            if (b == null) {
                throw new AturanException("Buku \"" + fBuku.getText().trim() + "\" tidak ditemukan. Isi dengan ID buku atau ISBN.");
            }
            Peminjaman p = layanan.catatPeminjaman(a.getIdAnggota(), b.getIdBuku(), petugas.getIdUser());
            Pesan.info(this, "Peminjaman " + Format.kodePinjam(p.getIdPinjam()) + " tersimpan.\nJatuh tempo "
                    + Format.tanggal(p.getTanggalJatuhTempo()) + ".");
            fAnggota.setText("");
            fBuku.setText("");
            onTampil();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
            periksa();
        }
    }
}
