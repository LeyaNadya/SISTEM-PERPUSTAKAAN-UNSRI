package ui;

import model.AturanException;
import model.Buku;
import service.BukuService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;

/** Kelola data buku (Admin dan Petugas). */
public class PanelBuku extends PanelHalaman {
    private final BukuService layanan = new BukuService();
    private final Komponen.KolomTeks cari = Tema.kolom("Cari judul, penulis, atau ISBN");
    private final JComboBox<String> status = Tema.combo("Semua status", "Tersedia", "Dipinjam", "Dicadangkan", "Rusak");
    private final TabelData<Buku> tabel = new TabelData<>(
            new String[]{"ID", "Judul", "Penulis", "ISBN", "Status", "Aksi"},
            new double[]{0.6, 3.2, 2.2, 1.9, 1.3, 1.5},
            b -> new Object[]{b.getIdBuku(), b.getJudul(), b.getPenulis(), b.getIsbn(), b.getStatusBuku(), "Ubah|Hapus"});

    public PanelBuku() {
        super("Kelola Data Buku");
        JButton btnCari = Tema.tombol("Cari");
        JButton tambah = Tema.tombolUtama("Tambah Buku");
        btnCari.addActionListener(e -> muat());
        cari.addActionListener(e -> muat());
        status.addActionListener(e -> muat());
        tambah.addActionListener(e -> dialog(null));
        tabel.setAksi("Aksi", this::aksi);
        tabel.setPesanKosong("Tidak ada buku yang cocok.");
        javax.swing.JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, status, btnCari}, tambah), BorderLayout.NORTH);
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
    }

    @Override
    public void onTampil() {
        muat();
    }

    private void muat() {
        try {
            String s = status.getSelectedIndex() == 0 ? null : (String) status.getSelectedItem();
            tabel.setData(layanan.cari(cari.getText(), s, null));
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void aksi(Buku b, String nama) {
        try {
            if ("Ubah".equals(nama)) {
                dialog(b);
            } else if ("Hapus".equals(nama) && Pesan.konfirmasi(this, "Hapus buku \"" + b.getJudul() + "\" (ID "
                    + b.getIdBuku() + ")?", "Hapus")) {
                layanan.hapus(b.getIdBuku());
                muat();
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private static Integer tahun(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(teks.trim());
        } catch (NumberFormatException e) {
            throw new AturanException("Tahun terbit harus berupa angka empat digit.");
        }
    }

    private void dialog(Buku lama) {
        boolean baru = lama == null;
        Komponen.KolomTeks fJudul = Tema.kolom(null);
        Komponen.KolomTeks fPenulis = Tema.kolom(null);
        Komponen.KolomTeks fPenerbit = Tema.kolom(null);
        Komponen.KolomTeks fTahun = Tema.kolom(null);
        Komponen.KolomTeks fIsbn = Tema.kolom(null);
        JComboBox<String> fKategori = Tema.combo(KatalogInfo.KATEGORI_BUKU);
        fKategori.setEditable(true);
        ((JComponent) fKategori.getEditor().getEditorComponent()).setBorder(Tema.kosong(0, 8, 0, 8));
        fKategori.setSelectedIndex(0);
        boolean manual = baru || lama.statusBolehDiubahManual();
        JComboBox<String> fStatus = manual ? Tema.combo(Buku.TERSEDIA, Buku.RUSAK) : Tema.combo(lama.getStatusBuku());
        fStatus.setEnabled(manual && !baru);
        Komponen.KolomTeks fJumlah = Tema.kolom(null);
        fJumlah.setText("1");

        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this),
                baru ? "Tambah Buku" : "Ubah Buku", "Simpan", () -> {
            Buku b = baru ? new Buku() : lama;
            b.setJudul(fJudul.getText().trim());
            b.setPenulis(fPenulis.getText().trim());
            b.setPenerbit(fPenerbit.getText().isBlank() ? null : fPenerbit.getText().trim());
            b.setTahunTerbit(tahun(fTahun.getText()));
            b.setIsbn(fIsbn.getText().trim());
            b.setKategori(String.valueOf(fKategori.getEditor().getItem()).trim());
            if (baru) {
                int jumlah;
                try {
                    jumlah = Integer.parseInt(fJumlah.getText().trim());
                } catch (NumberFormatException e) {
                    throw new AturanException("Jumlah eksemplar harus berupa angka.");
                }
                layanan.tambah(b, jumlah);
            } else {
                layanan.ubah(b, (String) fStatus.getSelectedItem());
            }
            muat();
        });
        d.tambah("Judul", fJudul);
        d.tambah("Penulis", fPenulis);
        d.tambah("Penerbit", fPenerbit);
        d.tambah("Tahun terbit", fTahun);
        d.tambah("ISBN", fIsbn);
        d.tambah("Kategori", fKategori);
        if (baru) {
            d.tambah("Jumlah eksemplar", fJumlah);
        } else {
            d.tambah("Status", fStatus);
            fJudul.setText(lama.getJudul());
            fPenulis.setText(lama.getPenulis());
            fPenerbit.setText(lama.getPenerbit() == null ? "" : lama.getPenerbit());
            fTahun.setText(lama.getTahunTerbit() == null ? "" : String.valueOf(lama.getTahunTerbit()));
            fIsbn.setText(lama.getIsbn());
            fKategori.setSelectedItem(lama.getKategori());
            fStatus.setSelectedItem(lama.getStatusBuku());
        }
        d.tampil(this);
    }
}
