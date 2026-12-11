package ui;

import config.Format;
import config.Waktu;
import model.Peminjaman;
import service.LaporanService;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Map;

/** Delapan angka ringkas dan tabel peminjaman terbaru. */
public class PanelDashboard extends PanelHalaman {
    private final LaporanService layanan = new LaporanService();
    private final JPanel kartu = new JPanel(new GridLayout(2, 4, 16, 16));
    private final TabelData<Peminjaman> tabel = new TabelData<>(
            new String[]{"ID Pinjam", "Anggota", "Judul Buku", "Jatuh Tempo", "Status"},
            new double[]{1, 2.2, 3.4, 1.5, 1.4},
            p -> new Object[]{Format.kodePinjam(p.getIdPinjam()), p.getNamaAnggota(), p.getJudulBuku(),
                    Format.tanggal(p.getTanggalJatuhTempo()), p.statusTampil(Waktu.hariIni())});

    public PanelDashboard() {
        super("Dashboard");
        kartu.setOpaque(false);
        kartu.setPreferredSize(new java.awt.Dimension(10, 220));
        JPanel tengah = Tema.transparan(new BorderLayout(0, 12));
        JPanel bawah = Tema.transparan(new BorderLayout(0, 10));
        bawah.add(Tema.subjudul("Peminjaman Terbaru"), BorderLayout.NORTH);
        bawah.add(tabel.bungkus(), BorderLayout.CENTER);
        tengah.add(kartu, BorderLayout.NORTH);
        tengah.add(bawah, BorderLayout.CENTER);
        tengah.setBorder(Tema.kosong(4, 0, 0, 0));
        add(tengah, BorderLayout.CENTER);
        tabel.setPesanKosong("Belum ada peminjaman.");
    }

    @Override
    public void onTampil() {
        Map<String, Integer> r = layanan.ringkasan();
        kartu.removeAll();
        r.forEach((nama, nilai) -> kartu.add(satuKartu(nilai, nama)));
        kartu.revalidate();
        kartu.repaint();
        tabel.setData(layanan.peminjamanTerbaru(8));
    }

    private JPanel satuKartu(int nilai, String nama) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(javax.swing.BorderFactory.createCompoundBorder(Tema.garis(), Tema.kosong(22, 22, 18, 18)));
        JLabel angka = new JLabel(String.valueOf(nilai));
        angka.setFont(Tema.FONT_ANGKA);
        JLabel label = new JLabel(nama);
        label.setForeground(Tema.TEKS_REDUP);
        p.add(angka);
        p.add(javax.swing.Box.createVerticalStrut(8));
        p.add(label);
        return p;
    }
}
