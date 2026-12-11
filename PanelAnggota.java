package ui;

import model.Anggota;
import service.AnggotaService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;

/** Kelola data anggota (Admin dan Petugas). */
public class PanelAnggota extends PanelHalaman {
    private final AnggotaService layanan = new AnggotaService();
    private final Komponen.KolomTeks cari = Tema.kolom("Cari nama atau nomor identitas");
    private final TabelData<Anggota> tabel = new TabelData<>(
            new String[]{"ID", "Nama", "Nomor Identitas", "Jenis", "KPM", "Status", "Aksi"},
            new double[]{0.6, 2.3, 2.1, 1.1, 1.6, 1.1, 2.6},
            a -> new Object[]{a.getIdAnggota(), a.getNamaLengkap(), a.getNomorIdentitas(), a.getJenisAnggota(),
                    a.statusKpm(), a.isStatusAktif() ? "Aktif" : "Nonaktif",
                    "Ubah|" + (a.isStatusAktif() ? "Nonaktifkan" : "Aktifkan") + "|Hapus"});

    public PanelAnggota() {
        super("Kelola Data Anggota");
        JButton btnCari = Tema.tombol("Cari");
        JButton tambah = Tema.tombolUtama("Tambah Anggota");
        btnCari.addActionListener(e -> muat());
        cari.addActionListener(e -> muat());
        tambah.addActionListener(e -> dialog(null));
        tabel.setAksi("Aksi", this::aksi);
        tabel.setPesanKosong("Tidak ada anggota yang cocok.");
        javax.swing.JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, btnCari}, tambah), BorderLayout.NORTH);
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
    }

    @Override
    public void onTampil() {
        muat();
    }

    private void muat() {
        try {
            tabel.setData(layanan.cari(cari.getText()));
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void aksi(Anggota a, String nama) {
        try {
            switch (nama) {
                case "Ubah":
                    dialog(a);
                    break;
                case "Nonaktifkan":
                    if (Pesan.konfirmasi(this, "Nonaktifkan anggota " + a.getNamaLengkap() + "?", "Nonaktifkan")) {
                        layanan.setAktif(a.getIdAnggota(), false);
                        muat();
                    }
                    break;
                case "Aktifkan":
                    layanan.setAktif(a.getIdAnggota(), true);
                    muat();
                    break;
                case "Hapus":
                    if (Pesan.konfirmasi(this, "Hapus anggota " + a.getNamaLengkap() + "?", "Hapus")) {
                        layanan.hapus(a.getIdAnggota());
                        muat();
                    }
                    break;
                default:
                    break;
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void dialog(Anggota lama) {
        boolean baru = lama == null;
        Komponen.KolomTeks fNama = Tema.kolom(null);
        Komponen.KolomTeks fIdentitas = Tema.kolom(null);
        JComboBox<String> fJenis = Tema.combo(Anggota.MAHASISWA, Anggota.DOSEN, Anggota.PEGAWAI);
        Komponen.KolomTeks fKpm = Tema.kolom(null);
        Komponen.KolomTeks fAlamat = Tema.kolom(null);
        Komponen.KolomTeks fTelepon = Tema.kolom(null);
        Komponen.KolomSandi fSandi = Tema.kolomSandi(null);
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this),
                baru ? "Tambah Anggota" : "Ubah Anggota", "Simpan", () -> {
            Anggota a = baru ? new Anggota() : lama;
            a.setNamaLengkap(fNama.getText());
            a.setNomorIdentitas(fIdentitas.getText());
            a.setJenisAnggota((String) fJenis.getSelectedItem());
            a.setNomorKpm(fKpm.getText());
            a.setAlamat(fAlamat.getText().isBlank() ? null : fAlamat.getText().trim());
            a.setTelepon(fTelepon.getText().isBlank() ? null : fTelepon.getText().trim());
            if (baru) {
                layanan.tambah(a, new String(fSandi.getPassword()));
            } else {
                layanan.ubah(a);
            }
            muat();
        });
        d.tambah("Nama lengkap", fNama);
        d.tambah("Nomor identitas (NIM, NIP, atau identitas pegawai)", fIdentitas);
        d.tambah("Jenis anggota", fJenis);
        d.tambah("Nomor KPM", fKpm);
        d.tambah("Alamat", fAlamat);
        d.tambah("Telepon", fTelepon);
        if (baru) {
            d.tambah("Kata sandi awal", fSandi);
        } else {
            fNama.setText(lama.getNamaLengkap());
            fIdentitas.setText(lama.getNomorIdentitas());
            fJenis.setSelectedItem(lama.getJenisAnggota());
            fKpm.setText(lama.getNomorKpm() == null ? "" : lama.getNomorKpm());
            fAlamat.setText(lama.getAlamat() == null ? "" : lama.getAlamat());
            fTelepon.setText(lama.getTelepon() == null ? "" : lama.getTelepon());
        }
        Runnable atur = () -> {
            boolean mhs = Anggota.MAHASISWA.equals(fJenis.getSelectedItem());
            fKpm.setEnabled(mhs);
            if (!mhs) {
                fKpm.setText("");
            }
        };
        fJenis.addActionListener(e -> atur.run());
        atur.run();
        d.tampil(this);
    }
}
