package ui;

import model.AturanException;
import model.Pengguna;
import model.ParameterSistem;
import service.AkunService;
import service.ParameterService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Dua tab: Kelola Akun dan Parameter Sistem. */
public class PanelAkunParameter extends PanelHalaman {
    private final Pengguna admin;
    private final AkunService akun = new AkunService();
    private final ParameterService parameter = new ParameterService();

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Komponen.TombolTab tabAkun = new Komponen.TombolTab("Kelola Akun");
    private final Komponen.TombolTab tabParameter = new Komponen.TombolTab("Parameter Sistem");

    private final Komponen.KolomTeks cari = Tema.kolom("Cari username atau nama");
    private final TabelData<Pengguna> tabel = new TabelData<>(
            new String[]{"ID", "Username", "Nama Lengkap", "Peran", "Status", "Aksi"},
            new double[]{0.6, 2, 2.4, 1.2, 1.1, 3},
            p -> new Object[]{p.getIdUser(), p.getUsername(), p.getNamaLengkap(), p.getPeran(),
                    p.isStatusAktif() ? "Aktif" : "Nonaktif", aksi(p)});

    private final Komponen.KolomTeks fDurasi = Tema.kolom(null);
    private final Komponen.KolomTeks fPerpanjangan = Tema.kolom(null);
    private final Komponen.KolomTeks fBatasTotal = Tema.kolom(null);
    private final Komponen.KolomTeks fTarif = Tema.kolom(null);
    private final Komponen.KolomTeks fMaks = Tema.kolom(null);
    private final Komponen.KolomTeks fAmbil = Tema.kolom(null);

    public PanelAkunParameter(Pengguna admin) {
        super("Kelola Akun & Parameter");
        this.admin = admin;

        JPanel tab = Tema.transparan(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tab.add(tabAkun);
        tab.add(tabParameter);
        tabAkun.addActionListener(e -> pilihTab("akun"));
        tabParameter.addActionListener(e -> pilihTab("parameter"));

        isi.setOpaque(false);
        isi.add(susunAkun(), "akun");
        isi.add(susunParameter(), "parameter");

        JPanel tengah = Tema.transparan(new BorderLayout(0, 16));
        tengah.add(tab, BorderLayout.NORTH);
        tengah.add(isi, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);
        pilihTab("akun");
    }

    private static String aksi(Pengguna p) {
        String status = p.isStatusAktif() ? "Nonaktifkan" : "Aktifkan";
        return "Anggota".equals(p.getPeran()) ? "Reset Sandi|" + status : "Ubah|Reset Sandi|" + status;
    }

    private void pilihTab(String nama) {
        kartu.show(isi, nama);
        tabAkun.setTerpilih("akun".equals(nama));
        tabParameter.setTerpilih("parameter".equals(nama));
        if ("akun".equals(nama)) {
            muatAkun();
        } else {
            muatParameter();
        }
    }

    @Override
    public void onTampil() {
        muatAkun();
        muatParameter();
    }

    // ---- tab akun ----

    private JPanel susunAkun() {
        JButton btnCari = Tema.tombol("Cari");
        JButton tambah = Tema.tombolUtama("Tambah Akun");
        btnCari.addActionListener(e -> muatAkun());
        cari.addActionListener(e -> muatAkun());
        tambah.addActionListener(e -> dialogAkun(null));
        tabel.setAksi("Aksi", this::aksiAkun);
        JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(Tema.barisCari(new Component[]{cari, btnCari}, tambah), BorderLayout.NORTH);
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        return p;
    }

    private void muatAkun() {
        try {
            tabel.setData(akun.cari(cari.getText()));
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void aksiAkun(Pengguna p, String a) {
        try {
            switch (a) {
                case "Ubah":
                    dialogAkun(p);
                    break;
                case "Reset Sandi":
                    dialogReset(p);
                    break;
                case "Nonaktifkan":
                    if (Pesan.konfirmasi(this, "Nonaktifkan akun " + p.getUsername() + "?", "Nonaktifkan")) {
                        akun.setAktif(p.getIdUser(), false, admin.getIdUser());
                        muatAkun();
                    }
                    break;
                case "Aktifkan":
                    akun.setAktif(p.getIdUser(), true, admin.getIdUser());
                    muatAkun();
                    break;
                default:
                    break;
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void dialogAkun(Pengguna lama) {
        boolean baru = lama == null;
        Komponen.KolomTeks fUser = Tema.kolom(null);
        Komponen.KolomTeks fNama = Tema.kolom(null);
        JComboBox<String> fPeran = Tema.combo("Petugas", "Admin");
        Komponen.KolomSandi fSandi = Tema.kolomSandi(null);
        FormDialog d = new FormDialog(javax.swing.SwingUtilities.getWindowAncestor(this),
                baru ? "Tambah Akun" : "Ubah Akun", "Simpan", () -> {
            if (baru) {
                akun.tambah(fUser.getText(), fNama.getText(), (String) fPeran.getSelectedItem(),
                        new String(fSandi.getPassword()));
            } else {
                akun.ubah(lama.getIdUser(), fUser.getText(), fNama.getText(), lama.getBagianLayanan());
            }
            muatAkun();
        });
        d.tambah("Username", fUser);
        d.tambah("Nama lengkap", fNama);
        if (baru) {
            d.tambah("Peran", fPeran);
            d.tambah("Kata sandi", fSandi);
        } else {
            fUser.setText(lama.getUsername());
            fNama.setText(lama.getNamaLengkap());
        }
        d.tampil(this);
    }

    private void dialogReset(Pengguna p) {
        Komponen.KolomSandi f = Tema.kolomSandi(null);
        FormDialog d = new FormDialog(javax.swing.SwingUtilities.getWindowAncestor(this), "Reset Kata Sandi", "Reset",
                () -> {
                    akun.resetSandi(p.getIdUser(), new String(f.getPassword()));
                    Pesan.info(this, "Kata sandi " + p.getUsername() + " diganti.");
                });
        d.tambah("Kata sandi baru untuk " + p.getUsername(), f);
        d.tampil(this);
    }

    // ---- tab parameter ----

    private JPanel susunParameter() {
        JPanel grid = Tema.putih(new GridLayout(3, 2, 28, 18));
        grid.add(isian("Durasi pinjam (hari)", fDurasi));
        grid.add(isian("Durasi perpanjangan (hari)", fPerpanjangan));
        grid.add(isian("Batas total masa pinjam (hari)", fBatasTotal));
        grid.add(isian("Tarif denda per hari (Rp)", fTarif));
        grid.add(isian("Batas maksimal buku dipinjam", fMaks));
        grid.add(isian("Batas ambil buku antrean (hari)", fAmbil));

        JButton simpan = Tema.tombolUtama("Simpan Parameter");
        JButton batal = Tema.tombol("Batal");
        simpan.addActionListener(e -> simpanParameter());
        batal.addActionListener(e -> muatParameter());
        JPanel tombol = Tema.putih(new FlowLayout(FlowLayout.LEFT, 12, 0));
        tombol.add(simpan);
        tombol.add(batal);

        JPanel isiKotak = Tema.putih(new BorderLayout(0, 24));
        isiKotak.add(grid, BorderLayout.NORTH);
        isiKotak.add(tombol, BorderLayout.CENTER);
        JPanel luar = Tema.transparan(new BorderLayout());
        luar.add(Tema.kotak("Parameter Aturan Peminjaman dan Denda", isiKotak), BorderLayout.NORTH);
        return luar;
    }

    private JPanel isian(String label, Komponen.KolomTeks f) {
        JPanel p = Tema.putih(new BorderLayout(0, 5));
        p.add(Tema.labelIsian(label), BorderLayout.NORTH);
        p.add(f, BorderLayout.CENTER);
        return p;
    }

    private void muatParameter() {
        try {
            ParameterSistem p = parameter.aktif();
            fDurasi.setText(String.valueOf(p.getDurasiPinjamHari()));
            fPerpanjangan.setText(String.valueOf(p.getDurasiPerpanjanganHari()));
            fBatasTotal.setText(String.valueOf(p.getBatasTotalHari()));
            fTarif.setText(String.valueOf((long) p.getTarifDendaHarian()));
            fMaks.setText(String.valueOf(p.getBatasMaksBuku()));
            fAmbil.setText(String.valueOf(p.getBatasAmbilAntreanHari()));
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private static int angka(Komponen.KolomTeks f, String nama) {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new AturanException(nama + " harus berupa bilangan bulat.");
        }
    }

    private void simpanParameter() {
        try {
            ParameterSistem p = new ParameterSistem();
            p.setDurasiPinjamHari(angka(fDurasi, "Durasi pinjam"));
            p.setDurasiPerpanjanganHari(angka(fPerpanjangan, "Durasi perpanjangan"));
            p.setBatasTotalHari(angka(fBatasTotal, "Batas total masa pinjam"));
            p.setTarifDendaHarian(angka(fTarif, "Tarif denda per hari"));
            p.setBatasMaksBuku(angka(fMaks, "Batas maksimal buku"));
            p.setBatasAmbilAntreanHari(angka(fAmbil, "Batas ambil buku antrean"));
            parameter.simpan(p, admin.getIdUser());
            Pesan.info(this, "Parameter tersimpan.");
            muatParameter();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }
}
