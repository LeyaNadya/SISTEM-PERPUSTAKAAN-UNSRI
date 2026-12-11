package ui;

import config.Format;
import config.Waktu;
import model.AturanException;
import model.Denda;
import model.ParameterSistem;
import model.Peminjaman;
import model.Pengguna;
import service.PeminjamanService;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;

/** Catat pengembalian dengan ringkasan denda otomatis. */
public class PanelPengembalian extends PanelHalaman {
    private final Pengguna petugas;
    private final PeminjamanService layanan = new PeminjamanService();
    private final Komponen.KolomTeks cari = Tema.kolom("ID pinjam atau nomor identitas anggota");
    private final Komponen.PanelInfo detail = new Komponen.PanelInfo();
    private final Komponen.PanelInfo denda = new Komponen.PanelInfo();
    private final Komponen.KolomTeks fKembali = Tema.kolom("dd/mm/yyyy");
    private final JComboBox<String> fKondisi = Tema.combo(Peminjaman.BAIK, Peminjaman.RUSAK);
    private final JComboBox<String> fBayar = Tema.combo(Denda.BELUM_LUNAS, Denda.LUNAS);
    private final JButton simpan = Tema.tombolUtama("Simpan Pengembalian");
    private Peminjaman saatIni;

    public PanelPengembalian(Pengguna petugas) {
        super("Catat Pengembalian");
        this.petugas = petugas;
        JButton btnCari = Tema.tombol("Cari");
        btnCari.addActionListener(e -> cari());
        cari.addActionListener(e -> cari());
        simpan.addActionListener(e -> simpan());
        simpan.setPreferredSize(new java.awt.Dimension(10, 46));
        fKembali.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                hitung();
            }

            public void removeUpdate(DocumentEvent e) {
                hitung();
            }

            public void changedUpdate(DocumentEvent e) {
                hitung();
            }
        });

        JPanel kiri = Tema.putih(null);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        detail.setAlignmentX(LEFT_ALIGNMENT);
        kiri.add(detail);
        kiri.add(isianBerlabel("Tanggal kembali", fKembali));
        kiri.add(javax.swing.Box.createVerticalStrut(10));
        kiri.add(isianBerlabel("Kondisi buku (Baik atau Rusak)", fKondisi));
        kiri.add(javax.swing.Box.createVerticalGlue());

        JPanel kanan = Tema.putih(null);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        denda.setAlignmentX(LEFT_ALIGNMENT);
        kanan.add(denda);
        kanan.add(isianBerlabel("Status bayar", fBayar));
        kanan.add(javax.swing.Box.createVerticalStrut(20));
        JPanel tombol = Tema.putih(new BorderLayout());
        tombol.add(simpan);
        tombol.setAlignmentX(LEFT_ALIGNMENT);
        tombol.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 46));
        kanan.add(tombol);
        kanan.add(javax.swing.Box.createVerticalGlue());

        JPanel kolom = Tema.transparan(new GridLayout(1, 2, 18, 0));
        kolom.add(Tema.kotak("Detail Peminjaman", kiri));
        kolom.add(Tema.kotak("Ringkasan Denda", kanan));
        JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, btnCari}, null), BorderLayout.NORTH);
        p.add(kolom, BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
        atur(null);
    }

    @Override
    public void onTampil() {
        layanan.perbaruiStatusTerlambat();
    }

    private void cari() {
        try {
            saatIni = pilihPeminjaman(layanan.cariAktif(cari.getText()));
            atur(saatIni);
        } catch (RuntimeException e) {
            saatIni = null;
            atur(null);
            Pesan.tangani(this, e);
        }
    }

    private void atur(Peminjaman p) {
        if (p == null) {
            detail.set("Anggota:", "Buku:", "Tanggal pinjam:", "Jatuh tempo:", "Status:");
            denda.set("Hari terlambat:", "Tarif per hari:", "Total denda:");
        } else {
            detail.set("Anggota: " + p.getNamaAnggota(), "Buku: " + p.getJudulBuku(),
                    "Tanggal pinjam: " + Format.tanggal(p.getTanggalPinjam()),
                    "Jatuh tempo: " + Format.tanggal(p.getTanggalJatuhTempo()),
                    "Status: " + p.statusTampil(Waktu.hariIni()));
            fKembali.setText(Format.tanggal(Waktu.hariIni()));
            fKondisi.setSelectedIndex(0);
        }
        simpan.setEnabled(p != null);
        fKembali.setEnabled(p != null);
        fKondisi.setEnabled(p != null);
        hitung();
    }

    private void hitung() {
        if (saatIni == null) {
            fBayar.setEnabled(false);
            return;
        }
        try {
            LocalDate tgl = Format.urai(fKembali.getText(), "Tanggal kembali");
            if (tgl == null) {
                denda.set("Hari terlambat: -", "Tarif per hari: -", "Total denda: -");
                fBayar.setEnabled(false);
                return;
            }
            ParameterSistem prm = layanan.parameterAktif();
            long hari = saatIni.hitungHariTerlambat(tgl);
            denda.set("Hari terlambat: " + hari, "Tarif per hari: " + Format.rupiah(prm.getTarifDendaHarian()),
                    "Total denda: " + Format.rupiah(hari * prm.getTarifDendaHarian()));
            denda.setTebal(2);
            fBayar.setEnabled(hari > 0);
            if (hari == 0) {
                fBayar.setSelectedIndex(0);
            }
        } catch (AturanException e) {
            denda.set("Hari terlambat: -", "Tarif per hari: -", "Total denda: -");
            fBayar.setEnabled(false);
        }
    }

    private void simpan() {
        if (saatIni == null) {
            return;
        }
        try {
            LocalDate tgl = Format.urai(fKembali.getText(), "Tanggal kembali");
            boolean lunas = Denda.LUNAS.equals(fBayar.getSelectedItem());
            Denda d = layanan.catatPengembalian(saatIni.getIdPinjam(), tgl, (String) fKondisi.getSelectedItem(),
                    lunas, petugas.getIdUser());
            String pesan = "Pengembalian " + Format.kodePinjam(saatIni.getIdPinjam()) + " tersimpan.";
            if (d != null) {
                pesan += "\nDenda " + Format.rupiah(d.getTotalDenda()) + " (" + d.getStatusBayar() + ").";
            }
            Pesan.info(this, pesan);
            saatIni = null;
            cari.setText("");
            atur(null);
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }
}
