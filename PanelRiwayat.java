package ui;

import config.Format;
import config.Waktu;
import model.Anggota;
import model.Peminjaman;
import service.LaporanService;
import service.ParameterService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.stream.Collectors;

/** Riwayat peminjaman, sisa jatah pinjam, dan denda milik anggota. Hanya menampilkan data. */
public class PanelRiwayat extends PanelHalaman {
    private final Anggota anggota;
    private final LaporanService layanan = new LaporanService();
    private final ParameterService parameter = new ParameterService();
    private final JLabel angkaPinjam = new JLabel("-");
    private final JLabel angkaDenda = new JLabel("-");
    private final JComboBox<String> status = Tema.combo("Semua status", Peminjaman.DIPINJAM, Peminjaman.TERLAMBAT,
            Peminjaman.DIKEMBALIKAN);
    private List<Peminjaman> semua = List.of();
    private final TabelData<Peminjaman> tabel = new TabelData<>(
            new String[]{"Judul Buku", "Tgl Pinjam", "Jatuh Tempo", "Tgl Kembali", "Status", "Denda"},
            new double[]{3.4, 1.3, 1.3, 1.3, 1.4, 2},
            p -> new Object[]{p.getJudulBuku(), Format.tanggal(p.getTanggalPinjam()),
                    Format.tanggal(p.getTanggalJatuhTempo()), Format.tanggal(p.getTanggalKembali(), "Tidak ada"),
                    p.statusTampil(Waktu.hariIni()), LaporanService.teksDenda(p.getDenda(), "Tidak ada")});

    public PanelRiwayat(Anggota anggota) {
        super("Riwayat Peminjaman");
        this.anggota = anggota;
        status.addActionListener(e -> saring());
        tabel.setPesanKosong("Belum ada riwayat peminjaman.");

        JPanel atas = Tema.transparan(new FlowLayout(FlowLayout.LEFT, 0, 0));
        atas.add(statistik(angkaPinjam, "Sedang dipinjam terhadap batas"));
        atas.add(javax.swing.Box.createHorizontalStrut(18));
        atas.add(statistik(angkaDenda, "Denda Belum Lunas"));
        atas.add(javax.swing.Box.createHorizontalStrut(24));
        JPanel filter = Tema.transparan(new BorderLayout());
        filter.add(status, BorderLayout.SOUTH);
        filter.setPreferredSize(new Dimension(220, 96));
        atas.add(filter);

        JPanel p = Tema.transparan(new BorderLayout(0, 18));
        p.add(atas, BorderLayout.NORTH);
        p.add(tabel.bungkus(), BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);
    }

    private JPanel statistik(JLabel angka, String label) {
        JPanel k = new JPanel();
        k.setLayout(new BoxLayout(k, BoxLayout.Y_AXIS));
        k.setBackground(Color.WHITE);
        k.setBorder(BorderFactory.createCompoundBorder(Tema.garis(), Tema.kosong(18, 22, 16, 22)));
        angka.setFont(Tema.FONT_ANGKA);
        JLabel l = new JLabel(label);
        l.setForeground(Tema.TEKS_REDUP);
        k.add(angka);
        k.add(javax.swing.Box.createVerticalStrut(6));
        k.add(l);
        k.setPreferredSize(new Dimension(300, 96));
        return k;
    }

    @Override
    public void onTampil() {
        try {
            semua = layanan.riwayatAnggota(anggota.getIdAnggota());
            LaporanService.RingkasanAnggota r = layanan.ringkasanAnggota(anggota.getIdAnggota(),
                    parameter.aktif().getBatasMaksBuku());
            angkaPinjam.setText(r.pinjamanAktif + " dari " + r.batas);
            angkaDenda.setText(Format.rupiah(r.dendaBelumLunas));
            saring();
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private void saring() {
        String s = status.getSelectedIndex() == 0 ? null : (String) status.getSelectedItem();
        tabel.setData(s == null ? semua : semua.stream()
                .filter(p -> p.statusTampil(Waktu.hariIni()).equals(s)).collect(Collectors.toList()));
    }
}
